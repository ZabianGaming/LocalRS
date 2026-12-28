package com.rs

import com.rs.db.local.LocalAccountStore
import com.rs.db.local.LocalCharacters
import com.rs.game.content.world.npcs.SimulatedPlayerActivityManager
import com.rs.game.content.world.npcs.simulatedPlayerAccount
import com.rs.game.tasks.WorldTasks
import com.rs.net.LocalPeerAccess
import com.rs.net.guest.GuestSaveLinks
import java.io.File
import java.net.InetSocketAddress
import java.net.InetAddress
import java.net.Socket
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.function.BiFunction
import java.util.function.BooleanSupplier
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import kotlin.system.exitProcess

/** Starts the local world and matching client in one JVM. */
object SinglePlayerLauncher {
    private const val DEFAULT_WORLD_PORT = 43595
    private const val RESTART_FOR_UPDATE = 42

    @JvmStatic
    fun main(args: Array<String>) {
        if (args.contentEquals(arrayOf("--smoke-test"))) {
            smokeTest()
            return
        }
        System.setProperty("darkan.singlePlayer", "true")
        if (args.contentEquals(arrayOf("--verify-update"))) {
            smokeTest()
            Launcher.startWorld { println(it) }
            waitForWorld(Settings.getConfig().worldInfo.port())
            println("UPDATE PROBE PASSED: world ready, ${LocalCharacters.list().size} local character entries")
            exitProcess(0)
        }
        val joinTarget = try {
            when {
                args.isEmpty() -> null
                args[0] == "--host" && args.size == 2 -> {
                    val peer = LocalPeerAccess.privateIpv4(args[1])
                    LocalPeerAccess.invite(peer)
                    println("Private world: allowing guest connections from ${peer.hostAddress}")
                    null
                }
                args[0] == "--join" && args.size in 2..3 -> {
                    val host = LocalPeerAccess.privateIpv4(args[1])
                    val port = if (args.size == 3) args[2].toIntOrNull() else DEFAULT_WORLD_PORT
                    require(port != null && port in 1..65535) { "Game port must be between 1 and 65535." }
                    InetSocketAddress(host, port)
                }
                else -> throw IllegalArgumentException("Usage: [--host <friend IPv4> | --join <host IPv4> [port]]")
            }
        } catch (error: IllegalArgumentException) {
            System.err.println(error.message)
            exitProcess(2)
        }
        if (joinTarget != null) {
            configureCharacterMenu()
            configureGuestSaves()
            Class.forName("com.rs.jagex.LocalMultiplayerMenu")
                .getMethod("presetGuest", InetSocketAddress::class.java)
                .invoke(null, joinTarget)
            launchClient(joinTarget.address.hostAddress, joinTarget.port)
            return
        }
        val startup = Class.forName("com.rs.StartupWindow")
        val show = startup.getMethod("show", String::class.java)
        val started = System.nanoTime()
        var stage = "Starting the game"
        fun elapsedMs() = (System.nanoTime() - started) / 1_000_000
        fun report(status: String) {
            stage = status
            println("Startup [${elapsedMs()} ms] $status")
            show.invoke(null, status)
        }

        try {
            Launcher.startWorld(::report)
            waitForWorld(Settings.getConfig().worldInfo.port())
            Runtime.getRuntime().addShutdownHook(Thread({
                try {
                    saveBeforeClosing()
                } catch (_: Throwable) {
                    // The 30-second autosave remains the fallback if shutdown is abrupt.
                }
            }, "single-player-final-save"))

            report("Loading the game client")
            if (System.getProperty("darkan.updater.session") != null) {
                Class.forName("com.rs.jagex.LocalUpdateMenu")
                    .getMethod("configure", BooleanSupplier::class.java, Runnable::class.java)
                    .invoke(null, BooleanSupplier { LocalPeerAccess.invitedAddress().isNotEmpty() }, Runnable {
                        check(LocalPeerAccess.invitedAddress().isEmpty()) { "Stop hosting before restarting." }
                        saveBeforeClosing()
                        awaitUpdateWindow()
                        exitProcess(RESTART_FOR_UPDATE)
                    })
            }
            Class.forName("com.rs.jagex.LocalMultiplayerMenu")
                .getMethod("configure", Supplier::class.java, Consumer::class.java, Function::class.java)
                .invoke(
                    null,
                    Supplier { LocalPeerAccess.invitedAddress() },
                    Consumer<String?> { LocalPeerAccess.invite(it?.let(LocalPeerAccess::privateIpv4)) },
                    Function<String, InetAddress>(LocalPeerAccess::privateIpv4)
                )
            configureGuestSaves()
            configureCharacterMenu()
            launchClient("127.0.0.1", Settings.getConfig().worldInfo.port())
            println("Startup [${elapsedMs()} ms] Game window opened")
        } catch (error: Throwable) {
            System.err.println("Startup failed during: $stage")
            error.printStackTrace()
            runCatching { startup.getMethod("showFailure", String::class.java).invoke(null, stage) }
            exitProcess(1)
        }
    }

