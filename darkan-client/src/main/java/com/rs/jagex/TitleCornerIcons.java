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
	/** The icon sprites: three speaker levels, the wrench and the cross, then the same five on hover. */
	private static final int FIRST_GLYPH = 4117;
	private static final int FIRST_HOVER_GLYPH = 4122;
	private static final int LAST_GLYPH = 4126;
	/** The icons' black background tops out at this brightness; anything brighter is the white symbol. */
	private static final int BACKGROUND_BRIGHTNESS = 84;
	private static final int SIZE = TitleWidgets.BUTTON_HEIGHT * 2;
	private static final int GAP = 8;
	/** The cache draws each icon at 18 by 14; the larger buttons draw it at twice that. */
	private static final int ICON_WIDTH = 36;
	private static final int ICON_HEIGHT = 28;
	private static final int MARGIN = 12;
	/** The cache's sound script widens the 63 px strip to reveal the volume slider beside it. */
	private static final int ORIGINAL_WIDTH = 63;
	private static final int COLLAPSED_WIDTH = SIZE * 3 + GAP * 2;
	private static final int EXPANDED_WIDTH = COLLAPSED_WIDTH + GAP + 68;
	private static IComponentDefinitions strip;
	private static boolean expanded;
	private static IComponentDefinitions[] icons;
	private static TitleWidgets.Frame[] frames;
	private static boolean[] lit;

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
		icons = new IComponentDefinitions[]{widgets[QUIT], widgets[SETTINGS], widgets[SOUND]};
		frames = new TitleWidgets.Frame[icons.length];
		lit = new boolean[icons.length];
		for (int index = 0; index < icons.length; index++)
			frames[index] = place(ui, background, icons[index], index);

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
	private static TitleWidgets.Frame place(TitleWidgets ui, IComponentDefinitions background, IComponentDefinitions icon, int index) {
		TitleWidgets.Frame frame = ui.frame(background.idHash, slot(index), 0, SIZE, SIZE);
		frame.container().aspectXType = 2;
		icon.baseWidth = ICON_WIDTH;
		icon.baseHeight = ICON_HEIGHT;
		icon.basePositionX = slot(index) + (SIZE - icon.baseWidth) / 2;
		icon.basePositionY = (SIZE - icon.baseHeight) / 2;
		return frame;
	}

	/** Whether {@code spriteId} is one of the icon sprites, which lose their black background. */
	static boolean isGlyph(int spriteId) {
		return spriteId >= FIRST_GLYPH && spriteId <= LAST_GLYPH;
	}

	/**
	 * The sprite to load for {@code spriteId}. A hover sprite loads its plain version instead: the
	 * cut-out symbols look the same, and the frame shows the hover.
	 */
	static int glyphSource(int spriteId) {
		return spriteId >= FIRST_HOVER_GLYPH && spriteId <= LAST_GLYPH ? spriteId - (FIRST_HOVER_GLYPH - FIRST_GLYPH) : spriteId;
	}

	/** Keeps only the icon's white symbol, with its soft gray edges turned into partial transparency. */
	static void cutOutGlyph(SpriteDefinitions sprite) {
		int[] palette = sprite.pallete;
		int[] white = new int[palette.length];
		java.util.Arrays.fill(white, 0xFFFFFF);
		byte[] alpha = new byte[sprite.pixels.length];
		for (int index = 0; index < alpha.length; index++) {
			int colour = palette[sprite.pixels[index] & 0xFF];
			int brightness = Math.max(colour >> 16 & 0xFF, Math.max(colour >> 8 & 0xFF, colour & 0xFF));
			int opacity = (brightness - BACKGROUND_BRIGHTNESS) * 255 / (0xFE - BACKGROUND_BRIGHTNESS);
			alpha[index] = (byte) Math.max(0, Math.min(255, opacity));
		}
		sprite.pallete = white;
		sprite.alpha = alpha;
	}

	/**
	 * Keeps the strip in this layout after the cache's sound script moves or resizes it, while
	 * following that script's choice to show or hide the volume slider. Also lights each frame while
	 * the cache shows its icon's hover sprite.
	 */
	static void updateTitle() {
		if (strip == null || client.BASE_WINDOW_ID != LocalMultiplayerMenu.TITLE_GROUP)
			return;
		for (int index = 0; index < icons.length; index++) {
			int sprite = icons[index].spriteId;
			boolean hovered = sprite >= FIRST_HOVER_GLYPH && sprite <= LAST_GLYPH;
			if (hovered != lit[index]) {
				lit[index] = hovered;
				TitleWidgets.highlight(frames[index], hovered);
			}
		}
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
