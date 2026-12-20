package com.rs.jagex;

import com.rs.jagex.clans.ClanChannel;

public abstract class ClanSetting extends Node {

	public static void saveVarcsToFile() {
		try {
			ByteBuf rsbytebuffer_2 = new ByteBuf(client.anInt7399 * 6 + 3);
			rsbytebuffer_2.writeByte(1);
			rsbytebuffer_2.writeShort(client.anInt7399);
			for (int varcId = 0; varcId < Class320.VARC_INT.length; varcId++)
				if (Node_Sub17_Sub2.IS_VARC_SAVE_TO_FILE[varcId]) {
					rsbytebuffer_2.writeShort(varcId);
					rsbytebuffer_2.writeInt(Class320.VARC_INT[varcId]);
				}
			ClientPreferenceFiles.write("2", rsbytebuffer_2);
			client.NEEDS_VARC_SAVE = false;
		} catch (Exception error) {
			System.err.println("Could not save client interface preferences: " + error);
		}
		client.aLong7401 = Utils.time();
	}

	public abstract void apply(ClanChannel channel);

	public abstract void readSettings(ByteBuf buffer);

}