    /** The world is still ticking here, so bots are recorded on its thread before the files are written. */
    private fun saveBeforeClosing() {
        val recorded = CountDownLatch(1)
        WorldTasks.delay(0) {
            try {
                SimulatedPlayerActivityManager.saveAll()
            } finally {
                recorded.countDown()
            }
        }
        // A stalled world must not stop the game closing. The last periodic record is saved instead.
        recorded.await(2, TimeUnit.SECONDS)
        Launcher.saveFilesSync()
    }

    private fun configureCharacterMenu() {
        Class.forName("com.rs.jagex.LocalCharacterMenu")
            .getMethod("configure", Supplier::class.java, Function::class.java, Function::class.java)
            .invoke(
                null,
                Supplier { LocalCharacters.list() },
                Function<String, String?> { LocalAccountStore.reserve(it) },
                Function<String, String?> { LocalCharacters.archive(it) }
            )
    }

    /** Lets the title screen send a chosen character's local save to the host being joined. */
    private fun configureGuestSaves() {
        Class.forName("com.rs.jagex.LocalMultiplayerMenu")
            .getMethod("configureGuestSaves", BiFunction::class.java)
            .invoke(null, BiFunction<InetSocketAddress, String, String?> { target, name ->
                GuestSaveLinks.open(target, name)
            })
    }

    private fun awaitUpdateWindow() {
        val session = Path.of(System.getProperty("darkan.updater.session"))
        runCatching {
            Files.writeString(session.resolve("restart-requested"), "ready")
            val ready = session.resolve("progress-ready")
            repeat(40) {
                if (Files.exists(ready)) return
                Thread.sleep(50)
            }
        }
    }

    private fun launchClient(host: String, port: Int) {
        System.setProperty("darkan.world.port", port.toString())
        val client = Class.forName("com.rs.Loader")
        client.getMethod("main", Array<String>::class.java).invoke(null, arrayOf(host))
    }

    private fun smokeTest() {
        val javaVersion = try {
            // Runtime.version() is Java 9+ and absent on Android; use reflection.
            val m = Runtime::class.java.getMethod("version")
            val v = m.invoke(null)
            v.javaClass.getMethod("feature").invoke(v) as Int
        } catch (_: Throwable) {
            System.getProperty("java.specification.version")?.substringBefore('.')?.toIntOrNull() ?: 0
        }
        check(javaVersion >= 24) { "Java 24 or newer is required" }
        val cache = File(System.getProperty("darkan.cache.path", "../darkan-cache"))
        check(File(cache, "main_file_cache.dat2").isFile) { "Cache is missing from ${cache.absolutePath}" }
        check(Settings.dataFile("npcs/simulated-players.json").isFile) { "Simulated-player configuration is missing" }
        Class.forName("com.rs.Launcher", false, javaClass.classLoader)
        Class.forName("com.rs.Loader", false, javaClass.classLoader)
        check(simulatedPlayerAccount("Smoke Bot").rights != null) {
            "Simulated players cannot encode private or clan chat"
        }
        println("SMOKE TEST PASSED: Java $javaVersion, cache, world, client, and bot configuration")
    }

    private fun waitForWorld(port: Int) {
        repeat(100) {
            try {
                Socket().use { it.connect(InetSocketAddress("127.0.0.1", port), 100) }
                return
            } catch (_: Exception) {
                Thread.sleep(100)
            }
        }
        error("The local world did not open port $port.")
    }
}
