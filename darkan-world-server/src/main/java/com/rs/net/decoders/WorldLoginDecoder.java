// This program is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program.  If not, see <http://www.gnu.org/licenses/>.
//
//  Copyright (C) 2021 Trenton Kress
//  This file is part of project: Darkan
//
package com.rs.net.decoders;

import com.rs.Settings;
import com.rs.cache.Cache;
import com.rs.db.WorldDB;
import com.rs.db.collection.PlayerManager;
import com.rs.db.local.LocalAccountStore;
import com.rs.game.World;
import com.rs.game.model.entity.player.Player;
import com.rs.lib.Constants;
import com.rs.lib.file.JsonFileManager;
import com.rs.lib.game.Rights;
import com.rs.lib.io.InputStream;
import com.rs.lib.io.IsaacKeyPair;
import com.rs.lib.model.Account;
import com.rs.lib.net.Decoder;
import com.rs.lib.net.Session;
import com.rs.lib.net.decoders.GameDecoder;
import com.rs.lib.net.packets.encoders.WorldLoginDetails;
import com.rs.lib.util.Logger;
import com.rs.lib.util.Utils;
import com.rs.net.LobbyCommunicator;
import com.rs.net.LocalPeerAccess;
import com.rs.net.encoders.WorldEncoder;
import com.rs.net.guest.GuestSaves;
import com.rs.utils.AccountLimiter;
import com.rs.utils.MachineInformation;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutionException;

public final class WorldLoginDecoder extends Decoder {
	private static final Object LOCAL_LOGIN_LOCK = new Object();

	public WorldLoginDecoder(Session session) {
		super(session);
	}

	@Override
	public int decode(InputStream stream) {
		session.setDecoder(null);
		int packetId = stream.readUnsignedByte();
		long update = World.getTicksTillUpdate();
		if (update != -1 && update < 20) {
			session.sendClientPacket(14);
			return -1;
		}
		int packetSize = stream.readUnsignedShort();
		if (packetSize != stream.getRemaining()) {
			session.getChannel().close();
			return -1;
		}
		if (stream.readInt() != Constants.CLIENT_BUILD) {
			session.sendClientPacket(6);
			return -1;
		}
		if (packetId == 16 || packetId == 18) // 16 world login
			return decodeWorldLogin(stream);
		Logger.debug(WorldLoginDecoder.class, "decode", "Unknown connection type: " + packetId + " Remaining: " + stream.getRemaining());
		session.getChannel().close();
		return -1;
	}

	@SuppressWarnings("unused")
	public int decodeWorldLogin(InputStream stream) {
		if (stream.readInt() != Constants.CUSTOM_CLIENT_BUILD) {
			session.sendClientPacket(6);
			return -1;
		}
		boolean gameStateIsUnk10 = stream.readUnsignedByte() == 1;
		int rsaBlockSize = stream.readUnsignedShort();
		if (rsaBlockSize > stream.getRemaining()) {
			session.sendClientPacket(10);
			return -1;
		}
		byte[] data = new byte[rsaBlockSize];
		stream.readBytes(data, 0, rsaBlockSize);
		InputStream rsaStream = new InputStream(Utils.cryptRSA(data, Constants.RSA_PRIVATE_EXPONENT, Constants.RSA_PRIVATE_MODULUS));
		if (rsaStream.readUnsignedByte() != 10) {
			session.sendClientPacket(10);
			return -1;
		}
		int[] isaacKeys = new int[4];
		for (int i = 0; i < isaacKeys.length; i++)
			isaacKeys[i] = rsaStream.readInt();
		if (rsaStream.readLong() != 0L) { // rsa block check, pass part
			session.sendClientPacket(10);
			return -1;
		}
		String password = rsaStream.readString(); //old password
		rsaStream.readLong();
		rsaStream.readLong();
		stream.decodeXTEA(isaacKeys, stream.getOffset(), stream.getLength());
		boolean stringUsername = stream.readUnsignedByte() == 1; // unknown
		String username = Utils.formatPlayerNameForProtocol(stringUsername ? stream.readString() : Utils.longToString(stream.readLong()));
		int displayMode = stream.readUnsignedByte();
		int screenWidth = stream.readUnsignedShort();
		int screenHeight = stream.readUnsignedShort();
		int unknown2 = stream.readUnsignedByte();
		stream.skip(24); // 24bytes directly from a file, no idea whats there
		String settings = stream.readString();
		int affid = stream.readInt();

		int prefSize = stream.readUnsignedByte();
		int[] prefs = new int[prefSize];
		for (int i = 0;i < prefs.length;i++)
			prefs[i] = stream.readUnsignedByte();
		//Logger.debug(i+": " + prefs[i]);

		int success = stream.readUnsignedByte();
		if (success != 6)
			Logger.error(WorldLoginDecoder.class, "decodeWorldLogin", "Failed to parse machine info " + username);
		MachineInformation mInformation = MachineInformation.parse(stream);
		stream.readInt();
		stream.readLong();
		stream.readString();
		if (stream.readUnsignedByte() == 1)
			stream.readString();
		stream.readUnsignedByte();
		stream.readUnsignedByte();
		stream.readUnsignedByte();
		stream.readByte();
		stream.readInt();
		String token = stream.readString();
		if (!token.equals(Constants.WORLD_TOKEN)) {
			session.sendClientPacket(6);
			return -1;
		}
		stream.readUnsignedByte();
		int worldId = stream.readInt();
		for (int index = 0; index < Cache.STORE.getIndices().length; index++) {
			if (index > 35)
				break;
			int crc = Cache.STORE.getIndices()[index] == null ? -1011863738 : Cache.STORE.getIndices()[index].getCRC();
			int receivedCRC = stream.readInt();
			if (crc != receivedCRC && index < 32) {
				Logger.error(WorldLoginDecoder.class, "decodeWorldLogin", "CRC mismatch: " + crc + ", " + receivedCRC + " from " + username);
				session.sendClientPacket(6);
				return -1;
			}
		}

		if (Settings.getConfig().isSinglePlayer()) {
			// The local player loader completes synchronously. Keep the active-name check
			// and registration together so concurrent logins can't open the same save.
			synchronized (LOCAL_LOGIN_LOCK) {
				return login(username, password, displayMode, screenWidth, screenHeight, mInformation, isaacKeys, stream.getOffset());
			}
		}
		return login(username, password, displayMode, screenWidth, screenHeight, mInformation, isaacKeys, stream.getOffset());
	}

