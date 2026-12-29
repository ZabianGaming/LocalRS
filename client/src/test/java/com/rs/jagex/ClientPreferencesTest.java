package com.rs.jagex;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;

public final class ClientPreferencesTest {
	public static void main(String[] args) throws Exception {
		Path temporary = Files.createTempDirectory("localrs-graphics-preferences");
		try {
			Path cache = Files.createDirectory(temporary.resolve("cache-before-update"));
			Path saves = Files.createDirectory(temporary.resolve("saves"));
			Path profile = saves.resolve("client-preferences");
			System.setProperty("darkan.save.path", saves.toString());
			System.setProperty("darkan.singlePlayer", "true");
			Class110.aString1103 = temporary.toString();
			Engine.aFile3264 = cache.toFile();
			Engine.MAX_MEMORY = 512;
			Engine.AVAILABLE_PROCESSORS = 4;
			Class402.aString4828 = "amd64";
			client.CURRENT_GAME = Game.LOCAL_RS;
			check("localrs".equals(Game.LOCAL_RS.name) && Game.LOCAL_RS.id == 0, "LocalRS has the new game key and retains its game ID");

			int[] varcs = new int[1300];
			Arrays.fill(varcs, -1);
			GamePreferences initial = FixedTileStrategy.method12791();
			check(!initial.restoreGraphicsSetupStatus(varcs), "Fresh installation offers graphics setup");
			check(!Files.exists(profile), "Fresh installation has no migrated preferences");

			// Existing version-27 preferences from a previous game installation.
			initial.setValue(initial.toolKit, 5);
			initial.setValue(initial.currentToolkit, 5);
			initial.setValue(initial.customCursors, 0);
			initial.setValue(initial.graphics, 4);
			initial.setValue(initial.cpu, 3);
			initial.setValue(initial.aPreference_Sub11_8217, 1);
			initial.setValue(initial.safeMode, 0);
			initial.setValue(initial.asyncRegionLoadingPreference, 1);
			initial.setValue(initial.soundEffectVolume, 22);
			initial.setValue(initial.ambientSoundVolume, 33);
			initial.setValue(initial.voiceOverVolume, 44);
			initial.setValue(initial.musicVolume, 55);
			initial.setValue(initial.monoStereo, 0);
			initial.setZoomSensitivity(8);
			initial.setMinimapZoomDistance(384);
			initial.loginBackground = 1;
			byte[] original = encode(initial);
			Files.write(cache.resolve("preferences.dat"), original);
			byte[] oldVarcs = {1, 0, 1, 4, (byte) 216, 0, 0, 0, 3};
			Files.write(cache.resolve("preferences2.dat"), oldVarcs);

			GamePreferences migrated = FixedTileStrategy.method12791();
			check(Arrays.equals(encode(migrated), original), "Graphics and audio preferences round-trip without byte shifts");
			check(Arrays.equals(Files.readAllBytes(profile.resolve("preferences.dat")), original), "Existing graphics settings migrated");
			check(Arrays.equals(ClientPreferenceFiles.read("2"), oldVarcs), "Existing interface settings migrated");
			check(migrated.restoreGraphicsSetupStatus(varcs), "Saved graphics recover a missing setup completion flag");
			check(varcs[GamePreferences.GRAPHICS_SETUP_STATUS_VARC] == 3 && varcs[GamePreferences.GRAPHICS_SETUP_PROMPT_VARC] == 0,
					"Setup completion restored for the login script");
			check(!migrated.restoreGraphicsSetupStatus(varcs), "Setup completion is stable");

			Class393.preferences = migrated;
			migrated.setValue(migrated.graphics, 0); // Custom settings after auto setup.
			migrated.setValue(migrated.brightness, 2);
			Class190.savePreferences();
			Class320.VARC_INT = varcs;
			Node_Sub17_Sub2.IS_VARC_SAVE_TO_FILE = new boolean[varcs.length];
			Node_Sub17_Sub2.IS_VARC_SAVE_TO_FILE[GamePreferences.GRAPHICS_SETUP_STATUS_VARC] = true;
			Node_Sub17_Sub2.IS_VARC_SAVE_TO_FILE[GamePreferences.GRAPHICS_SETUP_PROMPT_VARC] = true;
			client.anInt7399 = 2;
			ClanSetting.saveVarcsToFile();
			byte[] customSettings = encode(migrated);
			byte[] savedVarcs = Files.readAllBytes(profile.resolve("preferences2.dat"));

			// A new release uses a different cache, even if it ships different defaults.
			Path newCache = Files.createDirectory(temporary.resolve("cache-after-update"));
			Files.write(newCache.resolve("preferences.dat"), original);
			Files.write(newCache.resolve("preferences2.dat"), oldVarcs);
			Engine.aFile3264 = newCache.toFile();
			GamePreferences updated = FixedTileStrategy.method12791();
			check(Arrays.equals(encode(updated), customSettings), "Custom settings survive a release update");
			check(Arrays.equals(ClientPreferenceFiles.read("2"), savedVarcs), "Login flags survive a release update");
			check(!updated.restoreGraphicsSetupStatus(varcs), "No graphics auto-setup prompt on the updated client");
			check(updated.graphics.method12654() == 0, "Custom graphics preset remains selected");
			updated.setValue(updated.graphics, 2);
			Class393.preferences = updated;
			Class190.savePreferences();
			check(FixedTileStrategy.method12791().graphics.method12654() == 2, "Manual preset changes remain available");

			// A missing/corrupt graphics file should still offer initial setup.
			Files.write(profile.resolve("preferences.dat"), new byte[] {27, 0});
			check(FixedTileStrategy.method12791().restoreGraphicsSetupStatus(varcs), "Unreadable graphics preferences reset the setup status");
			check(varcs[GamePreferences.GRAPHICS_SETUP_STATUS_VARC] == -1, "Setup is offered if saved graphics are unavailable");

			System.clearProperty("darkan.save.path");
			Engine.aFile3264 = Files.createDirectory(temporary.resolve("empty-cache")).toFile();
			Path legacyDirectory = Files.createDirectories(temporary.resolve(".darkanrs/caches"));
			Class514.INSTANCE_NUMBER = 33;
			Path legacyPreferences = legacyDirectory.resolve("dk_darkan_preferences_rc.dat");
			Files.write(legacyPreferences, original);
			check(Arrays.equals(ClientPreferenceFiles.read(""), original), "Standalone reads the legacy RC preferences");
			Path standalone = temporary.resolve(".localrs/preferences.dat");
			check(Arrays.equals(Files.readAllBytes(standalone), original), "Legacy settings are copied into the LocalRS profile");
			Files.write(standalone, customSettings);
			check(Arrays.equals(ClientPreferenceFiles.read(""), customSettings), "LocalRS preferences take precedence");
			check(Arrays.equals(Files.readAllBytes(legacyPreferences), original), "Legacy preferences keep their original bytes");

			Path cacheSource = Files.createDirectory(temporary.resolve("old-custom-cache"));
			Path previousCache = Files.createDirectory(temporary.resolve("older-cache"));
			Path untouched = Files.writeString(previousCache.resolve("legacy-marker"), "keep");
			ByteBuf locator = new ByteBuf(1000);
			locator.writeByte(3);
			locator.writeByte(1);
			locator.method13071(cacheSource.toString());
			locator.method13071(previousCache.toString());
			byte[] locatorBytes = Arrays.copyOf(locator.buffer, locator.index);
			Path oldLocator = Files.write(legacyDirectory.resolve("dk_cl_darkan_live.dat"), locatorBytes);
			client engine = new client();
			check(engine.method4657(Game.LOCAL_RS.name, "live", 0).toPath().equals(cacheSource), "Legacy cache location is reused");
			Path newLocator = temporary.resolve(".localrs/caches/localrs_cl_localrs_live.dat");
			check(Files.isRegularFile(newLocator), "Cache pointer is saved in the LocalRS profile");
			check(Arrays.equals(Files.readAllBytes(oldLocator), locatorBytes), "Legacy locator is read without rewriting it");
			check(Files.isRegularFile(untouched), "Files from a legacy secondary cache are left in place");
			Files.write(newLocator, new byte[] {3, 0});
			check(engine.method4657(Game.LOCAL_RS.name, "live", 0).toPath().equals(cacheSource), "An unreadable new pointer falls back to the old locator");
			Files.move(oldLocator, oldLocator.resolveSibling("old-locator-backup"));
			check(engine.method4657(Game.LOCAL_RS.name, "live", 0).toPath().equals(cacheSource), "The new pointer works without the old locator");
			check(engine.method4657(Game.LOCAL_RS.name, "live", 1).toPath().equals(temporary.resolve(".localrs/caches1/localrs/live")), "Fresh caches use the new directory names");
			Path legacyDefault = Files.createDirectories(legacyDirectory.resolve("darkan/test"));
			Files.createFile(legacyDefault.resolve("main_file_cache.dat2"));
			check(engine.method4657(Game.LOCAL_RS.name, "test", 0).toPath().equals(legacyDefault), "An old default cache works without a locator");
			System.out.println("Graphics settings, setup state, legacy migration and release updates passed");
		} finally {
			client.LOBBY_CONNECTION_CONTEXT.pinger.finishPingRequest();
			client.GAME_CONNECTION_CONTEXT.pinger.finishPingRequest();
			try (var files = Files.walk(temporary)) {
				for (Path file : files.sorted(Comparator.reverseOrder()).toList())
					Files.deleteIfExists(file);
			}
		}
	}

	private static byte[] encode(GamePreferences preferences) {
		ByteBuf buffer = preferences.encode();
		return Arrays.copyOf(buffer.buffer, buffer.index);
	}

	private static void check(boolean condition, String message) {
		if (!condition)
			throw new AssertionError(message);
	}
}
