package com.rs.plugin.kts

import java.io.File
import java.nio.file.Path
import kotlin.script.experimental.api.*
import kotlin.script.experimental.host.toScriptSource
import kotlin.script.experimental.jvm.dependenciesFromCurrentContext
import kotlin.script.experimental.jvm.jvm
import kotlin.script.experimental.jvmhost.BasicJvmScriptingHost
import kotlin.script.experimental.jvmhost.createJvmCompilationConfigurationFromTemplate
import kotlin.script.experimental.jvmhost.createJvmEvaluationConfigurationFromTemplate

class PluginScriptHost {
    companion object {
        fun loadAndExecuteScripts(scripts: List<Path>): Int {
            for (script in scripts) {
                val result = evalFile(script.toFile())
                if (result is ResultWithDiagnostics.Failure) {
                    logScriptError(result)
                    error("Script evaluation failed for $script")
                }
            }
            return scripts.size
        }

        private fun evalFile(scriptFile: File): ResultWithDiagnostics<EvaluationResult> {
            return BasicJvmScriptingHost().eval(scriptFile.toScriptSource(), createJvmCompilationConfigurationFromTemplate<PluginScript> {
                defaultImports("com.rs.plugin.kts.*", "com.rs.engine.dialogue.DialogueDsl", "com.rs.engine.dialogue.*", "com.rs.engine.dialogue.HeadE.*")
                jvm { dependenciesFromCurrentContext(wholeClasspath = true) }
                ide { acceptedLocations(ScriptAcceptedLocation.Everywhere) }
                compilerOptions.append("-Xadd-modules=ALL-MODULE-PATH")
            }, createJvmEvaluationConfigurationFromTemplate<PluginScript> {

            })
        }

        private fun logScriptError(result: ResultWithDiagnostics.Failure) {
            println("Script evaluation failed:")
            result.reports.forEach { report ->
                println(" - ${report.message} (severity: ${report.severity})")
            }
        }
    }
}
