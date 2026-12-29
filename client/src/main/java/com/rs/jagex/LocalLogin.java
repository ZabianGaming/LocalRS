package com.rs.jagex;

import com.rs.RuntimeProperties;
import java.util.regex.Pattern;

/** Adapts the build 727 cache login interface for the username-based local world. */
final class LocalLogin {
	private static final int LOGIN_FORM = 596;
	private static final int USERNAME_LABEL = LOGIN_FORM << 16 | 38;
	private static final int USERNAME_ERROR = LOGIN_FORM << 16 | 52;
	private static final int PLAY_LABEL_SHADOW = LOGIN_FORM << 16 | 57;
	private static final int PLAY_LABEL = LOGIN_FORM << 16 | 58;
	private static final int LOGIN_KEY_SCRIPT = 1221;
	static final int LOGIN_CLICK_SCRIPT = 2944;
	private static final int SUBMIT_SCRIPT = 2945;
	private static final int LOGIN_RESPONSE_SCRIPT = 2946;
	private static final int LOGIN_FOCUS_VARC = 174;
	private static final int USERNAME_FOCUS = 3;
	private static final int PASSWORD_FOCUS = 4;
	private static final int USERNAME_VARC = 32;
	private static final int USERNAME_CURSOR_VARC = 1099;
	private static final int PASSWORD_VARC = 33;
	private static final int ANIMATED_BACKGROUND_VARC = 986;
	private static final int INIT_BACKGROUND_SCRIPT = 2710;
	private static final int TOGGLE_BACKGROUND_SCRIPT = 2713;
	private static final int TAB_KEY = 80;
	private static final int ENTER_KEY = 84;
	private static final Pattern VALID_USERNAME = Pattern.compile("[a-zA-Z0-9_ ]{1,12}");

	private LocalLogin() {
	}

	private static boolean enabled() {
		return RuntimeProperties.getBoolean("singlePlayer");
	}

	static void customizeComponent(IComponentDefinitions component) {
		if ((component.idHash >>> 16) != LOGIN_FORM || !enabled())
			return;
		switch (component.idHash & 0xffff) {
			case 1 -> component.baseHeight = 190; // Shadow follows the compact panel.
			case 3, 4 -> component.baseHeight = 168;
			// Social popup, password row, and the online account actions and dividers.
			case 8, 40, 41, 45, 46, 47, 48, 49, 50, 51, 59 -> component.hidden = true;
			case 35 -> component.text = "Local character";
			case 38 -> component.text = "Username:";
			case 42, 43 -> component.basePositionY -= 49;
			case 44 -> component.basePositionY = 103;
			case 52 -> {
				component.basePositionY = 132;
				component.hidden = true;
				component.text = "";
			}
			case 57, 58 -> component.text = "Play";
		}
	}

	static String componentText(IComponentDefinitions component, String text) {
		if (component.idHash == USERNAME_LABEL && enabled())
			return LocalCharacterMenu.nameLabel();
		if ((component.idHash == PLAY_LABEL || component.idHash == PLAY_LABEL_SHADOW) && "Log In".equals(text) && enabled())
			return LocalCharacterMenu.playLabel();
		return text;
	}

	static void customizeResponseScript(CS2Script script) {
		if (script.id != LOGIN_RESPONSE_SCRIPT || !enabled())
			return;
		for (int instruction = 2; instruction < script.operations.length; instruction++) {
			if (script.operations[instruction] != CS2Instruction.PUSH_STRING)
				continue;
			String text = (String) script.stringOpValues[instruction];
			switch (text) {
				case "Invalid username or password.", "Invalid email or password.", "Invalid login or password." ->
						script.stringOpValues[instruction] = "That username could not be used.";
				case "For accounts created after the 24th of November 2010, please use your email address to login. Otherwise please login with your username." ->
						script.stringOpValues[instruction] = "Use up to 12 letters, numbers, spaces or underscores.";
				case "Forgotten your password?" -> {
					// The preceding push/store pair enables the recovery action.
					if (script.operations[instruction - 2] == CS2Instruction.PUSH_INT
							&& script.intOpValues[instruction - 2] == 1
							&& script.operations[instruction - 1] == CS2Instruction.STORE_INT
							&& script.intOpValues[instruction - 1] == 11) {
						script.intOpValues[instruction - 2] = 0;
						script.stringOpValues[instruction] = "";
					}
				}
			}
		}
	}

