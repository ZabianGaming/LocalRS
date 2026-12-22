package com.rs.jagex;

/** Routes a physical Escape press through the native close and Exit controls. */
final class EscapeShortcut {
	private static final int ESCAPE_KEY = 13;
	private static final int FIXED_ROOT = 548;
	private static final int RESIZABLE_ROOT = 746;
	private static final int WORLD_MAP = 755;
	private static final int CHAT_ROOT = 752;
	private static boolean consumed;

	private EscapeShortcut() {
	}

	static boolean consume(KeyRecord record) {
		if (record.getCode() != ESCAPE_KEY)
			return false;
		if (record.getType() == 0)
			consumed = handlePress();
		else if (record.getType() == 1)
			consumed = false;
		return record.getType() == 2 && consumed;
	}

	static boolean handlePress() {
		if (client.GAME_STATE != GameState.LOGGED_INGAME || GraphNode_Sub1_Sub3_Sub1.method16081())
			return false;
		int root = client.BASE_WINDOW_ID;
		if (root == WORLD_MAP) {
			String search = Class462.VARC_STRING[31];
			return (search == null || search.isEmpty()) && activate(root, 44);
		}
		if (root != FIXED_ROOT && root != RESIZABLE_ROOT)
			return false;
		if (ChatCameraControls.chatInputActive() || nativeTextInputActive())
			return false;
		if (Class20.aBool161) {
			Class316.method5594();
			return true;
		}
		if (ChatCameraControls.centralInterfaceOpen() || subOpen(FIXED_ROOT, 109)
				|| subOpen(RESIZABLE_ROOT, 172) || subOpen(CHAT_ROOT, 13)) {
			LinkedNodeList.closeInterfaces();
			return true;
		}
		return activate(root, root == FIXED_ROOT ? 159 : 195);
	}

	private static boolean nativeTextInputActive() {
		// The native chatbox opens these containers for amount/name prompts and item searches.
		return visible(CHAT_ROOT, 3) || visible(CHAT_ROOT, 7)
				|| (subOpen(CHAT_ROOT, 9) && visible(137, 0)); // Quick Chat's native input.
	}

	private static boolean subOpen(int root, int component) {
		return client.OPEN_INTERFACES.get(root << 16 | component) != null;
	}

	private static boolean activate(int root, int component) {
		if (!visible(root, component))
			return false;
		CutsceneAction_Sub10.method14603(1, root << 16 | component, -1, "");
		return true;
	}

	private static boolean visible(int root, int component) {
		Interface iface = Interface.INTERFACES[root];
		if (iface == null)
			return false;
		IComponentDefinitions widget = iface.getComponent(root << 16 | component);
		while (widget != null) {
			if (widget.hidden)
				return false;
			if (widget.parent == -1)
				return true;
			widget = iface.getComponent(widget.parent);
		}
		return false;
	}
}
