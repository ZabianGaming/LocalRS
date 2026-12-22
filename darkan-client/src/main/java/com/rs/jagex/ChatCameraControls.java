package com.rs.jagex;

/** Keeps camera shortcuts out of the build 727 chat input's native CS2 scripts. */
final class ChatCameraControls {
	private static final int CHAT_INTERFACE = 137;
	private static final int CHAT_TOP = 752;
	private static final int CHAT_SLOT = CHAT_TOP << 16 | 9;
	private static final int CHAT_INPUT = CHAT_INTERFACE << 16 | 55;
	private static final int CHAT_CURSOR = CHAT_INTERFACE << 16 | 56;
	private static final int CHAT_INIT_SCRIPT = 1362;
	private static final int CHAT_KEY_SCRIPT = 73;
	private static final int ENTER_KEY = 84;
	private static final int PRIVATE_MESSAGE_VARC = 1650;
	private static final int CHAT_TEXT_VARC = 1;
	private static final int FIXED_CAMERA = 548 << 16 | 22;
	private static final int RESIZABLE_CAMERA = 746 << 16 | 4;

	private static boolean chatFocused;
	private static int enterPresses;

	private ChatCameraControls() {
	}

	static void beginInputFrame() {
		enterPresses = 0;
		if (client.GAME_STATE != GameState.LOGGED_INGAME)
			chatFocused = false;
	}

	static void recordInitialKey(int key) {
		if (key == ENTER_KEY)
			enterPresses++;
	}

	private static boolean chatAvailable() {
		if (client.GAME_STATE != GameState.LOGGED_INGAME)
			return false;
		SubInterface chat = (SubInterface) client.OPEN_INTERFACES.get(CHAT_SLOT);
		if (chat == null || chat.interfaceId != CHAT_INTERFACE)
			return false;
		IComponentDefinitions input = chatComponent(CHAT_INPUT);
		return input != null && !input.hidden;
	}

	private static IComponentDefinitions chatComponent(int id) {
		Interface chat = Interface.INTERFACES[CHAT_INTERFACE];
		return chat == null ? null : chat.getComponent(id);
	}

	private static boolean privateMessageActive() {
		return Class320.VARC_INT[PRIVATE_MESSAGE_VARC] == 1;
	}

	private static boolean typing() {
		return chatFocused || privateMessageActive();
	}

	static boolean chatInputActive() {
		return chatAvailable() && !dialogueOpen() && typing();
	}

	private static boolean hasDraft() {
		String draft = Class462.VARC_STRING[CHAT_TEXT_VARC];
		return draft != null && !draft.isEmpty();
	}

	private static boolean dialogueOpen() {
		return client.OPEN_INTERFACES.get(CHAT_TOP << 16 | 7) != null
				|| client.OPEN_INTERFACES.get(CHAT_TOP << 16 | 11) != null
				|| client.OPEN_INTERFACES.get(CHAT_TOP << 16 | 13) != null;
	}

	static boolean centralInterfaceOpen() {
		return client.OPEN_INTERFACES.get(548 << 16 | 29) != null
				|| client.OPEN_INTERFACES.get(746 << 16 | 44) != null;
	}

	private static void setFocused(boolean focused) {
		if (chatFocused != focused) {
			chatFocused = focused;
			IComponentDefinitions input = chatComponent(CHAT_INPUT);
			IComponentDefinitions cursor = chatComponent(CHAT_CURSOR);
			if (input != null)
				IComponentDefinitions.redrawComponent(input);
			if (cursor != null)
				IComponentDefinitions.redrawComponent(cursor);
		}
	}

	/** Return true when the native hook should run. All other interface input is unchanged. */
	static boolean allowHook(HookRequest hook, int script) {
		if (hook.source == null || hook.source.idHash != CHAT_INPUT)
			return true;
		if (script == CHAT_INIT_SCRIPT) {
			chatFocused = false;
			return true;
		}
		if (script != CHAT_KEY_SCRIPT || !chatAvailable())
			return true;
		if (GraphNode_Sub1_Sub3_Sub1.method16081() || dialogueOpen())
			return false;

		if (hook.typedKeyCode == ENTER_KEY) {
			// A held Enter generates repeat events; only the physical press toggles chat.
			if (enterPresses == 0)
				return false;
			enterPresses--;
			if (!typing()) {
				setFocused(true);
				return false;
			}
			if (!hasDraft() && !privateMessageActive()) {
				setFocused(false);
				return false;
			}
			return true; // Let CS2 send messages, commands, and private/channel chat normally.
		}

		// Retain the existing reply, quick-chat, and staff navigation shortcuts.
		return typing() || switch (hook.typedKeyCode) {
			case 9, 10, 11, 80, 104, 105 -> true;
			default -> false;
		};
	}

	static void afterHook(HookRequest hook, int script) {
		if (script == CHAT_KEY_SCRIPT && hook.source != null && hook.source.idHash == CHAT_INPUT
				&& hook.typedKeyCode == ENTER_KEY && chatAvailable() && !hasDraft() && !privateMessageActive())
			setFocused(false);
	}

	static boolean heldForWidget(IComponentDefinitions component, int key, KeyRecorder recorder) {
		if (component.idHash != FIXED_CAMERA && component.idHash != RESIZABLE_CAMERA)
			return recorder.held(key);
		// The resizable cache already reserves four separate WASD bindings. Route those keys
		// through the functioning arrow-key bindings so both window modes behave identically.
		int alias = switch (key) {
			case 98 -> 33; // Up / W
			case 99 -> 49; // Down / S
			case 97 -> 50; // Right / D
			case 96 -> 48; // Left / A
			default -> -1;
		};
		if (key == 33 || key == 49 || key == 50 || key == 48)
			return false;
		return recorder.held(key) || (alias != -1 && chatAvailable() && !typing()
				&& !dialogueOpen() && !centralInterfaceOpen() && !GraphNode_Sub1_Sub3_Sub1.method16081()
				&& !recorder.held(81) && !recorder.held(82) && !recorder.held(86) && recorder.held(alias));
	}

	static String displayText(IComponentDefinitions component) {
		if (component.idHash == CHAT_INPUT && chatAvailable() && !typing() && !hasDraft()
				&& component.text.isEmpty())
			return "Press Enter to chat";
		return component.text;
	}

	static boolean hideCursor(IComponentDefinitions component) {
		return component.idHash == CHAT_CURSOR && chatAvailable() && !typing();
	}
}