	static Object[] loginHookParams(HookRequest hook) {
		int script = (Integer) hook.params[0];
		if (LocalUpdateMenu.handles(script) && enabled()) {
			LocalUpdateMenu.handle(hook, script);
			return null;
		}
		if (LocalUpdateMenu.open() && enabled()) {
			if (script == LOGIN_KEY_SCRIPT) {
				LocalUpdateMenu.key(hook.typedKeyCode);
				return null;
			}
			if (script == LOGIN_CLICK_SCRIPT || LocalCharacterMenu.handles(script)
					|| LocalMultiplayerMenu.handles(script))
				return null;
		}
		if (LocalMultiplayerMenu.handles(script) && enabled()) {
			LocalMultiplayerMenu.handle(hook, script);
			return null;
		}
		if (LocalCharacterMenu.handles(script) && enabled())
			return LocalCharacterMenu.handle(hook);
		if ((script != LOGIN_CLICK_SCRIPT && script != LOGIN_KEY_SCRIPT) || !enabled())
			return hook.params;
		if (script == LOGIN_KEY_SCRIPT) {
			if (Class320.VARC_INT[LOGIN_FOCUS_VARC] != USERNAME_FOCUS)
				return hook.params;
			if (LocalCharacterMenu.ignoresTyping())
				return null;
			if (hook.typedKeyCode == TAB_KEY)
				return null;
			if (hook.typedKeyCode != ENTER_KEY)
				return hook.params;
		}
		if (LocalCharacterMenu.confirmingDelete()) {
			LocalCharacterMenu.confirmDelete();
			return null;
		}

		String name = username();
		String error = null;
		if (name == null || name.isBlank())
			error = "Enter a username.";
		else if (!VALID_USERNAME.matcher(name).matches())
			error = "Use up to 12 letters or numbers.<br>Spaces and underscores are allowed.";
		else
			error = LocalCharacterMenu.creationError(name);

		showError(error);
		return error == null ? new Object[]{LOGIN_CLICK_SCRIPT} : null;
	}

	/** Shows a message under the name field, or clears it when there is none. */
	static void showError(String error) {
		IComponentDefinitions message = IComponentDefinitions.getDefs(USERNAME_ERROR);
		if (message == null)
			return;
		message.hidden = error == null;
		message.text = error == null ? "" : error;
		IComponentDefinitions.redrawComponent(message);
	}

	static String username() {
		return Class462.VARC_STRING[USERNAME_VARC];
	}

	static void setUsername(String name) {
		Class462.VARC_STRING[USERNAME_VARC] = name;
		Class320.VARC_INT[LOGIN_FOCUS_VARC] = USERNAME_FOCUS;
		Class320.VARC_INT[USERNAME_CURSOR_VARC] = name.length();
	}

	static String stringVarc(int script, int varc) {
		// The old submit script tests for a nonempty password and sends it over
		// the retained world protocol. The local account store uses the username.
		if (script == SUBMIT_SCRIPT && varc == PASSWORD_VARC && enabled())
			return "local";
		return Class462.VARC_STRING[varc];
	}

	static int intVarcWrite(int script, int varc, int value) {
		if (varc == LOGIN_FOCUS_VARC && value == PASSWORD_FOCUS && enabled())
			return USERNAME_FOCUS;
		if (varc != ANIMATED_BACKGROUND_VARC || !enabled())
			return value;

		GamePreferences preferences = Class393.preferences;
		if (script == INIT_BACKGROUND_SCRIPT && preferences.loginBackground != -1)
			return preferences.loginBackground;
		if (script == TOGGLE_BACKGROUND_SCRIPT && preferences.loginBackground != value) {
			preferences.loginBackground = value;
			Class190.savePreferences();
		}
		return value;
	}
}
