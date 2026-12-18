package com.rs.jagex;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Adds the local character roster to the cache's build 727 login form. */
public final class LocalCharacterMenu {
	static final int GROUP = 596;
	private static final int FORM = GROUP << 16 | 4;
	private static final int ROWS = 3;
	private static final int PORTRAIT_LOAD_RETRIES = 250;
	private static final int FIRST_COMPONENT = 87;
	private static final int OPEN_CREATE = -100;
	private static final int BACK = -101;
	private static final int PREVIOUS = -102;
	private static final int NEXT = -103;
	private static final int SELECT = -104;
	private static final int SET_COLOR = -105;
	private static final int[] NAME_FIELD = {38, 39, 42, 43};
	private static Supplier<Map<String, byte[]>> loadCharacters;
	private static Predicate<String> reserveName;
	private static LocalCharacterMenu current;

	private final IComponentDefinitions[] widgets;
	private final IComponentDefinitions[] rowButtons = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions[] rowNames = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions[] portraits = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions previous;
	private final IComponentDefinitions next;
	private final IComponentDefinitions pageNumber;
	private final IComponentDefinitions status;
	private final IComponentDefinitions back;
	private List<Map.Entry<String, byte[]>> characters = List.of();
	private boolean loadFailed;
	private boolean creating;
	private String guestError;
	private int page;
	private int nextComponent = FIRST_COMPONENT;

	// The desktop launcher supplies the save store without a client-to-server build dependency.
	public static void configure(Supplier<Map<String, byte[]>> roster, Predicate<String> reserve) {
		loadCharacters = roster;
		reserveName = reserve;
	}

	static void attach(Interface interfaceGroup) {
		if (loadCharacters != null && interfaceGroup.components.length == FIRST_COMPONENT
				&& interfaceGroup.components[4] != null)
			current = new LocalCharacterMenu(interfaceGroup);
	}

	private LocalCharacterMenu(Interface interfaceGroup) {
		widgets = Arrays.copyOf(interfaceGroup.components, FIRST_COMPONENT + ROWS * 3 + 5);
		interfaceGroup.components = widgets;
		interfaceGroup.iComponentDefinitions = null;
		for (int row = 0; row < ROWS; row++) {
			int y = 48 + row * 53;
			IComponentDefinitions button = widget(ComponentType.FIGURE, 23, y, 219, 48);
			button.filled = true;
			button.color = 0x181512;
			bind(button, SELECT, row);
			highlight(button, 0x3a2e1e);
			rowButtons[row] = button;
			IComponentDefinitions head = widget(ComponentType.MODEL, 24, y + 6, 48, 46);
			// Use the dialogue chat head's camera as the basis for the portrait.
			head.spriteScale = 4800;
			head.spritePitch = 40;
			head.spriteRoll = 166;
			portraits[row] = head;
			rowNames[row] = label("", 83, y, 154, 48, false);
		}
		previous = label("Previous", 23, 205, 67, 24, true);
		pageNumber = label("", 92, 205, 82, 24, true);
		next = label("Next", 175, 205, 67, 24, true);
		status = label("", 23, 54, 219, 50, true);
		back = label("Back", 83, 160, 100, 24, true);
		bind(previous, PREVIOUS);
		bind(next, NEXT);
		bind(back, BACK);
		highlight(previous, 0xffd884);
		highlight(next, 0xffd884);
		highlight(back, 0xffd884);
		refresh();
		update();
	}

	private IComponentDefinitions widget(ComponentType type, int x, int y, int width, int height) {
		IComponentDefinitions widget = new IComponentDefinitions();
		widget.idHash = GROUP << 16 | nextComponent;
		widget.parent = FORM;
		widget.type = type;
		widget.basePositionX = x;
		widget.basePositionY = y;
		widget.baseWidth = width;
		widget.baseHeight = height;
		widgets[nextComponent++] = widget;
		return widget;
	}

