package com.rs.jagex;

public final class CharacterDeletionTest {
	private static void check(boolean expected, String typed, String character) {
		if (LocalCharacterMenu.confirmsDeletion(typed, character) != expected)
			throw new AssertionError("Typing '" + typed + "' for " + character + " should " + (expected ? "" : "not ") + "confirm");
	}

	public static void main(String[] args) {
		check(true, "zezima", "zezima");
		check(true, "ZeZima", "zezima");
		check(true, " Iron Man ", "iron_man");
		check(true, "iron_man", "iron_man");
		// Names can be created with spaces at either end, which the prompt can't show.
		check(true, "bob", "bob_");
		check(true, "bob ", "bob_");
		check(true, " bob", "_bob");
		check(true, "___", "___");
		check(false, "", "___");
		check(false, "bo b", "bob_");
		check(false, null, "zezima");
		check(false, "", "zezima");
		check(false, "zezim", "zezima");
		check(false, "zezima1", "zezima");
		System.out.println("Character deletion confirmation checks passed");
	}
}
