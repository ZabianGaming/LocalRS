package com.rs.jagex;

import java.awt.Canvas;

public final class ChatCameraControlsTest {
	private static IComponentDefinitions component(int id) {
		IComponentDefinitions component = new IComponentDefinitions();
		component.idHash = id;
		component.text = "";
		return component;
	}

	private static HookRequest key(IComponentDefinitions input, int code, int character) {
		HookRequest hook = new HookRequest();
		hook.source = input;
		hook.typedKeyCode = code;
		hook.typedKeyChar = character;
		return hook;
	}

	private static void check(boolean condition, String message) {
		if (!condition)
			throw new AssertionError(message);
	}

	public static void main(String[] args) {
		try {
			runChecks();
		} finally {
			client.LOBBY_CONNECTION_CONTEXT.pinger.finishPingRequest();
			client.GAME_CONNECTION_CONTEXT.pinger.finishPingRequest();
		}
	}

	private static void runChecks() {
		client.GAME_STATE = GameState.LOGGED_INGAME;
		client.OPEN_INTERFACES = new IterableNodeMap(8);
		client.OPEN_INTERFACES.put(new SubInterface(137, 0), 752 << 16 | 9);
		Interface.INTERFACES = new Interface[140];
		IComponentDefinitions[] components = new IComponentDefinitions[57];
		components[0] = component(137 << 16);
		IComponentDefinitions input = components[55] = component(137 << 16 | 55);
		IComponentDefinitions cursor = components[56] = component(137 << 16 | 56);
		Interface.INTERFACES[137] = new Interface(false, components);
		Class320.VARC_INT = new int[2000];
		Class462.VARC_STRING = new String[2];
		Class462.VARC_STRING[1] = "";
		IComponentDefinitions fixedCamera = component(548 << 16 | 22);
		IComponentDefinitions resizableCamera = component(746 << 16 | 4);
		CanvasKeyRecorder recorder = new CanvasKeyRecorder(new Canvas());
		int[] arrowKeys = {98, 96, 99, 97};
		int[] wasdKeys = {33, 48, 49, 50};
		for (int i = 0; i < wasdKeys.length; i++) {
			recorder.aBoolArray8048[wasdKeys[i]] = true;
			check(ChatCameraControls.heldForWidget(fixedCamera, arrowKeys[i], recorder), "Fixed-mode camera alias");
			check(ChatCameraControls.heldForWidget(resizableCamera, arrowKeys[i], recorder), "Resizable camera alias");
			recorder.aBoolArray8048[wasdKeys[i]] = false;
		}
		recorder.aBoolArray8048[33] = true;
		HookRequest enter = key(input, 84, 65535);
		HookRequest typedW = key(input, -1, 'w');
		check("Press Enter to chat".equals(ChatCameraControls.displayText(input)), "Initial chat hint");
		check(ChatCameraControls.hideCursor(cursor), "Locked chat cursor");
		check(!ChatCameraControls.allowHook(typedW, 73), "Locked chat ignores typing");

		ChatCameraControls.beginInputFrame();
		ChatCameraControls.recordInitialKey(84);
		check(!ChatCameraControls.allowHook(enter, 73), "First Enter focuses chat without sending");
		check(!ChatCameraControls.allowHook(enter, 73), "Held Enter does not toggle twice");
		check(ChatCameraControls.allowHook(typedW, 73), "Focused chat accepts typing");
		check(!ChatCameraControls.hideCursor(cursor), "Focused chat permits the cursor");
		check(!ChatCameraControls.heldForWidget(resizableCamera, 98, recorder), "WASD stops moving camera while typing");
		recorder.aBoolArray8048[98] = true;
		check(ChatCameraControls.heldForWidget(resizableCamera, 98, recorder), "Original arrow keys remain available");
		recorder.aBoolArray8048[98] = false;

		Class462.VARC_STRING[1] = "wasd";
		ChatCameraControls.beginInputFrame();
		ChatCameraControls.recordInitialKey(84);
		check(ChatCameraControls.allowHook(enter, 73), "Second Enter uses the native send script");
		Class462.VARC_STRING[1] = ""; // The native send script clears a submitted message.
		ChatCameraControls.afterHook(enter, 73);
		check(!ChatCameraControls.allowHook(typedW, 73), "Successful send locks chat again");
		check(ChatCameraControls.heldForWidget(resizableCamera, 98, recorder), "WASD resumes after sending");

		ChatCameraControls.beginInputFrame();
		ChatCameraControls.recordInitialKey(84);
		check(!ChatCameraControls.allowHook(enter, 73), "Reopen empty chat");
		ChatCameraControls.beginInputFrame();
		ChatCameraControls.recordInitialKey(84);
		check(!ChatCameraControls.allowHook(enter, 73), "Empty Enter closes chat without sending");
		check(!ChatCameraControls.allowHook(typedW, 73), "Empty chat is locked again");

		Class320.VARC_INT[1650] = 1;
		check(ChatCameraControls.allowHook(typedW, 73), "Native private message input remains usable");
		check(!ChatCameraControls.heldForWidget(resizableCamera, 98, recorder), "No WASD camera while writing a private message");
		Class320.VARC_INT[1650] = 0;
		client.OPEN_INTERFACES.put(new SubInterface(1188, 0), 752 << 16 | 13);
		check(!ChatCameraControls.heldForWidget(fixedCamera, 98, recorder), "Modal dialog blocks WASD camera");
		check(ChatCameraControls.allowHook(key(component(1188 << 16), -1, 'w'), 123), "Other interface key hooks remain usable");
		client.GAME_STATE = GameState.UNK_5;
		ChatCameraControls.beginInputFrame();
		check(ChatCameraControls.allowHook(typedW, 73), "Gameplay chat filtering does not apply outside gameplay");
		check(!ChatCameraControls.heldForWidget(fixedCamera, 98, recorder), "WASD camera is disabled outside gameplay");
		System.out.println("Chat and WASD camera controls passed");
	}
}
