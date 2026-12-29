package com.rs.jagex;

public class Game {

	public static Game LOCAL_RS = new Game("localrs", "Single RS 2012", 0);
	public static Game stellarDawn = new Game("stellardawn", "Stellar Dawn", 1);
	static Game aClass486_5745 = new Game("game3", "Game 3", 2);
	static Game aClass486_5743 = new Game("game4", "Game 4", 3);
	static Game aClass486_5747 = new Game("game5", "Game 5", 4);

	static String legacyStorageName(String gameName) {
		return LOCAL_RS.name.equals(gameName) ? "darkan" : gameName;
	}

	public static void method8204(int i_0) {
		HintTrail.anInt3376 = i_0;
	}
	public String name;
	public String formattedName;

	public int id;

	Game(String string_1, String string_2, int i_3) {
		name = string_1;
		formattedName = string_2;
		id = i_3;
	}
}
