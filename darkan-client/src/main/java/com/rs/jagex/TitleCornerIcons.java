package com.rs.jagex;

/**
 * Restyles the cache title screen's top-right sound, settings and quit icons as framed square
 * buttons that match the other title buttons. The icons keep their own widgets, so every cache
 * script that clicks, hovers or updates them still works.
 */
final class TitleCornerIcons {
	private static final int STRIP = 81;
	private static final int STRIP_BACKGROUND = 82;
	private static final int STRIP_BACKGROUND_SPRITE = 4128;
	private static final int QUIT = 83;
	private static final int SETTINGS = 107;
	private static final int SOUND = 108;
	private static final int SOUND_HOVER = 109;
	private static final int VOLUME = 110;
	private static final int SIZE = TitleWidgets.BUTTON_HEIGHT;
	private static final int GAP = 6;
	private static final int MARGIN = 12;
	/** The cache's sound script widens the 63 px strip to reveal the volume slider beside it. */
	private static final int ORIGINAL_WIDTH = 63;
	private static final int COLLAPSED_WIDTH = SIZE * 3 + GAP * 2;
	private static final int EXPANDED_WIDTH = COLLAPSED_WIDTH + GAP + 68;
	private static IComponentDefinitions strip;
	private static boolean expanded;

	private TitleCornerIcons() {
	}

	static void attach(Interface title) {
		IComponentDefinitions[] widgets = title.components;
		if (widgets.length <= VOLUME || widgets[STRIP] == null || widgets[STRIP_BACKGROUND] == null
				|| widgets[STRIP_BACKGROUND].type != ComponentType.SPRITE
				|| widgets[STRIP_BACKGROUND].spriteId != STRIP_BACKGROUND_SPRITE
				|| widgets[QUIT] == null || widgets[SETTINGS] == null || widgets[SOUND] == null
				|| widgets[SOUND_HOVER] == null || widgets[VOLUME] == null)
			return;
		strip = widgets[STRIP];
		expanded = false;
		applyStripLayout();

		// The background sits before the icons in draw order, so the button frames drawn inside it
		// stay behind the icons.
		IComponentDefinitions background = widgets[STRIP_BACKGROUND];
		background.type = ComponentType.CONTAINER;
		background.spriteId = -1;
		background.basePositionX = background.basePositionY = 0;
		background.baseWidth = COLLAPSED_WIDTH;
		background.baseHeight = SIZE;

		TitleWidgets ui = new TitleWidgets(title);
		place(ui, background, widgets[QUIT], 0);
		place(ui, background, widgets[SETTINGS], 1);
		place(ui, background, widgets[SOUND], 2);

		IComponentDefinitions soundHover = widgets[SOUND_HOVER];
		soundHover.basePositionX = slot(2);
		soundHover.basePositionY = 0;
		soundHover.aspectWidthType = 0;
		soundHover.baseWidth = soundHover.baseHeight = SIZE;
		IComponentDefinitions volume = widgets[VOLUME];
		volume.basePositionX = slot(3);
		volume.basePositionY = (SIZE - volume.baseHeight) / 2;
		ui.install();
	}

	/** Frames one icon in slot {@code index}, counted from the right. */
	private static void place(TitleWidgets ui, IComponentDefinitions background, IComponentDefinitions icon, int index) {
		TitleWidgets.Frame frame = ui.frame(background.idHash, slot(index), 0, SIZE, SIZE);
		// The icons light up through their own cache hover sprites.
		frame.container().aspectXType = 2;
		icon.basePositionX = slot(index) + (SIZE - icon.baseWidth) / 2;
		icon.basePositionY = (SIZE - icon.baseHeight) / 2;
	}

	/**
	 * Keeps the strip in this layout after the cache's sound script moves or resizes it, while
	 * following that script's choice to show or hide the volume slider.
	 */
	static void updateTitle() {
		if (strip == null || client.BASE_WINDOW_ID != LocalMultiplayerMenu.TITLE_GROUP)
			return;
		int width = strip.baseWidth;
		boolean ours = strip.basePositionX == MARGIN && strip.basePositionY == MARGIN && strip.baseHeight == SIZE
				&& width == (expanded ? EXPANDED_WIDTH : COLLAPSED_WIDTH);
		if (ours)
			return;
		if (width != COLLAPSED_WIDTH && width != EXPANDED_WIDTH)
			expanded = width > ORIGINAL_WIDTH;
		applyStripLayout();
		Class516.method8867(false);
		IComponentDefinitions.redrawComponent(strip);
	}

	private static void applyStripLayout() {
		strip.basePositionX = strip.basePositionY = MARGIN;
		strip.baseWidth = expanded ? EXPANDED_WIDTH : COLLAPSED_WIDTH;
		strip.baseHeight = SIZE;
	}

	private static int slot(int index) {
		return index * (SIZE + GAP);
	}
}
