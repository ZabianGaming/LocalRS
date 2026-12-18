package com.rs.jagex;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Builds title-screen widgets from the title interface's own frames, fonts and button sprites. */
final class TitleWidgets {
	static final int BUTTON_HEIGHT = 25;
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
		IComponentDefinitions frame = component(parent, ComponentType.CONTAINER, x, y, width, BUTTON_HEIGHT);
		IComponentDefinitions left = sprite(frame.idHash, 58);
		IComponentDefinitions middle = sprite(frame.idHash, 59);
		IComponentDefinitions right = sprite(frame.idHash, 60);
		IComponentDefinitions text = text(frame.idHash, 61, 0, 0, width, BUTTON_HEIGHT, label);
		text.usesScripts = true;
		text.anObjectArray1386 = new Object[]{action};
		text.onMouseHoverScript = new Object[]{2924, left.idHash, 4045, middle.idHash, 4047, right.idHash, 4045};
		text.onMouseLeaveScript = new Object[]{2924, left.idHash, 4044, middle.idHash, 4046, right.idHash, 4044};
		return new Button(frame, text);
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
}
