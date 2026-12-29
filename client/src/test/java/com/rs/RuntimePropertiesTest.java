package com.rs;

public final class RuntimePropertiesTest {
	public static void main(String[] args) {
		System.setProperty("darkan.save.path", "old saves");
		System.setProperty("darkan.singlePlayer", "true");
		System.setProperty("darkan.world.port", "0xAA4B");
		check("old saves".equals(RuntimeProperties.get("save.path")), "Legacy string");
		check(RuntimeProperties.getBoolean("singlePlayer"), "Legacy boolean");
		check(RuntimeProperties.getInteger("world.port", -1) == 43595, "Legacy integer");

		System.setProperty("localrs.save.path", "new saves");
		System.setProperty("localrs.singlePlayer", "false");
		System.setProperty("localrs.world.port", "invalid");
		check("new saves".equals(RuntimeProperties.get("save.path")), "Canonical string");
		check(!RuntimeProperties.getBoolean("singlePlayer"), "Canonical false overrides legacy true");
		check(RuntimeProperties.getInteger("world.port", 1234) == 1234, "Invalid canonical integer uses the default");

		RuntimeProperties.set("world.port", "43596");
		check("43596".equals(System.getProperty("localrs.world.port")), "Writes use the canonical key");
		check(RuntimeProperties.getInteger("world.port", -1) == 43596, "Canonical integer");
		check("default".equals(RuntimeProperties.get("unset", "default")), "Absent string uses the default");
		System.out.println("LocalRS launch property precedence and legacy aliases passed");
	}

	private static void check(boolean condition, String message) {
		if (!condition)
			throw new AssertionError(message);
	}
}
