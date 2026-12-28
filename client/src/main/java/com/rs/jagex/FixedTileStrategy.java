package com.rs.jagex;

import java.io.IOException;

public class FixedTileStrategy extends RouteStrategy {

	static CS2Script getScript(ClientTriggerType event, int scriptId, int i_2) {
		int i_4 = event.id | scriptId << 10;
		CS2Script cs2script_5 = (CS2Script) Class506.CS2_CACHE.get((long) i_4 << 16);
		if (cs2script_5 != null)
			return cs2script_5;
		byte[] bytes_6 = IndexLoaders.CS2_SCRIPTS_INDEX.getFile(IndexLoaders.CS2_SCRIPTS_INDEX.method5623(i_4));
		if (bytes_6 != null) {
			if (bytes_6.length <= 1)
				return null;
			else {
				try {
					cs2script_5 = AbstractRenderer.method8699(i_4, bytes_6);
				} catch (Exception exception_8) {
					throw new RuntimeException(exception_8.getMessage() + " " + i_4);
				}

				cs2script_5.aClass397_9527 = event;
				Class506.CS2_CACHE.put(cs2script_5, (long) i_4 << 16);
				return cs2script_5;
			}
		} else {
			i_4 = event.id | i_2 + 65536 << 10;
			cs2script_5 = (CS2Script) Class506.CS2_CACHE.get((long) i_4 << 16);
			if (cs2script_5 != null)
				return cs2script_5;
			else {
				bytes_6 = IndexLoaders.CS2_SCRIPTS_INDEX.getFile(IndexLoaders.CS2_SCRIPTS_INDEX.method5623(i_4));
				if (bytes_6 != null) {
					if (bytes_6.length <= 1)
						return null;
					else {
						try {
							cs2script_5 = AbstractRenderer.method8699(i_4, bytes_6);
						} catch (Exception exception_9) {
							throw new RuntimeException(exception_9.getMessage() + " " + i_4);
						}

						cs2script_5.aClass397_9527 = event;
						Class506.CS2_CACHE.put(cs2script_5, (long) i_4 << 16);
						return cs2script_5;
					}
				} else {
					i_4 = event.id | 0x3fffc00;
					cs2script_5 = (CS2Script) Class506.CS2_CACHE.get((long) i_4 << 16);
					if (cs2script_5 != null)
						return cs2script_5;
					else {
						bytes_6 = IndexLoaders.CS2_SCRIPTS_INDEX.getFile(IndexLoaders.CS2_SCRIPTS_INDEX.method5623(i_4));
						if ((bytes_6 == null) || (bytes_6.length <= 1))
							return null;
						else {
							try {
								cs2script_5 = AbstractRenderer.method8699(i_4, bytes_6);
							} catch (Exception exception_10) {
								throw new RuntimeException(exception_10.getMessage() + " " + i_4);
							}

							cs2script_5.aClass397_9527 = event;
							Class506.CS2_CACHE.put(cs2script_5, (long) i_4 << 16);
							return cs2script_5;
						}
					}
				}
			}
		}
	}

	static GamePreferences method12791() {
		try {
			byte[] bytes = ClientPreferenceFiles.read("");
			if (bytes != null)
				return new GamePreferences(new ByteBuf(bytes), client.CURRENT_GAME);
		} catch (IOException | RuntimeException error) {
			System.err.println("Could not load client graphics preferences: " + error);
		}
		return new GamePreferences(client.CURRENT_GAME);
	}

	@Override
	public boolean canExit(int i_1, int i_2, int i_3, ClipFlagMap clipmap_4) {
		return i_2 == approxDestinationX && i_3 == approxDestinationY;
	}

}
