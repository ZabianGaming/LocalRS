package com.rs.jagex;

import java.awt.Canvas;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;

public final class ShiftClickDropTest {
	private static final int INVENTORY = 679 << 16;

	private static void check(boolean condition, String message) {
		if (!condition)
			throw new AssertionError(message);
	}

	public static void main(String[] args) {
		try {
			checkMouseModifier();
			checkInventoryMenu();
			System.out.println("Shift-click inventory drop and mouse modifier checks passed");
		} finally {
			client.LOBBY_CONNECTION_CONTEXT.pinger.finishPingRequest();
			client.GAME_CONNECTION_CONTEXT.pinger.finishPingRequest();
		}
	}

	private static void checkMouseModifier() {
		Canvas canvas = new Canvas();
		CanvasKeyRecorder keys = new CanvasKeyRecorder(canvas);
		Class209_Sub1 mouse = new Class209_Sub1(canvas);
		MouseRecord shifted = press(canvas, mouse, MouseEvent.BUTTON1, InputEvent.SHIFT_DOWN_MASK);
		check(ShiftClickDrop.shiftActive(shifted, keys), "A queued Shift-click survives releasing the key");
		keys.aBoolArray8048[81] = true;
		MouseRecord plain = press(canvas, mouse, MouseEvent.BUTTON1, 0);
		check(!ShiftClickDrop.shiftActive(plain, keys), "Pressing Shift after a normal click does not turn it into a drop");
		MouseRecord right = press(canvas, mouse, MouseEvent.BUTTON3, InputEvent.SHIFT_DOWN_MASK);
		check(!ShiftClickDrop.shiftActive(right, keys), "Shift-right-click retains context menu behavior");
		check(ShiftClickDrop.shiftActive(null, keys), "Holding Shift updates the hover action");
		keys.aBoolArray8048[81] = false;
		check(!ShiftClickDrop.shiftActive(null, keys), "Releasing Shift restores the ordinary hover action");
		mouse.method3584();
		keys.method13387();
	}

	private static MouseRecord press(Canvas canvas, Class209_Sub1 mouse, int button, int modifiers) {
		mouse.mousePressed(new MouseEvent(canvas, MouseEvent.MOUSE_PRESSED, 0L, modifiers, 10, 10, 1, false, button));
		mouse.method3589();
		return mouse.nextSubmission();
	}

	private static void checkInventoryMenu() {
		Class223.CURRENT_LANGUAGE = Language.ENGLISH;
		CS2ReturnValue.method8739();
		IComponentDefinitions item = new IComponentDefinitions();
		item.idHash = INVENTORY;
		item.slotId = 4;
		item.containerItemId = 1511;
		item.useOnName = "Logs";
		item.optionNames = new String[10];
		item.optionNames[0] = "Light";
		item.optionNames[7] = "Drop";
		item.optionNames[9] = "Examine";
		item.events = new IFEvents((1 << 1) | (1 << 8) | (1 << 10), -1);
		MenuActionEvent primary = buildMenu(item);
		MenuActionEvent drop = ShiftClickDrop.findDropAction(Class20.aClass482_171, primary, Language.ENGLISH);
		check("Light".equals(primary.aString9576), "Unmodified inventory menu retains its primary action");
		check(drop != null && drop.menuAction == MenuAction.IF_BUTTONX2 && drop.aLong9584 == 8,
				"Shift-click selects the real inventory drop packet option");
		check(drop.anInt9581 == 4 && drop.itemId == 1511, "Selected action carries the exact item and slot");
		check(Class20.aClass482_171.tail.previous == primary, "The normal menu order is preserved");

		item.optionNames[7] = "Destroy";
		primary = buildMenu(item);
		check(ShiftClickDrop.findDropAction(Class20.aClass482_171, primary, Language.ENGLISH) == null,
				"Destroy is never promoted to a shift-drop action");
		item.optionNames[7] = "Drop";
		item.events = new IFEvents(1 << 1, -1);
		primary = buildMenu(item);
		check(ShiftClickDrop.findDropAction(Class20.aClass482_171, primary, Language.ENGLISH) == null,
				"Disabled Drop options are respected");
		item.idHash = 763 << 16;
		item.events = new IFEvents((1 << 1) | (1 << 8), -1);
		primary = buildMenu(item);
		check(ShiftClickDrop.findDropAction(Class20.aClass482_171, primary, Language.ENGLISH) == null,
				"Other item interfaces keep their normal actions");
	}

	private static MenuActionEvent buildMenu(IComponentDefinitions item) {
		HitsplatDefinitions.method3851();
		Class455.iComponentOnIComponent(item);
		return (MenuActionEvent) Class20.aClass482_171.tail.previous;
	}
}
