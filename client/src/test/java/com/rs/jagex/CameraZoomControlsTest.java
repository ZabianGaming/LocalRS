package com.rs.jagex;

import java.awt.Canvas;
import java.awt.event.MouseWheelEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public final class CameraZoomControlsTest {
	private static void check(boolean condition, String message) {
		if (!condition)
			throw new AssertionError(message);
	}

	public static void main(String[] args) throws Exception {
		Path preferencesDirectory = Files.createTempDirectory("camera-zoom-settings");
		try {
			Engine.aFile3264 = preferencesDirectory.toFile();
			Files.createFile(preferencesDirectory.resolve("preferences.dat"));
			Engine.MAX_MEMORY = 512;
			Engine.AVAILABLE_PROCESSORS = 4;
			Class402.aString4828 = "amd64";
			client.CURRENT_GAME = Game.LOCAL_RS;
			Class393.preferences = new GamePreferences(Game.LOCAL_RS);
			checkPreferences();
			checkWheelRouting();
			checkMinimapProjection();
			checkSlider(preferencesDirectory);
			System.out.println("Camera and minimap wheel zoom, projections and sensitivity settings passed");
		} finally {
			client.LOBBY_CONNECTION_CONTEXT.pinger.finishPingRequest();
			client.GAME_CONNECTION_CONTEXT.pinger.finishPingRequest();
			Files.deleteIfExists(preferencesDirectory.resolve("preferences.dat"));
			Files.deleteIfExists(preferencesDirectory);
		}
	}

	private static void checkPreferences() {
		GamePreferences preferences = Class393.preferences;
		check(preferences.getZoomSensitivity() == 5, "Default sensitivity");
		check(preferences.getMinimapZoomDistance() == 256, "Default minimap zoom");
		preferences.setZoomSensitivity(8);
		preferences.setMinimapZoomDistance(384);
		preferences.loginBackground = 1;
		ByteBuf encoded = preferences.encode();
		byte[] saved = Arrays.copyOf(encoded.buffer, encoded.index);
		GamePreferences restored = new GamePreferences(new ByteBuf(saved), Game.LOCAL_RS);
		check(restored.getZoomSensitivity() == 8 && restored.loginBackground == 1, "Saved sensitivity and login background round-trip");
		check(restored.getMinimapZoomDistance() == 384, "Saved minimap zoom round-trip");
		GamePreferences legacy = new GamePreferences(new ByteBuf(Arrays.copyOf(saved, 37)), Game.LOCAL_RS);
		check(legacy.getZoomSensitivity() == 5 && legacy.loginBackground == 1, "Older preferences retain their values and use default sensitivity");
		GamePreferences cameraOnly = new GamePreferences(new ByteBuf(Arrays.copyOf(saved, 38)), Game.LOCAL_RS);
		check(cameraOnly.getZoomSensitivity() == 8 && cameraOnly.getMinimapZoomDistance() == 256, "Camera-only preferences retain sensitivity and default minimap zoom");
		saved[37] = 0;
		check(new GamePreferences(new ByteBuf(saved), Game.LOCAL_RS).getZoomSensitivity() == 5, "Invalid saved sensitivity uses the default");
		saved[38] = 0;
		saved[39] = 0;
		check(new GamePreferences(new ByteBuf(saved), Game.LOCAL_RS).getMinimapZoomDistance() == 256, "Invalid saved minimap zoom uses the default");
		preferences.setZoomSensitivity(-1);
		check(preferences.getZoomSensitivity() == 1, "Minimum sensitivity clamp");
		preferences.setZoomSensitivity(99);
		check(preferences.getZoomSensitivity() == 10, "Maximum sensitivity clamp");
		preferences.setZoomSensitivity(5);
		preferences.setMinimapZoomDistance(256);
	}

	private static void checkWheelRouting() {
		check(CameraZoomControls.adjustedZoom(600, -1, 5) == 540, "Scroll up zooms in");
		check(CameraZoomControls.adjustedZoom(600, 2, 5) == 720, "Multiple wheel notches zoom out");
		check(CameraZoomControls.adjustedZoom(600, 1, 1) == 612, "Low sensitivity");
		check(CameraZoomControls.adjustedZoom(600, 1, 10) == 720, "High sensitivity");
		check(CameraZoomControls.adjustedZoom(600, Integer.MIN_VALUE, 10) == -50, "Minimum zoom clamp");
		check(CameraZoomControls.adjustedZoom(600, Integer.MAX_VALUE, 10) == 1700, "Maximum zoom clamp");

		Canvas canvas = new Canvas();
		Class209_Sub1 recorder = new Class209_Sub1(canvas);
		recorder.mouseWheelMoved(new MouseWheelEvent(canvas, MouseWheelEvent.MOUSE_WHEEL,
				System.currentTimeMillis(), 0, 20, 20, 0, false, MouseWheelEvent.WHEEL_UNIT_SCROLL, 3, -2));
		recorder.method3578();
		MouseRecord record = recorder.nextSubmission();
		check(record != null && record.getClickType() == 6 && record.getMeta() == -2, "Plain wheel events reach the client input queue");
		record.cache();
		recorder.method12907();

		client.GAME_STATE = GameState.LOGGED_INGAME;
		client.OPEN_INTERFACES = new IterableNodeMap(8);
		Camera.STATE = Camera.CamState.FOLLOW_PLAYER;
		client.PLAYER_RIGHTS = 0;
		client.anInt7191 = -2;
		HitbarDefinitions.CAMERA_ZOOM = 600;
		CameraZoomControls.beginFrame();
		CameraZoomControls.hoverScene();
		CameraZoomControls.finishFrame();
		check(HitbarDefinitions.CAMERA_ZOOM == 480, "Scene receives normal wheel zoom");
		CameraZoomControls.beginFrame();
		CameraZoomControls.hoverScene();
		CameraZoomControls.hoverInterface();
		CameraZoomControls.finishFrame();
		check(HitbarDefinitions.CAMERA_ZOOM == 480, "An overlapping interface owns the wheel");
		CameraZoomControls.beginFrame();
		CameraZoomControls.hoverInterface();
		CameraZoomControls.hoverScene();
		CameraZoomControls.finishFrame();
		check(HitbarDefinitions.CAMERA_ZOOM == 480, "Interface priority is independent of visitation order");
		CameraZoomControls.beginFrame();
		CameraZoomControls.hoverScene();
		CameraZoomControls.hoverInterface();
		CameraZoomControls.hoverMinimap();
		CameraZoomControls.finishFrame();
		check(HitbarDefinitions.CAMERA_ZOOM == 480 && Class393.preferences.getMinimapZoomDistance() == 216,
				"Minimap wheel zooms only the minimap even though the scene is beneath it");
		CameraZoomControls.beginFrame();
		CameraZoomControls.hoverMinimap();
		CameraZoomControls.hoverInterface();
		CameraZoomControls.finishFrame();
		check(HitbarDefinitions.CAMERA_ZOOM == 480 && Class393.preferences.getMinimapZoomDistance() == 216,
				"A foreground interface over the minimap retains the wheel");
		CameraZoomControls.beginFrame();
		CameraZoomControls.hoverMinimap();
		client.anInt7191 = 2;
		CameraZoomControls.finishFrame();
		check(Class393.preferences.getMinimapZoomDistance() == 256, "Scroll down zooms out on the minimap");
		client.anInt7191 = -2;
		CameraZoomControls.beginFrame();
		CameraZoomControls.hoverScene();
		client.OPEN_INTERFACES.put(new SubInterface(275, 0), 548 << 16 | 29);
		CameraZoomControls.finishFrame();
		check(HitbarDefinitions.CAMERA_ZOOM == 480, "Modal interfaces block zoom");
		client.OPEN_INTERFACES = new IterableNodeMap(8);
		client.GAME_STATE = GameState.UNK_5;
		CameraZoomControls.finishFrame();
		check(HitbarDefinitions.CAMERA_ZOOM == 480, "Zoom is disabled outside gameplay");
	}

	private static void checkMinimapProjection() {
		check(MinimapZoomControls.adjustedDistance(256, -1, 5) == 236, "Minimap scroll up zooms in");
		check(MinimapZoomControls.adjustedDistance(256, 1, 10) == 296, "Minimap shares the adjustable wheel sensitivity");
		check(MinimapZoomControls.adjustedDistance(256, Integer.MIN_VALUE, 10) == 128, "Minimap closest zoom clamp");
		check(MinimapZoomControls.adjustedDistance(256, Integer.MAX_VALUE, 10) == 512, "Minimap farthest zoom clamp");
		Camera.STATE = Camera.CamState.FOLLOW_PLAYER;
		client.anInt7203 = 0;
		client.anInt7255 = 0;
		Class393.preferences.setMinimapZoomDistance(128);
		check(MinimapZoomControls.spriteScale() == 8192 && MinimapZoomControls.visibleWorldRadius(80) == 40,
				"Close zoom scales the texture and limits marker culling to the visible area");
		Class393.preferences.setMinimapZoomDistance(512);
		check(MinimapZoomControls.spriteScale() == 2048 && MinimapZoomControls.visibleWorldRadius(80) == 160,
				"Wide zoom scales the texture and expands the marker culling radius");
		for (int distance : new int[]{128, 256, 384, 512}) {
			Class393.preferences.setMinimapZoomDistance(distance);
			for (int angle : new int[]{0, 1024, 4096, 8192, 15000}) {
				Camera.camAngleY = angle;
				int sine = MinimapZoomControls.scaleForDisplay(Trig.SINE[MinimapZoomControls.angle()]);
				int cosine = MinimapZoomControls.scaleForDisplay(Trig.COSINE[MinimapZoomControls.angle()]);
				int worldX = 36;
				int worldY = -20;
				int screenX = (worldX * cosine + worldY * sine) >> 14;
				int screenY = -((worldY * cosine - worldX * sine) >> 14);
				int inverseSine = MinimapZoomControls.scaleForWorld(Trig.SINE[MinimapZoomControls.angle()]);
				int inverseCosine = MinimapZoomControls.scaleForWorld(Trig.COSINE[MinimapZoomControls.angle()]);
				int clickedX = (screenY * inverseSine + screenX * inverseCosine) >> 14;
				int clickedY = -((screenY * inverseCosine - screenX * inverseSine) >> 14);
				check(Math.abs(clickedX - worldX) <= 3 && Math.abs(clickedY - worldY) <= 3,
						"Click-to-walk remains aligned with minimap markers at zoom " + distance + " and angle " + angle);
			}
		}
		Class393.preferences.setMinimapZoomDistance(256);
		client.anInt7203 = 10;
		client.anInt7255 = 20;
		Camera.camAngleY = 1000;
		check(MinimapZoomControls.effectiveDistance() == 266 && MinimapZoomControls.angle() == 1020,
				"The original rotation and scale variation remain separate from the preference");
		Camera.STATE = Camera.CamState.IDK_4;
		check(MinimapZoomControls.effectiveDistance() == 256 && MinimapZoomControls.angle() == 1000,
				"Free-camera minimap ignores the follow-camera variation");
		Camera.STATE = Camera.CamState.FOLLOW_PLAYER;
		client.anInt7203 = 0;
		client.anInt7255 = 0;
	}

	private static void checkSlider(Path preferencesDirectory) throws Exception {
		check(CameraZoomSettings.sensitivityAt(-100) == 1, "Slider left clamp");
		check(CameraZoomSettings.sensitivityAt(100) == 10, "Slider right clamp");
		IComponentDefinitions[] original = new IComponentDefinitions[32];
		for (int i = 0; i < original.length; i++) {
			original[i] = new IComponentDefinitions();
			original[i].idHash = 261 << 16 | i;
		}
		original[8].width = 190;
		original[8].height = 261;
		original[9].fontId = 3793;
		Interface settings = new Interface(false, original);
		CameraZoomSettings.attach(settings);
		check(settings.components.length == 37 && settings.components[32].text.equals("Zoom sensitivity"), "Native Options tab gains the labelled slider");
		check(settings.components[35].text.equals("5"), "Slider reflects current preference");
		IComponentDefinitions hitArea = settings.components[36];
		HookRequest click = new HookRequest();
		click.source = hitArea;
		click.params = hitArea.anObjectArray1386;
		click.mouseX = 72;
		check(CameraZoomSettings.handleHook(click) && Class393.preferences.getZoomSensitivity() == 10, "Slider click changes sensitivity");
		check(settings.components[35].text.equals("10"), "Slider value updates immediately");
		HookRequest wheel = new HookRequest();
		wheel.source = hitArea;
		wheel.params = hitArea.anObjectArray1412;
		wheel.mouseY = 3;
		check(CameraZoomSettings.handleHook(wheel) && Class393.preferences.getZoomSensitivity() == 7, "Wheel over slider changes the preference instead of the camera");
		byte[] saved = Files.readAllBytes(preferencesDirectory.resolve("preferences.dat"));
		check(new GamePreferences(new ByteBuf(saved), Game.LOCAL_RS).getZoomSensitivity() == 7, "Slider writes the persisted preference");
		CameraZoomSettings.attach(settings);
		check(settings.components.length == 37, "Reopening Settings does not duplicate the slider");
	}
}
