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
package com.rs.game.content.tutorialisland;

import com.rs.Settings;
import com.rs.engine.dialogue.Conversation;
import com.rs.engine.dialogue.Dialogue;
import com.rs.engine.dialogue.HeadE;
import com.rs.engine.dialogue.statements.*;
import com.rs.game.World;
import com.rs.game.content.achievements.Achievement;
import com.rs.game.content.tutorialisland.TutorialIslandController.Stage;
import com.rs.game.model.entity.npc.NPC;
import com.rs.game.model.entity.player.Player;
import com.rs.game.model.entity.player.managers.InterfaceManager.Sub;
import com.rs.lib.game.Tile;

public class MagicInstructor extends Conversation {

	public MagicInstructor(Player player, NPC npc, TutorialIslandController ctrl) {
		super(player);

		if (ctrl.inSection(Stage.TALK_TO_MAGIC_INSTRUCTOR, Stage.TALK_TO_MAGIC_INSTRUCTOR_2)) {
			addNext(new PlayerStatement(HeadE.NO_EXPRESSION, "Hello."));
			addNext(new NPCStatement(npc.getId(), HeadE.CHEERFUL, "Good day, newcomer. My name is Terrova. I'm here", "to tell you about Magic. Let's start by opening your", "spell list."));
			addNext(new Dialogue().setFunc(() -> ctrl.nextStage(Stage.OPEN_MAGIC_TAB)));
		} else if (ctrl.inSection(Stage.TALK_TO_MAGIC_INSTRUCTOR_2, Stage.TALK_TO_MAGIC_INSTRUCTOR_3)) {
			addNext(new NPCStatement(npc.getId(), HeadE.CHEERFUL, "Currently you can only cast one offensive spell called", "Wind Strike. Let's try it out on one of those chickens."));
			if (player.getInventory().missingItems(558, 556))
				addNext(new Dialogue(new LegacyItemStatement(558, 556, "", "Terrova gives you some <col=0000FF>air runes</col> and <col=0000FF>mind runes</col>."), () -> {
					player.getInventory().addItem(558, 5);
					player.getInventory().addItem(556, 5);
				}));
			addNext(() -> ctrl.nextStage(Stage.CAST_WIND_STRIKE));
		} else if (ctrl.pastStage(Stage.TALK_TO_MAGIC_INSTRUCTOR_3)) {
			addNext(new NPCStatement(npc.getId(), HeadE.CHEERFUL, "Well, you're all finished here now. I'll give you a", "reasonable number of runes when you leave."));
			addNext(new OptionStatement("Do you want to go to the mainland?", "Yes", "No"));
			addNext(new Dialogue(new SimpleStatement("Welcome to the mainland!", "If you get lost, look for a signpost or use the Home Teleport", "spell to return to a familiar place."), () -> {
				World.sendWorldMessage("<img=5><col=FF0000>"+player.getDisplayName()+" has just joined "+Settings.getConfig().getServerName()+"!</col>", false);
				player.tele(Tile.of(Settings.getConfig().getPlayerStartTile()));
				player.getControllerManager().forceStop();
				player.getInterfaceManager().sendSubDefaults(Sub.ALL_GAME_TABS);
				player.giveStarter();
				player.getInterfaceManager().sendAchievementComplete(Achievement.THE_JOURNEY_BEGINS_3521);
			}));
		}

		create();
	}
}
