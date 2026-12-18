package com.rs.jagex;

/** Routes wheel input to the camera only when the mouse is over the game scene. */
final class CameraZoomControls {

	static final int MIN_SENSITIVITY = 1;
	static final int MAX_SENSITIVITY = 10;
	static final int DEFAULT_SENSITIVITY = 5;
	static final int MIN_ZOOM = -50;
	static final int MAX_ZOOM = 1700;
	private static final int STEP_PER_SENSITIVITY = 12;
	private static boolean sceneHovered;
	private static boolean interfaceHovered;

	private CameraZoomControls() {
	}

	static int clampSensitivity(int sensitivity) {
		return Math.max(MIN_SENSITIVITY, Math.min(MAX_SENSITIVITY, sensitivity));
	}

	static int adjustedZoom(int zoom, int rotation, int sensitivity) {
		long distance = (long) zoom + (long) rotation * STEP_PER_SENSITIVITY * clampSensitivity(sensitivity);
		return (int) Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, distance));
	}

	static void beginFrame() {
		sceneHovered = false;
		interfaceHovered = false;
	}

	static void hoverScene() {
		sceneHovered = true;
	}

	static void hoverInterface() {
		interfaceHovered = true;
	}

	static boolean sceneOwnsWheel() {
		return sceneHovered && !interfaceHovered;
	}

	static void finishFrame() {
		if (client.anInt7191 == 0 || !sceneOwnsWheel() || client.GAME_STATE != GameState.LOGGED_INGAME
				|| (Camera.STATE != Camera.CamState.FOLLOW_PLAYER && Camera.STATE != Camera.CamState.IDK_4)
				|| GraphNode_Sub1_Sub3_Sub1.method16081() || Class20.aBool161 || ChatCameraControls.centralInterfaceOpen())
			return;
		// Staff already use Ctrl+Shift+wheel to move between planes.
		if (client.PLAYER_RIGHTS > 0 && PlaySoundJingleCutsceneAction.keyRecorder.held(82)
				&& PlaySoundJingleCutsceneAction.keyRecorder.held(81))
			return;
		int sensitivity = Class393.preferences == null ? DEFAULT_SENSITIVITY : Class393.preferences.getZoomSensitivity();
		HitbarDefinitions.CAMERA_ZOOM = adjustedZoom(HitbarDefinitions.CAMERA_ZOOM, client.anInt7191, sensitivity);
	}
}
