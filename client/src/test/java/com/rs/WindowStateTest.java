package com.rs;

import java.awt.Rectangle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public final class WindowStateTest {
	public static void main(String[] args) throws Exception {
		Rectangle primary = new Rectangle(0, 0, 1920, 1080);
		Rectangle secondary = new Rectangle(1920, 0, 2560, 1440);
		List<Rectangle> bothScreens = List.of(primary, secondary);

		Rectangle onSecondary = new Rectangle(2200, 100, 1280, 900);
		check(onSecondary.equals(WindowState.restoredBounds(onSecondary, bothScreens)), "A window on a connected monitor keeps its size and position");
		check(WindowState.restoredBounds(onSecondary, List.of(primary)) == null, "A window on a disconnected monitor falls back to a visible default");
		check(WindowState.restoredBounds(new Rectangle(-1000, 50, 1280, 900), List.of(primary)) != null, "A partly off-screen window with a reachable title bar is kept");
		check(WindowState.restoredBounds(new Rectangle(100, -500, 800, 600), List.of(primary)) == null, "A title bar above the screen is rejected");
		check(WindowState.restoredBounds(new Rectangle(1850, 100, 800, 600), List.of(primary)) == null, "A title bar with only a sliver on-screen is rejected");
		check(WindowState.restoredBounds(new Rectangle(100, 100, 50, 40), List.of(primary)) == null, "A collapsed window size is rejected");
		check(WindowState.restoredBounds(onSecondary, List.of()) == null, "No screens means the default placement");

		Path temporary = Files.createTempDirectory("localrs-window-state");
		try {
			System.setProperty("darkan.save.path", temporary.toString());
			Path file = WindowState.file();
			check(file.equals(temporary.resolve("client-preferences").resolve("window.properties")), "Window state is stored with the client preferences");
			check(WindowState.load(file) == null, "A fresh installation has no saved window state");

			WindowState.save(file, new WindowState(new Rectangle(-1500, 40, 1600, 1000), true));
			WindowState loaded = WindowState.load(file);
			check(loaded != null && loaded.maximized && loaded.bounds.equals(new Rectangle(-1500, 40, 1600, 1000)), "Maximized state and normal bounds round-trip");

			WindowState.save(file, new WindowState(new Rectangle(10, 20, 1024, 768), false));
			loaded = WindowState.load(file);
			check(loaded != null && !loaded.maximized && loaded.bounds.equals(new Rectangle(10, 20, 1024, 768)), "Regular window state round-trips");

			Files.writeString(file, "x=12\ny=oops\n");
			check(WindowState.load(file) == null, "An unreadable file is ignored");

			System.clearProperty("darkan.save.path");
			System.setProperty("user.home", temporary.toString());
			Path legacy = temporary.resolve(".darkanrs/window.properties");
			WindowState.save(legacy, new WindowState(onSecondary, true));
			Path standalone = WindowState.file();
			check(standalone.equals(temporary.resolve(".localrs/window.properties")), "Standalone writes to the LocalRS profile");
			WindowState recovered = WindowState.loadSaved(standalone);
			check(recovered != null && recovered.maximized && recovered.bounds.equals(onSecondary), "Legacy window placement is restored");
			WindowState.save(standalone, new WindowState(primary, false));
			check(WindowState.loadSaved(standalone).bounds.equals(primary), "LocalRS window placement takes precedence");
			check(WindowState.load(legacy).bounds.equals(onSecondary), "Legacy window placement is preserved");
			System.out.println("Window size, position, maximized state and off-screen fallback passed");
		} finally {
			try (var files = Files.walk(temporary)) {
				for (Path path : files.sorted(Comparator.reverseOrder()).toList())
					Files.deleteIfExists(path);
			}
		}
	}

	private static void check(boolean condition, String message) {
		if (!condition)
			throw new AssertionError(message);
	}
}
