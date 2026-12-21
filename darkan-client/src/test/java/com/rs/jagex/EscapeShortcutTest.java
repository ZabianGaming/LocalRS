package com.rs.jagex;

import java.util.Arrays;

public final class EscapeShortcutTest {
	private static void check(boolean condition, String description) {
		if (!condition)
			throw new AssertionError(description);
	}

	private static IComponentDefinitions[] interfaceComponents(int id, int size) {
		IComponentDefinitions[] components = new IComponentDefinitions[size];
		for (int i = 0; i < size; i++) {
			components[i] = new IComponentDefinitions();
			components[i].idHash = id << 16 | i;
			components[i].parent = -1;
			components[i].text = "";
			components[i].events = IFEvents.DEFAULT_EVENTS;
		}
		Interface.INTERFACES[id] = new Interface(false, components);
		return components;
	}

	private static KeyRecord escape(int type) {
		Node_Sub52 record = new Node_Sub52();
		record.anInt8172 = 13;
		record.anInt8173 = type;
		return record;
	}

	private static byte[] nextPacket(ClientProt type) {
		TCPPacket packet = (TCPPacket) client.GAME_CONNECTION_CONTEXT.queuedPackets.popHead();
		check(packet != null && packet.packet == type, "Expected " + type);
		return Arrays.copyOf(packet.buffer.buffer, packet.anInt7680);
	}

	private static void resetPackets() {
		client.GAME_CONNECTION_CONTEXT.clearAllQueuedPackets();
		client.GAME_CONNECTION_CONTEXT.outKeys = new ISAACCipher(new int[4]);
	}

	private static void checkExit(int root, int exit) {
		client.BASE_WINDOW_ID = root;
		resetPackets();
		CutsceneAction_Sub10.method14603(1, root << 16 | exit, -1, "");
		byte[] mouse = nextPacket(ClientProt.IF_OP1);
		resetPackets();
		EscapeShortcut.consume(escape(0));
		check(EscapeShortcut.consume(escape(2)), "Escape is consumed only after activating Exit");
		check(Arrays.equals(mouse, nextPacket(ClientProt.IF_OP1)), "Escape uses the same Exit button as the mouse");
		check(EscapeShortcut.consume(escape(2)), "Held Escape repeats are consumed");
		check(client.GAME_CONNECTION_CONTEXT.queuedPackets.size() == 0, "Held Escape cannot toggle repeatedly");
		EscapeShortcut.consume(escape(1));
		check(EscapeShortcut.handlePress(), "A second physical press toggles Exit again");
		nextPacket(ClientProt.IF_OP1);
	}

	public static void main(String[] args) {
		try {
			client.GAME_STATE = GameState.LOGGED_INGAME;
			client.OPEN_INTERFACES = new IterableNodeMap(16);
			client.ICOMPONENT_SETTINGS_SLOTS = new IterableNodeMap(16);
			Interface.INTERFACES = new Interface[800];
			Class320.VARC_INT = new int[2000];
			Class462.VARC_STRING = new String[400];
			IComponentDefinitions[] chatbox = interfaceComponents(752, 14);
			chatbox[3].hidden = chatbox[7].hidden = true;
			IComponentDefinitions[] chat = interfaceComponents(137, 57);
			chat[0].hidden = true;
			client.OPEN_INTERFACES.put(new SubInterface(137, 1), 752 << 16 | 9);
			IComponentDefinitions[] fixed = interfaceComponents(548, 160);
			IComponentDefinitions[] resizable = interfaceComponents(746, 196);
			IComponentDefinitions[] worldMap = interfaceComponents(755, 45);
			fixed[159].events = resizable[195].events = worldMap[44].events = new IFEvents(2, -1);
			checkExit(548, 159);
			checkExit(746, 195);

			resetPackets();
			client.OPEN_INTERFACES.put(new SubInterface(762, 1), 746 << 16 | 44);
			check(EscapeShortcut.handlePress(), "Escape closes a central interface first");
			nextPacket(ClientProt.CLOSE_INTERFACE);
			client.OPEN_INTERFACES.get(746 << 16 | 44).unlink();
			client.OPEN_INTERFACES.put(new SubInterface(1188, 1), 752 << 16 | 13);
			check(EscapeShortcut.handlePress(), "Escape closes an NPC or option dialogue first");
			nextPacket(ClientProt.CLOSE_INTERFACE);
			client.OPEN_INTERFACES.get(752 << 16 | 13).unlink();
			client.OPEN_INTERFACES.put(new SubInterface(763, 1), 746 << 16 | 172);
			check(EscapeShortcut.handlePress(), "Escape closes an inventory overlay first");
			nextPacket(ClientProt.CLOSE_INTERFACE);
			client.OPEN_INTERFACES.get(746 << 16 | 172).unlink();

			HookRequest enter = new HookRequest();
			enter.source = chat[55];
			enter.typedKeyCode = 84;
			ChatCameraControls.beginInputFrame();
			ChatCameraControls.recordInitialKey(84);
			ChatCameraControls.allowHook(enter, 73);
			EscapeShortcut.consume(escape(0));
			check(!EscapeShortcut.consume(escape(2)), "Focused chat retains native Escape events");
			EscapeShortcut.consume(escape(1));
			ChatCameraControls.beginInputFrame();
			ChatCameraControls.recordInitialKey(84);
			ChatCameraControls.allowHook(enter, 73);
			Class320.VARC_INT[1650] = 1;
			check(!EscapeShortcut.handlePress(), "Private message entry blocks logout shortcut");
			Class320.VARC_INT[1650] = 0;
			chatbox[3].hidden = false;
			check(!EscapeShortcut.handlePress(), "Native amount or name prompts retain Escape");
			chatbox[3].hidden = true;
			chatbox[7].hidden = false;
			check(!EscapeShortcut.handlePress(), "Native item search retains Escape");
			chatbox[7].hidden = true;
			chat[0].hidden = false;
			check(!EscapeShortcut.handlePress(), "Quick Chat retains its native keys");
			chat[0].hidden = true;
			check(client.GAME_CONNECTION_CONTEXT.queuedPackets.size() == 0, "Text entry never opens logout options");

			client.BASE_WINDOW_ID = 755;
			Class462.VARC_STRING[31] = "Varrock";
			check(!EscapeShortcut.handlePress(), "World map search retains Escape to clear the search");
			Class462.VARC_STRING[31] = "";
			check(EscapeShortcut.handlePress(), "Escape closes the world map through its X button");
			nextPacket(ClientProt.IF_OP1);
			client.BASE_WINDOW_ID = 548;
			fixed[159].hidden = true;
			check(!EscapeShortcut.handlePress(), "A hidden Exit button cannot be activated");
			client.GAME_STATE = GameState.UNK_5;
			check(!EscapeShortcut.handlePress(), "Escape does not bring up logout on the title screen");
			check(client.GAME_CONNECTION_CONTEXT.queuedPackets.size() == 0, "No unexpected packets");
			System.out.println("Escape logout shortcut passed");
		} finally {
			client.LOBBY_CONNECTION_CONTEXT.pinger.finishPingRequest();
			client.GAME_CONNECTION_CONTEXT.pinger.finishPingRequest();
		}
	}
}
