package com.rs.jagex;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Builds title-screen widgets from the title interface's own frames, fonts and button sprites. */
final class TitleWidgets {
	/** Shared size of the title buttons LocalRS adds, slightly larger than the cache's 25 px buttons. */
	static final int BUTTON_HEIGHT = 30;
	static final int BUTTON_WIDTH = 160;
	private static final int END = 4044;
	private static final int HOVER_END = 4045;
	private static final int MIDDLE = 4046;
	private static final int HOVER_MIDDLE = 4047;
	private final Interface title;
	private final List<IComponentDefinitions> widgets = new ArrayList<>();

	TitleWidgets(Interface title) {
		this.title = title;
	}

	IComponentDefinitions component(int parent, ComponentType type, int x, int y, int width, int height) {
		IComponentDefinitions component = new IComponentDefinitions();
		component.type = type;
		component.idHash = LocalMultiplayerMenu.TITLE_GROUP << 16 | (title.components.length + widgets.size());
		component.parent = parent;
		component.basePositionX = x;
		component.basePositionY = y;
		component.baseWidth = width;
		component.baseHeight = height;
		widgets.add(component);
		return component;
	}

	IComponentDefinitions sprite(int parent, int template) {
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

	IComponentDefinitions text(int parent, int template, int x, int y, int width, int height, String value) {
		IComponentDefinitions from = title.components[template];
		IComponentDefinitions text = component(parent, ComponentType.TEXT, x, y, width, height);
		text.fontId = from.fontId;
		text.color = from.color;
		text.shadow = from.shadow;
		text.textVerticalAli = text.textHorizontalAli = 1;
		text.text = value;
		return text;
	}

	/** The title screen's standard button: framed sprites, its button font and the cache hover script. */
	Button button(int parent, int x, int y, int width, String label, int action) {
		Frame frame = frame(parent, x, y, width, BUTTON_HEIGHT);
		IComponentDefinitions text = text(frame.container().idHash, 61, 0, 0, width, BUTTON_HEIGHT, label);
		text.usesScripts = true;
		text.anObjectArray1386 = new Object[]{action};
		text.onMouseHoverScript = frame.hover();
		text.onMouseLeaveScript = frame.leave();
		return new Button(frame.container(), text);
	}

	/**
	 * The button frame alone, built from the cache's 25 px left, middle and right sprites scaled to
	 * {@code height}. The rounded ends stay square, or split a square button between them, and the
	 * middle stretches across the rest.
	 */
	Frame frame(int parent, int x, int y, int width, int height) {
		IComponentDefinitions container = component(parent, ComponentType.CONTAINER, x, y, width, height);
		IComponentDefinitions left = sprite(container.idHash, 58);
		IComponentDefinitions middle = sprite(container.idHash, 59);
		IComponentDefinitions right = sprite(container.idHash, 60);
		int end = Math.min(height, width / 2);
		left.baseWidth = right.baseWidth = end;
		left.baseHeight = right.baseHeight = height;
		middle.basePositionX = end;
		middle.baseWidth = end * 2;
		middle.baseHeight = height;
		middle.hidden = width <= end * 2;
		return new Frame(container,
				new Object[]{2924, left.idHash, HOVER_END, middle.idHash, HOVER_MIDDLE, right.idHash, HOVER_END},
				new Object[]{2924, left.idHash, END, middle.idHash, MIDDLE, right.idHash, END},
				new IComponentDefinitions[]{left, middle, right});
	}

	/** Lights a frame up or back down without its hover script, for widgets that hover on their own. */
	static void highlight(Frame frame, boolean lit) {
		IComponentDefinitions[] pieces = frame.pieces();
		pieces[0].spriteId = pieces[2].spriteId = lit ? HOVER_END : END;
		pieces[1].spriteId = lit ? HOVER_MIDDLE : MIDDLE;
		for (IComponentDefinitions piece : pieces)
			IComponentDefinitions.redrawComponent(piece);
	}

	boolean contains(IComponentDefinitions widget) {
		return widgets.contains(widget);
	}

	/** Appends every built widget to the title interface. */
	void install() {
		int start = title.components.length;
		title.components = Arrays.copyOf(title.components, start + widgets.size());
		for (int index = 0; index < widgets.size(); index++)
			title.components[start + index] = widgets.get(index);
		title.iComponentDefinitions = null;
	}

	record Button(IComponentDefinitions frame, IComponentDefinitions label) { }

	/** A frame container, the hover scripts that light up its sprites, and its left, middle and right sprites. */
	record Frame(IComponentDefinitions container, Object[] hover, Object[] leave, IComponentDefinitions[] pieces) { }
}
