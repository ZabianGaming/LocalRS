package com.rs.jagex;

/** Shared minimap projection used for the map texture, markers and walking clicks. */
final class MinimapZoomControls {
	static final int DEFAULT_DISTANCE = 256;
	static final int MIN_DISTANCE = 128;
	static final int MAX_DISTANCE = 512;
	private static final int STEP_PER_SENSITIVITY = 4;

	private MinimapZoomControls() {
	}

	static int clampDistance(int distance) {
		return Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE, distance));
	}

	static int adjustedDistance(int distance, int rotation, int sensitivity) {
		long next = (long) distance + (long) rotation * STEP_PER_SENSITIVITY * CameraZoomControls.clampSensitivity(sensitivity);
		return (int) Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE, next));
	}

	static void zoomByWheel(int rotation, int sensitivity) {
		if (Class393.preferences == null)
			return;
		int previous = Class393.preferences.getMinimapZoomDistance();
		int next = adjustedDistance(previous, rotation, sensitivity);
		if (previous != next) {
			Class393.preferences.setMinimapZoomDistance(next);
			Class190.savePreferences();
		}
	}

	static int angle() {
		int rotation = Camera.STATE == Camera.CamState.IDK_4 ? 0 : client.anInt7255;
		return ((int) Camera.camAngleY + rotation) & 0x3fff;
	}

	static int effectiveDistance() {
		int distance = Class393.preferences == null ? DEFAULT_DISTANCE : Class393.preferences.getMinimapZoomDistance();
		int jitter = Camera.STATE == Camera.CamState.IDK_4 ? 0 : client.anInt7203;
		return clampDistance(distance + jitter);
	}

	static int spriteScale() {
		return 4096 * DEFAULT_DISTANCE / effectiveDistance();
	}

	static int scaleForDisplay(int value) {
		return value * DEFAULT_DISTANCE / effectiveDistance();
	}

	static int scaleForWorld(int value) {
		return value * effectiveDistance() >> 8;
	}

	static int visibleWorldRadius(int viewportRadius) {
		return (viewportRadius * effectiveDistance() + DEFAULT_DISTANCE - 1) / DEFAULT_DISTANCE;
	}
}