	private IComponentDefinitions label(String text, int x, int y, int width, int height, boolean centered) {
		IComponentDefinitions label = widget(ComponentType.TEXT, x, y, width, height);
		label.fontId = widgets[38].fontId;
		label.color = widgets[38].color;
		label.shadow = widgets[38].shadow;
		label.textVerticalAli = 1;
		label.textHorizontalAli = centered ? 1 : 0;
		label.text = text;
		return label;
	}

	private static void bind(IComponentDefinitions widget, Object... action) {
		widget.usesScripts = true;
		widget.anObjectArray1386 = action;
	}

	private static void highlight(IComponentDefinitions widget, int hoverColor) {
		widget.onMouseHoverScript = new Object[]{SET_COLOR, hoverColor};
		widget.onMouseLeaveScript = new Object[]{SET_COLOR, widget.color};
	}

	private void refresh() {
		try {
			characters = new ArrayList<>(loadCharacters.get().entrySet());
			loadFailed = false;
		} catch (Exception error) {
			error.printStackTrace();
			characters = List.of();
			loadFailed = true;
		}
		page = Math.min(page, pageCount() - 1);
	}

	private int pageCount() {
		return Math.max(1, (characters.size() + ROWS - 1) / ROWS);
	}

	private void update() {
		boolean guest = LocalMultiplayerMenu.guestTarget() != null;
		boolean enteringName = creating;
		int height = enteringName ? 194 : Math.max(160, 94 + Math.min(ROWS, characters.size()) * 53);
		if (!enteringName && pageCount() > 1)
			height += 20;
		boolean showGuestError = guest && guestError != null;
		if (showGuestError)
			height += 34;
		widgets[1].baseHeight = height + 22;
		widgets[3].baseHeight = height;
		widgets[4].baseHeight = height;
		widgets[35].text = guest ? "Join " + LocalMultiplayerMenu.guestTarget().getHostString()
				: creating ? "Create character" : "Select character";
		for (int id : NAME_FIELD)
			widgets[id].hidden = !enteringName;
		widgets[44].basePositionY = enteringName ? 103 : height - 38;
		// Guests join with an existing character; new characters are created from the local list.
		widgets[44].hidden = (loadFailed && !enteringName) || guest;
		widgets[44].anObjectArray1386 = new Object[]{enteringName ? LocalLogin.LOGIN_CLICK_SCRIPT : OPEN_CREATE};
		widgets[57].text = widgets[58].text = playLabel(guest, creating);
		back.hidden = !enteringName && !guest;
		back.basePositionY = enteringName ? 160 : height - 38;
		back.text = guest ? "Back to local" : "Back";
		widgets[52].hidden = true;
		for (int row = 0; row < ROWS; row++) {
			int index = page * ROWS + row;
			boolean visible = !enteringName && index < characters.size();
			rowButtons[row].hidden = rowNames[row].hidden = !visible;
			rowButtons[row].color = 0x181512;
			portraits[row].localCharacterHead = null;
			if (visible) {
				Map.Entry<String, byte[]> character = characters.get(index);
				rowNames[row].text = character.getKey().replace('_', ' ');
				portraits[row].localCharacterHead = decodeHead(character.getValue());
				portraits[row].localCharacterHeadRetries = PORTRAIT_LOAD_RETRIES;
				rowNames[row].basePositionX = portraits[row].localCharacterHead == null ? 35 : 79;
			}
			portraits[row].hidden = portraits[row].localCharacterHead == null;
		}
		previous.hidden = enteringName || page == 0;
		next.hidden = enteringName || page + 1 >= pageCount();
		pageNumber.hidden = enteringName || pageCount() == 1;
		pageNumber.text = (page + 1) + " / " + pageCount();
		status.hidden = enteringName || (!characters.isEmpty() && !showGuestError);
		status.text = showGuestError ? guestError
				: loadFailed ? "Could not read local characters." : "No characters yet.";
		status.basePositionY = showGuestError ? height - 80 : 54;
		status.baseHeight = showGuestError ? 40 : 50;
	}

	static boolean handles(int script) {
		return script <= OPEN_CREATE && script >= SET_COLOR;
	}

