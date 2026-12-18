package com.rs.jagex;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

/** Update controls made from the title interface's dialog frame, fonts and button sprites. */
public final class LocalUpdateMenu {
	private static final int GROUP = LocalMultiplayerMenu.TITLE_GROUP;
	private static final int TITLE_ROOT = GROUP << 16 | 17;
	private static final int OPEN = -109;
	private static final int PRIMARY = -110;
	private static final int CLOSE = -111;
	private static final int ESCAPE_KEY = 13;
	private static final String SCRIPT = System.getProperty("darkan.updater.script");
	private static final String PYTHON = System.getProperty("darkan.updater.python");
	private static final String SESSION = System.getProperty("darkan.updater.session");
	private static final Executor WORKER = Executors.newSingleThreadExecutor(
			Thread.ofPlatform().name("localrs-updater").daemon().factory());
	private static BooleanSupplier hosting;
	private static Runnable restart;
	private static LocalUpdateMenu current;

	private enum State { CHECKING, OFFER, CURRENT, DOWNLOADING, READY, ERROR, RESTARTING }

	private final Interface title;
	private final List<IComponentDefinitions> widgets = new ArrayList<>();
	private final IComponentDefinitions overlay;
	private final IComponentDefinitions message;
	private final IComponentDefinitions notes;
	private final Button primary;
	private final Button close;
	private boolean reportedTitle;
	private State state;
	private Job job;
	private String targetVersion;

	public static void configure(BooleanSupplier hostingStatus, Runnable restartForUpdate) {
		hosting = hostingStatus;
		restart = restartForUpdate;
	}

	static void attach(Interface title) {
		if (restart != null && SCRIPT != null && PYTHON != null && SESSION != null
				&& (current == null || current.title != title))
			current = new LocalUpdateMenu(title);
	}

	private LocalUpdateMenu(Interface title) {
		this.title = title;
		IComponentDefinitions entry = button(TITLE_ROOT, 12, 12, 147, "Check for Updates", OPEN).frame;
		entry.aspectYType = 2;
		overlay = component(TITLE_ROOT, ComponentType.CONTAINER, 0, 0, 0, 0);
		overlay.aspectWidthType = overlay.aspectHeightType = 1;
		overlay.noClickThrough = true;
		overlay.hidden = true;
		IComponentDefinitions panel = component(overlay.idHash, ComponentType.CONTAINER, 0, 0, 370, 212);
		panel.aspectXType = panel.aspectYType = 1;
		for (int id = 67; id <= 75; id++)
			sprite(panel.idHash, id);
		text(panel.idHash, 79, 20, 12, 330, 23, "Game Updates");
		message = text(panel.idHash, 76, 24, 47, 322, 56, "");
		notes = text(panel.idHash, 76, 24, 106, 322, 54, "");
		close = button(panel.idHash, 26, 170, 110, "Back", CLOSE);
		primary = button(panel.idHash, 194, 170, 150, "", PRIMARY);
		int start = title.components.length;
		title.components = Arrays.copyOf(title.components, start + widgets.size());
		for (int index = 0; index < widgets.size(); index++)
			title.components[start + index] = widgets.get(index);
		title.iComponentDefinitions = null;
	}

	private IComponentDefinitions component(int parent, ComponentType type, int x, int y, int width, int height) {
		IComponentDefinitions component = new IComponentDefinitions();
		component.type = type;
		component.idHash = GROUP << 16 | (title.components.length + widgets.size());
		component.parent = parent;
		component.basePositionX = x;
		component.basePositionY = y;
		component.baseWidth = width;
		component.baseHeight = height;
		widgets.add(component);
		return component;
	}

