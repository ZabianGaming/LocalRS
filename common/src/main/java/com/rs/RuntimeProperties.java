package com.rs;

/** Reads launch settings, preferring the LocalRS key over its legacy alias. */
public final class RuntimeProperties {
	private static final String PREFIX = "localrs.";
	private static final String LEGACY_PREFIX = "darkan.";

	private RuntimeProperties() {
	}

	public static String get(String name) {
		String value = System.getProperty(PREFIX + name);
		return value != null ? value : System.getProperty(LEGACY_PREFIX + name);
	}

	public static String get(String name, String defaultValue) {
		String value = get(name);
		return value != null ? value : defaultValue;
	}

	public static boolean getBoolean(String name) {
		return Boolean.parseBoolean(get(name));
	}

	public static int getInteger(String name, int defaultValue) {
		String value = get(name);
		if (value == null)
			return defaultValue;
		try {
			return Integer.decode(value);
		} catch (NumberFormatException ignored) {
			return defaultValue;
		}
	}

	public static void set(String name, String value) {
		System.setProperty(PREFIX + name, value);
	}
}
