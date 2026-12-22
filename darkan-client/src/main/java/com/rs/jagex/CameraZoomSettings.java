package com.rs.jagex;

import java.util.Arrays;

/** Adds a client-side sensitivity slider to the native Options tab. */
final class CameraZoomSettings {
	static final int GROUP = 261;
	private static final int ROOT = GROUP << 16 | 8;
	private static final int ORIGINAL_COMPONENTS = 32;
	private static final int SLIDER = -112;
	private static final int WHEEL = -113;
	private static final int HIT_X = 107;
	private static final int TRACK_START = 6;
	private static final int TRACK_LENGTH = 56;
	private static final int THUMB_WIDTH = 8;
	private static CameraZoomSettings current;

	private final Interface settings;
	private final IComponentDefinitions[] widgets;
	private final IComponentDefinitions thumb;
	private final IComponentDefinitions valueLabel;
	private final IComponentDefinitions hitArea;
	private int nextComponent = ORIGINAL_COMPONENTS;

	static void attach(Interface settings) {
		if (settings.components.length == ORIGINAL_COMPONENTS && settings.components[8] != null
				&& settings.components[9] != null)
			current = new CameraZoomSettings(settings);
	}

	private CameraZoomSettings(Interface settings) {
		this.settings = settings;
		widgets = Arrays.copyOf(settings.components, ORIGINAL_COMPONENTS + 5);
		settings.components = widgets;
		settings.iComponentDefinitions = null;

		label("Zoom sensitivity", 6, 18, 100, 20, false);
		figure(HIT_X + TRACK_START, 27, TRACK_LENGTH, 4, 0x786856);
		thumb = figure(HIT_X + TRACK_START - THUMB_WIDTH / 2, 22, THUMB_WIDTH, 14, 0xff9933);
		valueLabel = label("", 174, 18, 16, 20, true);
		hitArea = widget(ComponentType.CONTAINER, HIT_X, 18, 67, 20);
		hitArea.usesScripts = true;
		hitArea.noClickThrough = true;
		hitArea.anObjectArray1386 = new Object[]{SLIDER};
		hitArea.anObjectArray1319 = new Object[]{SLIDER};
		hitArea.anObjectArray1302 = new Object[]{SLIDER};
		hitArea.anObjectArray1412 = new Object[]{WHEEL};
		refresh(false);
	}

	private IComponentDefinitions widget(ComponentType type, int x, int y, int width, int height) {
		IComponentDefinitions widget = new IComponentDefinitions();
		widget.idHash = GROUP << 16 | nextComponent;
		widget.parent = ROOT;
		widget.type = type;
		widget.basePositionX = x;
		widget.basePositionY = y;
		widget.baseWidth = width;
		widget.baseHeight = height;
		widgets[nextComponent++] = widget;
		return widget;
	}

	private IComponentDefinitions label(String text, int x, int y, int width, int height, boolean centered) {
		IComponentDefinitions label = widget(ComponentType.TEXT, x, y, width, height);
		label.fontId = widgets[9].fontId;
		label.color = widgets[9].color;
		label.shadow = widgets[9].shadow;
		label.textHorizontalAli = centered ? 1 : 0;
		label.textVerticalAli = 1;
		label.text = text;
		return label;
	}

	private IComponentDefinitions figure(int x, int y, int width, int height, int color) {
		IComponentDefinitions figure = widget(ComponentType.FIGURE, x, y, width, height);
		figure.filled = true;
		figure.color = color;
		return figure;
	}

	static int sensitivityAt(int mouseX) {
		int progress = Math.max(0, Math.min(TRACK_LENGTH, mouseX - TRACK_START));
		return CameraZoomControls.MIN_SENSITIVITY + Math.round((float) progress / TRACK_LENGTH
				* (CameraZoomControls.MAX_SENSITIVITY - CameraZoomControls.MIN_SENSITIVITY));
	}

	private void refresh(boolean redraw) {
		int value = Class393.preferences == null ? CameraZoomControls.DEFAULT_SENSITIVITY : Class393.preferences.getZoomSensitivity();
		int position = Math.round((float) (value - CameraZoomControls.MIN_SENSITIVITY) * TRACK_LENGTH
				/ (CameraZoomControls.MAX_SENSITIVITY - CameraZoomControls.MIN_SENSITIVITY));
		thumb.basePositionX = HIT_X + TRACK_START + position - THUMB_WIDTH / 2;
		valueLabel.text = Integer.toString(value);
		if (redraw) {
			IComponentDefinitions.redrawComponent(thumb);
			IdentikitDefinition.method913(settings, thumb);
			IComponentDefinitions.redrawComponent(valueLabel);
		}
	}

	static boolean handleHook(HookRequest hook) {
		int script = (Integer) hook.params[0];
		if (script != SLIDER && script != WHEEL)
			return false;
		if (current == null || hook.source != current.hitArea || Class393.preferences == null)
			return true;
		int previous = Class393.preferences.getZoomSensitivity();
		int value = script == WHEEL ? CameraZoomControls.clampSensitivity(previous - hook.mouseY) : sensitivityAt(hook.mouseX);
		if (value != previous) {
			Class393.preferences.setZoomSensitivity(value);
			current.refresh(true);
			Class190.savePreferences();
		}
		return true;
	}
}