	private IComponentDefinitions sprite(int parent, int template) {
		IComponentDefinitions from = title.components[template];
		IComponentDefinitions sprite = component(parent, ComponentType.SPRITE,
				from.basePositionX, from.basePositionY, from.baseWidth, from.baseHeight);
		sprite.spriteId = from.spriteId;
		sprite.aspectXType = from.aspectXType;
		sprite.aspectYType = from.aspectYType;
		sprite.aspectWidthType = from.aspectWidthType;
		sprite.aspectHeightType = from.aspectHeightType;
		sprite.alpha = from.alpha;
		sprite.tiling = from.tiling;
		sprite.transparency = from.transparency;
		sprite.hFlip = from.hFlip;
		sprite.vFlip = from.vFlip;
		sprite.angle2d = from.angle2d;
		sprite.borderThickness = from.borderThickness;
		sprite.spriteShadow = from.spriteShadow;
		return sprite;
	}

	private IComponentDefinitions text(int parent, int template, int x, int y, int width, int height, String value) {
		IComponentDefinitions from = title.components[template];
		IComponentDefinitions text = component(parent, ComponentType.TEXT, x, y, width, height);
		text.fontId = from.fontId;
		text.color = from.color;
		text.shadow = from.shadow;
		text.textVerticalAli = text.textHorizontalAli = 1;
		text.text = value;
		return text;
	}

	private Button button(int parent, int x, int y, int width, String label, int action) {
		IComponentDefinitions frame = component(parent, ComponentType.CONTAINER, x, y, width, 25);
		IComponentDefinitions left = sprite(frame.idHash, 58);
		IComponentDefinitions middle = sprite(frame.idHash, 59);
		IComponentDefinitions right = sprite(frame.idHash, 60);
		IComponentDefinitions text = text(frame.idHash, 61, 0, 0, width, 25, label);
		text.usesScripts = true;
		text.anObjectArray1386 = new Object[]{action};
		text.onMouseHoverScript = new Object[]{2924, left.idHash, 4045, middle.idHash, 4047, right.idHash, 4045};
		text.onMouseLeaveScript = new Object[]{2924, left.idHash, 4044, middle.idHash, 4046, right.idHash, 4044};
		return new Button(frame, text);
	}

	static boolean handles(int script) {
		return script >= CLOSE && script <= OPEN;
	}

	static boolean open() {
		return current != null && client.BASE_WINDOW_ID == GROUP && !current.overlay.hidden;
	}

	static void key(int key) {
		if (key == ESCAPE_KEY && open())
			current.dismiss();
	}

	static void handle(HookRequest hook, int script) {
		if (current == null || hook.source == null || !current.widgets.contains(hook.source)
				|| client.BASE_WINDOW_ID != GROUP || Login.getLoginStage() != LoginStage.NONE_2)
			return;
		if (script == OPEN && !open()) {
			current.overlay.hidden = false;
			current.start("check");
		} else if (script == CLOSE && open()) {
			current.dismiss();
		} else if (script == PRIMARY && open()) {
			switch (current.state) {
				case OFFER -> current.start("download");
				case READY -> current.restartGame();
				case ERROR -> current.start("check");
				default -> { }
			}
		}
	}

	private void dismiss() {
		if (state == State.RESTARTING)
			return;
		if (job != null)
			job.cancel();
		job = null;
		overlay.hidden = true;
		IComponentDefinitions.redrawComponent(overlay);
	}

	private void show(State state, String messageText, String details, String action) {
		this.state = state;
		message.text = messageText;
		notes.text = details;
		primary.label.text = action;
		primary.frame.hidden = action.isEmpty();
		close.frame.hidden = state == State.RESTARTING;
		close.label.text = state == State.DOWNLOADING || state == State.CHECKING ? "Cancel" : "Back";
		IComponentDefinitions.redrawComponent(overlay);
	}

	private void start(String action) {
		if (action.equals("check"))
			show(State.CHECKING, "Checking for updates...", System.getProperty("darkan.updater.notice", ""), "");
		else
			show(State.DOWNLOADING, "Downloading " + targetVersion + "...", "", "");
		job = new Job(action);
		WORKER.execute(job);
	}

