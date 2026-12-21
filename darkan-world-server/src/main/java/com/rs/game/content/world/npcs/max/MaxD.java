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
package com.rs.game.content.world.npcs.max;

import com.rs.engine.dialogue.Conversation;
import com.rs.engine.dialogue.Dialogue;
import com.rs.engine.dialogue.HeadE;
import com.rs.game.World;
import com.rs.game.model.entity.player.Inventory;
import com.rs.game.model.entity.player.Player;
import com.rs.game.model.entity.player.Skills;
import com.rs.lib.util.Utils;

public class MaxD extends Conversation {
	static final int CAPE = 20767, HOOD = 20768;
	static final int CAPE_PRICE = 99_000 * Skills.SKILL_NAME.length;

	public MaxD(Player player, Max max) {
		super(player);
		
		if (max.hasWalkSteps()) {
			addNPC(max, HeadE.CHEERFUL, "Can't stop right now! Catch me up at my next stop?");
			player.getTempAttribs().setB("talkedMaxWalking", true);
			create();
			return;
		}
		if (player.getTempAttribs().getB("talkedMaxWalking")) {
			addNPC(max, HeadE.CHEERFUL, "Sorry about that. XP waste if I stopped back there, eh?");
			player.getTempAttribs().removeB("talkedMaxWalking");
		}
		addNPC(max, HeadE.CHEERFUL, "How can I help you?");
		addOptions("startOps", "What would you like to say?", ops -> {
			ops.add("Who are you?", new Dialogue()
					.addPlayer(HeadE.CONFUSED, "Who are you?")
					.addNPC(max, HeadE.CHEERFUL_EXPOSITION, "Oh, sorry - I'm Max. Some say I'm a bit obsessed with skilling.")
					.addPlayer(HeadE.CHEERFUL, "And I'm " + player.getDisplayName() + ", nice to meet you.")
					.addNPC(max, HeadE.CONFUSED, "Indeed, so can I help you with anything?")
					.addGotoStage("startOps", this));
			ops.add("Nice cape you have there...", new Dialogue().addPlayer(HeadE.AMAZED_MILD, "Nice cape you have there...")
					.addNext(capeOffer(player, max)));
			ops.add("Nothing, thanks.", new Dialogue()
					.addPlayer(HeadE.CHEERFUL, "Nothing, thanks.")
					.addNPC(max, HeadE.CHEERFUL, "Farewell, and good luck with your skills."));
		});
	}

	static void openTrade(Player player, Max max) {
		player.startConversation(capeOffer(player, max));
	}

	private static Dialogue capeOffer(Player player, Max max) {
		Dialogue dialogue = new Dialogue().addNPC(max, HeadE.CHEERFUL_EXPOSITION,
				"My cape is a symbol that I've trained all my skills to level 99.");
		if (!player.getSkills().isMaxed(false, false)) {
			dialogue.addNPC(max, HeadE.CHEERFUL,
					"You'll need level 99 in every skill before I can sell you a Max cape. Good luck with your training!");
			return dialogue;
		}
		dialogue.addNPC(max, HeadE.AMAZED_MILD,
				"You've maxed all your skills! I'll sell you the cape and hood for " + Utils.formatNumber(CAPE_PRICE) + " coins - 99,000 for each skill.")
				.addOptions(ops -> {
					ops.add("I'll take them!", () -> purchaseCape(player, max));
					ops.add("No, thanks.", new Dialogue().addPlayer(HeadE.CALM_TALK, "No, thanks."));
				});
		return dialogue;
	}

	static boolean purchaseCape(Player player, Max max) {
		// Recheck real XP levels at the payment step as well as when opening the offer.
		if (!player.getSkills().isMaxed(false, false)) {
			player.npcDialogue(max, HeadE.SHAKING_HEAD, "You need level 99 in every skill to buy the Max cape.");
			return false;
		}
		Inventory inventory = player.getInventory();
		if (inventory.getFreeSlots() < 2) {
			player.npcDialogue(max, HeadE.SHAKING_HEAD, "You need two free inventory spaces for the cape and hood.");
			return false;
		}
		if (!inventory.hasCoins(CAPE_PRICE)) {
			player.npcDialogue(max, HeadE.SHAKING_HEAD, "You don't have enough money for that!");
			return false;
		}
		if (!player.getControllerManager().canAddInventoryItem(CAPE, 1)
				|| !player.getControllerManager().canAddInventoryItem(HOOD, 1)) {
			player.npcDialogue(max, HeadE.SHAKING_HEAD, "I can't give you the cape here.");
			return false;
		}
		long coinsBefore = inventory.getCoins();
		inventory.removeCoins(CAPE_PRICE);
		if (coinsBefore - inventory.getCoins() != CAPE_PRICE) {
			player.npcDialogue(max, HeadE.SHAKING_HEAD, "I couldn't take the payment.");
			return false;
		}
		boolean capeAdded = inventory.addItem(CAPE, 1);
		if (!capeAdded || !inventory.addItem(HOOD, 1)) {
			if (capeAdded)
				inventory.deleteItem(CAPE, 1);
			inventory.addCoins(CAPE_PRICE);
			player.npcDialogue(max, HeadE.SHAKING_HEAD, "I couldn't give you the cape and hood. Your coins have been returned.");
			return false;
		}
		player.npcDialogue(max, HeadE.CHEERFUL, "Thanks. Enjoy!");
		if (!player.isMaxed) {
			player.isMaxed = true;
			World.sendWorldMessage("<col=ff8c38><img=7>News: " + player.getDisplayName() + " has just been awarded the Max cape!</col>", false);
		}
		return true;
	}
}
