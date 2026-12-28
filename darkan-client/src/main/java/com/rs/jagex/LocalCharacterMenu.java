package com.rs.jagex;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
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
	// Codes -106 to -113 belong to the multiplayer and update menus and the camera zoom slider.
	private static final int OPEN_DELETE = -120;
	private static final int CONTINUE_DELETE = -121;
	private static final int CONFIRM_DELETE = -122;
	private static final int ROW_WIDTH = 219;
	private static final int DELETE_WIDTH = 52;
	private static final int ROW_GAP = 4;
	private static final int[] NAME_FIELD = {38, 39, 42, 43};
	private static Supplier<Map<String, byte[]>> loadCharacters;
	private static Function<String, String> reserveName;
	private static Function<String, String> archiveCharacter;
	private static LocalCharacterMenu current;

	private enum View { ROSTER, CREATE, DELETE_WARNING, DELETE_CONFIRM }

	private final IComponentDefinitions[] widgets;
	private final IComponentDefinitions[] rowButtons = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions[] rowNames = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions[] portraits = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions[] deleteButtons = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions[] deleteLabels = new IComponentDefinitions[ROWS];
	private final IComponentDefinitions previous;
	private final IComponentDefinitions next;
	private final IComponentDefinitions pageNumber;
	private final IComponentDefinitions status;
	private final IComponentDefinitions back;
	private List<Map.Entry<String, byte[]>> characters = List.of();
	private boolean loadFailed;
	private View view = View.ROSTER;
	private String deleting;
	private String guestError;
	private int page;
	private int nextComponent = FIRST_COMPONENT;

	/**
	 * The desktop launcher supplies the save store without a client-to-server build dependency.
	 * Reserving and archiving return null on success, otherwise a message for the player.
	 */
	public static void configure(Supplier<Map<String, byte[]>> roster, Function<String, String> reserve,
			Function<String, String> archive) {
		loadCharacters = roster;
		reserveName = reserve;
		archiveCharacter = archive;
	}

	static void attach(Interface interfaceGroup) {
		if (loadCharacters != null && interfaceGroup.components.length == FIRST_COMPONENT
				&& interfaceGroup.components[4] != null)
			current = new LocalCharacterMenu(interfaceGroup);
	}

	private LocalCharacterMenu(Interface interfaceGroup) {
		widgets = Arrays.copyOf(interfaceGroup.components, FIRST_COMPONENT + ROWS * 5 + 5);
		interfaceGroup.components = widgets;
		interfaceGroup.iComponentDefinitions = null;
		for (int row = 0; row < ROWS; row++) {
			int y = 48 + row * 53;
			IComponentDefinitions button = rowPanel(23, y, ROW_WIDTH);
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
			// Clicks reach every widget under the pointer, so this sits beside the row's button, not over it.
			int deleteX = 23 + ROW_WIDTH - DELETE_WIDTH;
			deleteButtons[row] = rowPanel(deleteX, y, DELETE_WIDTH);
			bind(deleteButtons[row], OPEN_DELETE, row);
			highlight(deleteButtons[row], 0x5a1e1e);
			deleteLabels[row] = label("Delete", deleteX, y, DELETE_WIDTH, 48, true);
		}
		previous = label("Previous", 23, 205, 67, 24, true);
		pageNumber = label("", 92, 205, 82, 24, true);
		next = label("Next", 175, 205, 67, 24, true);
		status = label("", 23, 54, 219, 50, true);
		status.anInt1358 = 17; // Line spacing. The default leaves a blank line between wrapped lines.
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

	private IComponentDefinitions rowPanel(int x, int y, int width) {
		IComponentDefinitions panel = widget(ComponentType.FIGURE, x, y, width, 48);
		panel.filled = true;
		panel.color = 0x181512;
		return panel;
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
		boolean roster = view == View.ROSTER;
		boolean enteringName = view == View.CREATE || view == View.DELETE_CONFIRM;
		int height = !roster ? 194 : Math.max(160, 94 + Math.min(ROWS, characters.size()) * 53);
		if (roster && pageCount() > 1)
			height += 20;
		boolean showGuestError = guest && guestError != null;
		if (showGuestError)
			height += 34;
		widgets[1].baseHeight = height + 22;
		widgets[3].baseHeight = height;
		widgets[4].baseHeight = height;
		widgets[35].text = guest ? "Join " + LocalMultiplayerMenu.guestTarget().getHostString()
				: switch (view) {
					case ROSTER -> "Select character";
					case CREATE -> "Create character";
					case DELETE_WARNING, DELETE_CONFIRM -> "Delete character";
				};
		widgets[38].text = nameLabel();
		for (int id : NAME_FIELD)
			widgets[id].hidden = !enteringName;
		widgets[44].basePositionY = enteringName ? 103 : roster ? height - 38 : 122;
		// Guests join with an existing character; new characters are created from the local list.
		widgets[44].hidden = (loadFailed && roster) || guest;
		widgets[44].anObjectArray1386 = new Object[]{switch (view) {
			case ROSTER -> OPEN_CREATE;
			case CREATE -> LocalLogin.LOGIN_CLICK_SCRIPT;
			case DELETE_WARNING -> CONTINUE_DELETE;
			case DELETE_CONFIRM -> CONFIRM_DELETE;
		}};
		widgets[57].text = widgets[58].text = playLabel(guest, view);
		back.hidden = roster && !guest;
		back.basePositionY = roster ? height - 38 : 160;
		back.text = guest ? "Back to local" : deleting != null ? "Cancel" : "Back";
		widgets[52].hidden = true;
		for (int row = 0; row < ROWS; row++) {
			int index = page * ROWS + row;
			boolean visible = roster && index < characters.size();
			rowButtons[row].hidden = rowNames[row].hidden = !visible;
			rowButtons[row].color = deleteButtons[row].color = 0x181512;
			deleteButtons[row].hidden = deleteLabels[row].hidden = !visible || guest;
			rowButtons[row].baseWidth = guest ? ROW_WIDTH : ROW_WIDTH - DELETE_WIDTH - ROW_GAP;
			portraits[row].localCharacterHead = null;
			if (visible) {
				Map.Entry<String, byte[]> character = characters.get(index);
				rowNames[row].text = displayName(character.getKey());
				portraits[row].localCharacterHead = decodeHead(character.getValue());
				portraits[row].localCharacterHeadRetries = PORTRAIT_LOAD_RETRIES;
				rowNames[row].basePositionX = portraits[row].localCharacterHead == null ? 35 : 79;
			}
			portraits[row].hidden = portraits[row].localCharacterHead == null;
		}
		previous.hidden = !roster || page == 0;
		next.hidden = !roster || page + 1 >= pageCount();
		pageNumber.hidden = !roster || pageCount() == 1;
		pageNumber.text = (page + 1) + " / " + pageCount();
		boolean warning = view == View.DELETE_WARNING;
		status.hidden = enteringName || (roster && !characters.isEmpty() && !showGuestError);
		status.text = warning ? "Delete " + displayName(deleting) + "? This character will be removed from your list, and the name can't be used again."
				: showGuestError ? guestError
				: loadFailed ? "Could not read local characters." : "No characters yet.";
		status.basePositionY = warning ? 42 : showGuestError ? height - 80 : 54;
		status.baseHeight = warning ? 74 : showGuestError ? 40 : 50;
	}

	static boolean handles(int script) {
		return script <= OPEN_CREATE && script >= SET_COLOR || script <= OPEN_DELETE && script >= CONFIRM_DELETE;
	}

	/** Whether the form is open without a name field, so typing has nowhere to go. */
	static boolean ignoresTyping() {
		return isCurrent() && (current.view == View.ROSTER || current.view == View.DELETE_WARNING)
				&& !current.widgets[4].hidden && !current.widgets[5].hidden;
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
				current.view = View.CREATE;
				current.clearName();
			}
			case BACK -> {
				LocalMultiplayerMenu.returnToLocal();
				current.showRoster();
			}
			case OPEN_DELETE -> {
				int index = current.page * ROWS + (Integer) hook.params[1];
				if (current.view != View.ROSTER || LocalMultiplayerMenu.guestTarget() != null
						|| index >= current.characters.size())
					return null;
				current.deleting = current.characters.get(index).getKey();
				current.view = View.DELETE_WARNING;
			}
			case CONTINUE_DELETE -> {
				current.view = View.DELETE_CONFIRM;
				current.clearName();
			}
			case CONFIRM_DELETE -> {
				confirmDelete();
				return null;
			}
			case PREVIOUS -> current.page--;
			case NEXT -> current.page++;
			case SELECT -> {
				int index = current.page * ROWS + (Integer) hook.params[1];
				if (current.view != View.ROSTER || index >= current.characters.size())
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
		current.clearName();
		current.widgets[5].hidden = false;
		current.showRoster();
		current.relayout();
	}

	private void showRoster() {
		view = View.ROSTER;
		deleting = null;
		guestError = null;
		refresh();
	}

	private void clearName() {
		LocalLogin.setUsername("");
		widgets[70].text = "";
	}

	static boolean confirmingDelete() {
		return isCurrent() && current.view == View.DELETE_CONFIRM;
	}

	/** Archives the chosen character if its name was typed, otherwise shows why it was kept. */
	static void confirmDelete() {
		if (!confirmingDelete())
			return;
		String error;
		if (!confirmsDeletion(LocalLogin.username(), current.deleting))
			error = "That name doesn't match.";
		else try {
			error = archiveCharacter.apply(current.deleting);
		} catch (RuntimeException failure) {
			failure.printStackTrace();
			error = "Could not delete the character. Check the launcher output.";
		}
		if (error == null) {
			current.clearName();
			current.showRoster();
			current.relayout();
		} else
			LocalLogin.showError(error);
	}

	static boolean confirmsDeletion(String typed, String character) {
		if (typed == null)
			return false;
		String name = typed.replace(' ', '_').toLowerCase(Locale.ROOT);
		// A space at either end of a saved name is invisible in the prompt, so it doesn't have to be typed.
		String visible = trimEdges(name);
		return name.equals(character) || !visible.isEmpty() && visible.equals(trimEdges(character));
	}

	private static String trimEdges(String name) {
		return name.replaceAll("^_+|_+$", "");
	}

	private static String displayName(String name) {
		return name.replace('_', ' ');
	}

	static String nameLabel() {
		return confirmingDelete() ? "Type " + displayName(current.deleting) + " to confirm." : "Username:";
	}

	private void relayout() {
		update();
		Class516.method8867(false);
		IComponentDefinitions.redrawComponent(widgets[5]);
	}

	static String creationError(String name) {
		if (!isCurrent() || current.view != View.CREATE)
			return null;
		try {
			return reserveName.apply(name);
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
		return playLabel(LocalMultiplayerMenu.guestTarget() != null, current.view);
	}

	private static String playLabel(boolean guest, View view) {
		if (guest)
			return "Play";
		return switch (view) {
			case ROSTER -> "Create new character";
			case CREATE -> "Create";
			case DELETE_WARNING -> "Continue";
			case DELETE_CONFIRM -> "Delete";
		};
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
