package com.rs.jagex;

/** Selects the inventory's existing Drop action while Shift is held. */
final class ShiftClickDrop {
	private static final int INVENTORY_COMPONENT = 679 << 16;
	private static final int DROP_OPTION = 8;
	private static final int SHIFT_KEY = 81;

	private ShiftClickDrop() {
	}

	static boolean shiftActive(MouseRecord mouse, KeyRecorder keys) {
		// Use the modifier at the time of the click, even if Shift is released before this frame.
		return mouse == null ? keys.held(SHIFT_KEY) : mouse.getClickType() == 0 && mouse.shiftDown;
	}

	static MenuActionEvent findDropAction(NodeCollection actions, MenuActionEvent primary, Language language) {
		if (primary == null || primary.anInt9582 != INVENTORY_COMPONENT || primary.anInt9581 < 0
				|| primary.anInt9581 >= 28 || primary.itemId < 0 || primary.menuAction == null || !primary.menuAction.isIFClick())
			return null;
		String dropLabel = LocalizedText.DROP.translate(language);
		if (dropLabel == null)
			dropLabel = LocalizedText.DROP.translate(Language.ENGLISH);
		for (Node node = actions.tail.previous; node != actions.tail; node = node.previous) {
			MenuActionEvent action = (MenuActionEvent) node;
			if (action.menuAction == MenuAction.IF_BUTTONX2 && action.aLong9584 == DROP_OPTION
					&& action.anInt9582 == INVENTORY_COMPONENT && action.anInt9581 == primary.anInt9581
					&& action.itemId == primary.itemId && dropLabel.equalsIgnoreCase(action.aString9576))
				return action;
		}
		return null;
	}
}
