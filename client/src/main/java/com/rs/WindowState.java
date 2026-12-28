package com.rs;

import javax.swing.JFrame;
import java.awt.Frame;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Remembers the game window's size, position and maximized state between sessions. */
public final class WindowState {

	static final int MIN_WIDTH = 200;
	static final int MIN_HEIGHT = 150;
	/** How much of the title bar must be on a screen for the saved position to be usable. */
	static final int MIN_VISIBLE_WIDTH = 100;
	static final int TITLE_BAR_HEIGHT = 30;
	private static final String FILE_NAME = "window.properties";

	final Rectangle bounds;
	final boolean maximized;

	WindowState(Rectangle bounds, boolean maximized) {
		this.bounds = new Rectangle(bounds);
		this.maximized = maximized;
	}

	/** Applies the saved state before the frame is shown and keeps it updated until the game exits. */
	public static void install(JFrame frame) {
		Path file = file();
		WindowState saved = loadSaved(file);
		Rectangle restored = saved == null ? null : restoredBounds(saved.bounds, screens());
		if (restored != null)
			frame.setBounds(restored);
		else if (saved != null) {
			// Saved position is off-screen (e.g. a monitor was disconnected): keep the size, centered on the main screen.
			if (saved.bounds.width >= MIN_WIDTH && saved.bounds.height >= MIN_HEIGHT) {
				Rectangle usable = usableScreen();
				frame.setSize(Math.min(saved.bounds.width, usable.width), Math.min(saved.bounds.height, usable.height));
			}
			frame.setLocationRelativeTo(null);
		}
		if (saved != null && saved.maximized)
			frame.setExtendedState(frame.getExtendedState() | Frame.MAXIMIZED_BOTH);

		Tracker tracker = new Tracker(frame);
		frame.addComponentListener(tracker);
		frame.addWindowStateListener(event -> tracker.capture());
		Runtime.getRuntime().addShutdownHook(new Thread(() -> save(file, tracker.current), "window-state-save"));
	}

	/**
	 * Returns the bounds to restore, or {@code null} when they would leave the window's
	 * title bar unreachable on every connected screen.
	 */
	static Rectangle restoredBounds(Rectangle saved, List<Rectangle> screens) {
		if (saved.width < MIN_WIDTH || saved.height < MIN_HEIGHT)
			return null;
		Rectangle titleBar = new Rectangle(saved.x, saved.y, saved.width, TITLE_BAR_HEIGHT);
		for (Rectangle screen : screens) {
			Rectangle visible = titleBar.intersection(screen);
			if (!visible.isEmpty() && visible.width >= MIN_VISIBLE_WIDTH && visible.height >= TITLE_BAR_HEIGHT / 2)
				return new Rectangle(saved);
		}
		return null;
	}

	static WindowState load(Path file) {
		if (file == null || !Files.isRegularFile(file))
			return null;
		Properties properties = new Properties();
		try (InputStream in = Files.newInputStream(file)) {
			properties.load(in);
			Rectangle bounds = new Rectangle(
					Integer.parseInt(properties.getProperty("x").trim()),
					Integer.parseInt(properties.getProperty("y").trim()),
					Integer.parseInt(properties.getProperty("width").trim()),
					Integer.parseInt(properties.getProperty("height").trim()));
			return new WindowState(bounds, Boolean.parseBoolean(properties.getProperty("maximized", "false").trim()));
		} catch (IOException | RuntimeException error) {
			System.err.println("Ignoring unreadable window state " + file + ": " + error);
			return null;
		}
	}

	static WindowState loadSaved(Path file) {
		if (file == null || Files.exists(file))
			return load(file);
		String home = System.getProperty("user.home");
		return home == null ? null : load(Path.of(home, Loader.LEGACY_HOME_DIR, FILE_NAME));
	}

	static void save(Path file, WindowState state) {
		if (file == null || state == null)
			return;
		Properties properties = new Properties();
		properties.setProperty("x", Integer.toString(state.bounds.x));
		properties.setProperty("y", Integer.toString(state.bounds.y));
		properties.setProperty("width", Integer.toString(state.bounds.width));
		properties.setProperty("height", Integer.toString(state.bounds.height));
		properties.setProperty("maximized", Boolean.toString(state.maximized));
		try {
			Files.createDirectories(file.getParent());
			Path temporary = Files.createTempFile(file.getParent(), "window-", ".tmp");
			try {
				try (OutputStream out = Files.newOutputStream(temporary)) {
					properties.store(out, "LocalRS game window");
				}
				try {
					Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
				} catch (AtomicMoveNotSupportedException unsupported) {
					Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
				}
			} finally {
				Files.deleteIfExists(temporary);
			}
		} catch (IOException error) {
			System.err.println("Could not save window state: " + error);
		}
	}

	/** Stored with the client preferences so it survives game updates. */
	static Path file() {
		String saves = RuntimeProperties.get("save.path");
		if (saves != null && !saves.isBlank())
			return Path.of(saves, "client-preferences", FILE_NAME);
		String home = System.getProperty("user.home");
		return home == null ? null : Path.of(home, Loader.HOME_DIR, FILE_NAME);
	}

	private static Rectangle usableScreen() {
		try {
			return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
		} catch (HeadlessException ignored) {
			return new Rectangle(Integer.MAX_VALUE, Integer.MAX_VALUE);
		}
	}

	private static List<Rectangle> screens() {
		List<Rectangle> screens = new ArrayList<>();
		try {
			for (GraphicsDevice device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices())
				for (GraphicsConfiguration configuration : device.getConfigurations())
					screens.add(configuration.getBounds());
		} catch (HeadlessException ignored) {
		}
		return screens;
	}

	/** Records the normal (un-maximized) bounds on the event thread so the shutdown hook needs no AWT calls. */
	private static final class Tracker extends ComponentAdapter {
		private final JFrame frame;
		private Rectangle normalBounds;
		volatile WindowState current;

		Tracker(JFrame frame) {
			this.frame = frame;
			capture();
		}

		@Override
		public void componentResized(ComponentEvent event) {
			capture();
		}

		@Override
		public void componentMoved(ComponentEvent event) {
			capture();
		}

		void capture() {
			int state = frame.getExtendedState();
			boolean maximized = (state & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
			if (!maximized && (state & Frame.ICONIFIED) == 0 && frame.isShowing())
				normalBounds = frame.getBounds();
			if (normalBounds == null)
				normalBounds = frame.getBounds();
			if ((state & Frame.ICONIFIED) != 0 && current != null)
				maximized = current.maximized; // Keep the state it was minimized from.
			current = new WindowState(normalBounds, maximized);
		}
	}
}