	static boolean rosterVisible() {
		return isCurrent() && !current.creating && !current.widgets[4].hidden && !current.widgets[5].hidden;
	}

	private static boolean isCurrent() {
		return current != null && Interface.INTERFACES[GROUP] != null
				&& Interface.INTERFACES[GROUP].components == current.widgets;
	}

	static Object[] handle(HookRequest hook) {
		if (!isCurrent() || hook.source == null || hook.source.idHash >>> 16 != GROUP
				|| current.widgets[hook.source.idHash & 0xffff] != hook.source || hook.source.hidden)
			return null;
		int action = (Integer) hook.params[0];
		switch (action) {
			case OPEN_CREATE -> {
				current.creating = true;
				LocalLogin.setUsername("");
				current.widgets[70].text = "";
			}
			case BACK -> {
				LocalMultiplayerMenu.returnToLocal();
				current.guestError = null;
				current.creating = false;
				current.refresh();
			}
			case PREVIOUS -> current.page--;
			case NEXT -> current.page++;
			case SELECT -> {
				int index = current.page * ROWS + (Integer) hook.params[1];
				if (current.creating || index >= current.characters.size())
					return null;
				String name = current.characters.get(index).getKey();
				// A guest's save must reach the host before the game connection signs in with it.
				current.guestError = LocalMultiplayerMenu.openGuestLink(name);
				if (current.guestError != null)
					break;
				LocalLogin.setUsername(name);
				return new Object[]{LocalLogin.LOGIN_CLICK_SCRIPT};
			}
			case SET_COLOR -> {
				hook.source.color = (Integer) hook.params[1];
				IComponentDefinitions.redrawComponent(hook.source);
				return null;
			}
			default -> { return null; }
		}
		current.relayout();
		return null;
	}

	static void showGuestSignIn() {
		if (!isCurrent())
			return;
		current.creating = false;
		current.guestError = null;
		LocalLogin.setUsername("");
		current.widgets[70].text = "";
		current.widgets[5].hidden = false;
		current.refresh();
		current.relayout();
	}

	private void relayout() {
		update();
		Class516.method8867(false);
		IComponentDefinitions.redrawComponent(widgets[5]);
	}

	static String creationError(String name) {
		if (!isCurrent() || !current.creating)
			return null;
		try {
			return reserveName.test(name) ? null : "That username already exists.";
		} catch (IllegalArgumentException invalidName) {
			return "Enter a valid username.";
		} catch (Exception error) {
			error.printStackTrace();
			return "Could not create the character.<br>Check the launcher output.";
		}
	}

	static String playLabel() {
		if (!isCurrent())
			return "Play";
		return playLabel(LocalMultiplayerMenu.guestTarget() != null, current.creating);
	}

	private static String playLabel(boolean guest, boolean creating) {
		return guest ? "Play" : creating ? "Create" : "Create new character";
	}

	private static PlayerModel decodeHead(byte[] data) {
		if (data.length == 0)
			return null;
		ByteBuf buffer = new ByteBuf(data);
		boolean female = buffer.readUnsignedByte() == 1;
		int[] hiddenSlots = LinkedNodeList.EQUIPMENT_DEFAULTS.hidden;
		int[] slots = new int[hiddenSlots.length];
		for (int slot = 0; slot < slots.length; slot++) {
			if (hiddenSlots[slot] == 1)
				continue;
			int highByte = buffer.readUnsignedByte();
			if (highByte != 0) {
				int appearance = highByte << 8 | buffer.readUnsignedByte();
				slots[slot] = appearance >= 16384
						? (appearance - 16384) | 0x40000000
						: (appearance - 256) | Integer.MIN_VALUE;
			}
		}
		int[] colors = new int[10];
		for (int index = 0; index < colors.length; index++) {
			int color = buffer.readUnsignedByte();
			if (color < Class366.SKIN_COLORS[index][0].length)
				colors[index] = color;
		}
		PlayerModel head = new PlayerModel();
		head.method3992(-1, slots, null, colors, female, -1);
		return head;
	}
}