	private int login(String username, String password, int displayMode, int screenWidth, int screenHeight,
			MachineInformation mInformation, int[] isaacKeys, int consumedBytes) {
		if (World.getPlayers().size() >= Settings.PLAYERS_LIMIT - 10) {
			session.sendClientPacket(7);
			return -1;
		}

		if (AccountLimiter.getSessionsIP(session.getIP()) >= 3) {
			session.sendClientPacket(9);
			return -1;
		}

		Account a = null;
		String guestSave = null;
		if (Settings.getConfig().isSinglePlayer()) {
			if (!LocalPeerAccess.isLocal(session)) {
				// A joining player plays only the save they uploaded over their guest save link.
				String name = Utils.formatPlayerNameForProtocol(username);
				InetAddress peer = session.getChannel().remoteAddress() instanceof InetSocketAddress address ? address.getAddress() : null;
				guestSave = peer == null ? null : GuestSaves.get().claim(name, peer);
				if (guestSave == null) {
					session.sendClientPacket(3);
					return -1;
				}
				a = new Account(name);
				a.setRights(Rights.PLAYER);
			} else
				a = LocalAccountStore.authenticate(username, password);
		} else try {
			a = LobbyCommunicator.authWorldLogin(username, password);
		} catch (InterruptedException | ExecutionException | IOException e) {
			System.err.println("Error connecting to login server!");
			session.sendClientPacket(23);
			return -1;
		}
		final Account account = a;
		if (account == null || account.getUsername() == null || account.getUsername().isEmpty()) {
			session.sendClientPacket(3);
			return -1;
		}

		if (World.containsPlayer(account.getUsername())) {
			rejectLogin(account, guestSave != null, 5);
			return -1;
		}

		if (guestSave != null) {
			PlayerManager.PlayerResult guestResult;
			try {
				guestResult = PlayerManager.PlayerResult.of(guestSave.isEmpty() ? null : JsonFileManager.fromJSONString(guestSave, Player.class));
			} catch (Throwable e) {
				Logger.handle(WorldLoginDecoder.class, "login", "Could not decode guest save for " + account.getUsername(), e);
				guestResult = PlayerManager.PlayerResult.error();
			}
			PlayerManager.PlayerResult linkedGuest = guestResult;
			WorldDB.getGE().withMarketLock(() -> completeLogin(account, true, linkedGuest, displayMode, screenWidth, screenHeight, mInformation, isaacKeys));
			return consumedBytes;
		}

		WorldDB.getPlayers().getByUsernameForLogin(account.getUsername(), pRes ->
				completeLogin(account, false, pRes, displayMode, screenWidth, screenHeight, mInformation, isaacKeys));
		return consumedBytes;
	}

	private void completeLogin(Account account, boolean guest, PlayerManager.PlayerResult pRes, int displayMode,
			int screenWidth, int screenHeight, MachineInformation mInformation, int[] isaacKeys) {
		try {
			if (pRes.loadError()) {
				// Existing player save could not be read/decoded from Mongo; do NOT create a
				// fresh player over the top of it - report an error and let them retry.
				rejectLogin(account, guest, 13); // COULD_NOT_COMPLETE_LOGIN
				return;
			}
			final Player player = pRes.player() == null ? new Player(account) : pRes.player();
			if (guest) {
				// The uploaded save's own name is not trusted; the guest plays under the linked name.
				player.setUsername(account.getUsername());
				player.setGuestSave(true);
			}

			if (account.isBanned()) {
				rejectLogin(account, guest, 4);
				return;
			}
			player.init(session, account, displayMode, screenWidth, screenHeight, mInformation);
			session.write(new WorldLoginDetails(Settings.getConfig().isDebug() ? 2 : player.getRights().getCrown(), player.getIndex(), player.getDisplayName(), 0, false, Settings.getConfig().getWorldInfo().members()));
			session.setIsaac(new IsaacKeyPair(isaacKeys));
			session.setDecoder(new GameDecoder(session));
			session.setEncoder(new WorldEncoder(player, session));
			player.start();
		} catch (Throwable e) {
			Logger.handle(WorldLoginDecoder.class, "decodeWorldLogin", "Error completing login for " + account.getUsername(), e);
			e.printStackTrace();
			rejectLogin(account, guest, 13); // COULD_NOT_COMPLETE_LOGIN
		}
	}

	/** A guest whose login fails gives its name back so it can rejoin. */
	private void rejectLogin(Account account, boolean guest, int clientPacket) {
		if (guest)
			GuestSaves.get().finish(account.getUsername());
		session.sendClientPacket(clientPacket);
	}

}