	private void restartGame() {
		if (hosting.getAsBoolean()) {
			show(State.READY, "Stop hosting before installing the update.", "", "Restart & Install");
			return;
		}
		show(State.RESTARTING, "Saving and restarting...", "", "");
		Job operation = new Job(null);
		job = operation;
		Thread.ofPlatform().daemon().start(() -> {
			try {
				restart.run();
			} catch (RuntimeException error) {
				error.printStackTrace();
				operation.reply.set("ERROR\tCould not save and restart. The update was not installed.");
			}
		});
	}

	static void updateTitle() {
		if (current != null && !current.reportedTitle && client.GAME_STATE == GameState.UNK_5) {
			current.reportedTitle = true;
			WORKER.execute(() -> {
				try {
					Files.writeString(Path.of(SESSION, "title-ready"), "ready");
				} catch (IOException error) {
					error.printStackTrace();
				}
			});
		}
		if (!open() || current.job == null)
			return;
		String line = current.job.reply.getAndSet(null);
		if (line != null)
			current.receive(line.split("\t", -1));
	}

	private void receive(String[] reply) {
		switch (reply[0]) {
			case "OFFER" -> {
				targetVersion = reply[2];
				show(State.OFFER, "Installed " + reply[1] + "<br>Available " + targetVersion
						+ " (" + formatBytes(Long.parseLong(reply[3])) + ")", reply[4], "Download");
			}
			case "CURRENT" -> {
				String notice = System.getProperty("darkan.updater.notice", "");
				show(State.CURRENT, "You're up to date (" + reply[1] + ").", notice, "");
			}
			case "PROGRESS" -> show(State.DOWNLOADING, "Downloading " + targetVersion + "... " + reply[1] + "%", "", "");
			case "READY" -> show(State.READY, "Update " + reply[1] + " is ready.", "Restart to install it.", "Restart & Install");
			case "ERROR" -> show(State.ERROR, reply[1], "", "Try again");
			default -> { }
		}
	}

	private static String formatBytes(long bytes) {
		if (bytes < 1024)
			return bytes + " B";
		if (bytes < 1024 * 1024)
			return String.format(Locale.ROOT, "%.1f KiB", bytes / 1024.0);
		return String.format(Locale.ROOT, "%.1f MiB", bytes / (1024.0 * 1024));
	}

	private record Button(IComponentDefinitions frame, IComponentDefinitions label) { }

	private static final class Job implements Runnable {
		final AtomicReference<String> reply = new AtomicReference<>();
		private final String action;
		private volatile Process process;
		private volatile boolean cancelled;

		Job(String action) {
			this.action = action;
		}

		void cancel() {
			cancelled = true;
			Process running = process;
			if (running != null)
				running.destroyForcibly();
		}

		@Override
		public void run() {
			if (cancelled)
				return;
			try {
				ProcessBuilder helper = new ProcessBuilder(PYTHON, "-B", "-u", SCRIPT, action, SESSION)
						.redirectError(ProcessBuilder.Redirect.INHERIT);
				helper.environment().put("PYTHONIOENCODING", "utf-8");
				process = helper.start();
				if (cancelled)
					process.destroyForcibly();
				boolean complete = false;
				try (BufferedReader input = new BufferedReader(new InputStreamReader(
						process.getInputStream(), StandardCharsets.UTF_8))) {
					String line;
					while ((line = input.readLine()) != null) {
						if (line.startsWith("PROGRESS\t")) {
							reply.set(line);
						} else if (line.matches("(OFFER|CURRENT|READY|ERROR)\t.*")) {
							reply.set(line);
							complete = true;
						}
					}
				}
				if (process.waitFor() != 0 || !complete)
					reply.set("ERROR\tThe update helper stopped. Please try again.");
			} catch (InterruptedException interrupted) {
				cancel();
				Thread.currentThread().interrupt();
			} catch (IOException error) {
				reply.set("ERROR\tCould not start the update helper.");
			}
		}
	}
}
