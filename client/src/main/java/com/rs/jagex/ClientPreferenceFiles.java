package com.rs.jagex;

import com.rs.RuntimeProperties;
import com.rs.Loader;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

/** Keeps the local client's settings with the shared saves across game versions. */
final class ClientPreferenceFiles {

	private static final int MAX_FILE_SIZE = 10_000;

	private ClientPreferenceFiles() {
	}

	static byte[] read(String suffix) throws IOException {
		Path destination = path(suffix);
		if (Files.exists(destination))
			return readFile(destination);

		Path cached = cachePath(suffix);
		byte[] data = readFile(cached);
		if (data == null && Class110.aString1103 != null) {
			String instance = Class514.INSTANCE_NUMBER == 33 ? "_rc" : Class514.INSTANCE_NUMBER == 34 ? "_wip" : "";
			Path legacy = Path.of(Class110.aString1103, Loader.LEGACY_CACHE_DIR,
					"dk_" + Game.legacyStorageName(client.CURRENT_GAME.name) + "_preferences" + suffix + instance + ".dat");
			data = readFile(legacy);
		}
		if (data != null && !destination.equals(cached)) {
			try {
				writeFile(destination, data);
			} catch (IOException error) {
				System.err.println("Could not migrate client preferences: " + error);
			}
		}
		return data;
	}

	static void write(String suffix, ByteBuf buffer) throws IOException {
		writeFile(path(suffix), Arrays.copyOf(buffer.buffer, buffer.index));
	}

	private static Path cachePath(String suffix) {
		return Engine.aFile3264.toPath().resolve("preferences" + suffix + ".dat");
	}

	private static Path path(String suffix) {
		String saves = RuntimeProperties.get("save.path");
		if (saves != null && !saves.isBlank())
			return Path.of(saves, "client-preferences", "preferences" + suffix + ".dat");
		if (Class110.aString1103 != null)
			return Path.of(Class110.aString1103, Loader.HOME_DIR, "preferences" + suffix + ".dat");
		return cachePath(suffix);
	}

	private static byte[] readFile(Path file) throws IOException {
		if (!Files.isRegularFile(file) || Files.size(file) == 0)
			return null;
		if (Files.size(file) > MAX_FILE_SIZE)
			throw new IOException("Client preferences file is too large: " + file);
		return Files.readAllBytes(file);
	}

	private static void writeFile(Path target, byte[] data) throws IOException {
		if (data.length > MAX_FILE_SIZE)
			throw new IOException("Client preferences file is too large: " + target);
		Files.createDirectories(target.getParent());
		Path temporary = Files.createTempFile(target.getParent(), "preferences-", ".tmp");
		try {
			Files.write(temporary, data);
			try {
				Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException unsupported) {
				Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporary);
		}
	}
}
