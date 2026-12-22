package com.rs.game.content.world.npcs.max;

import com.rs.cache.loaders.ItemDefinitions;
import com.rs.game.World;
import com.rs.game.content.world.npcs.max.tasks.*;
import com.rs.game.model.entity.actions.EntityFollow;
import com.rs.game.model.entity.npc.NPC;
import com.rs.game.model.entity.npc.NPCBodyMeshModifier;
import com.rs.game.tasks.WorldTasks;
import com.rs.lib.game.Animation;
import com.rs.lib.game.Tile;
import com.rs.plugin.annotations.PluginEventHandler;
import com.rs.plugin.annotations.ServerStartupEvent;
import com.rs.plugin.handlers.NPCClickHandler;
import com.rs.plugin.handlers.NPCInstanceHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@PluginEventHandler
public class Max extends NPC {
	
	public static final int NORM = 3373, PESTLE = 3374, FLETCH = 3380, SMITH = 3399, ADZE = 3705;
	private static final Tile START_TILE = Tile.of(3213, 3423, 0);
	private static Max roamingMax;
	
	private Task task;
	private int sleepTicks;
	private int right = -1, left = -1;
	
	private Max(int id, Tile tile) {
		super(id, tile);
		setRun(true);
		setIgnoreNPCClipping(true);
		transformIntoNPC(PESTLE);
		nextTask();
		setLoadsUpdateZones();
	}

	public static boolean isRoamingForm(int id) {
		return id == NORM || id == PESTLE || id == FLETCH || id == SMITH || id == ADZE;
	}

	private static synchronized Max getOrCreate(int id, Tile tile) {
		if (roamingMax == null || roamingMax.hasFinished())
			roamingMax = new Max(id, tile);
		return roamingMax;
	}

	@ServerStartupEvent(ServerStartupEvent.Priority.POST_PROCESS)
	public static void spawnRoamingMax() {
		World.spawnNPC(ADZE, START_TILE);
	}
	
	public void setTask(Task task) {
		this.task = task;
	}
	
	@Override
	public void processNPC() {
		super.processNPC();
		if (task != null && sleepTicks-- <= 0)
			sleepTicks = task.tick(this);
	}

	public static int getCombatLevel(int atk, int str, int def, int range, int magic, int hp, int pray, int summ) {
		int meleeBased = atk + str;
		int rangeBased = (int) (range * 1.5);
		int magicBased = (int) (magic * 1.5);
		int realBase = meleeBased;
		if (rangeBased > realBase)
			realBase = rangeBased;
		if (magicBased > realBase)
			realBase = magicBased;
		realBase *= 1.3;
		realBase = ((realBase + def + hp + (pray / 2)) + (summ / 2)) / 4;
		return realBase;
	}
	
	public void wearItems(int weapon, int shield) {
		this.right = weapon;
		this.left = shield;
		setBodyMeshModifier(new NPCBodyMeshModifier(getDefinitions())
						 //head   body   legs   boots  gloves
				.addModels(65291, 62746, 62743, 53327, 2301, weapon == -1 ? -1 : ItemDefinitions.getDefs(weapon).maleEquip1, 65300, shield == -1 ? -1 : ItemDefinitions.getDefs(shield).maleEquip1, 252));
	}

	public void itemAnim(Animation anim, int delay) {
		int prevRight = right;
		int prevLeft = left;
		wearItems(anim.getDefs().rightHandItem, anim.getDefs().leftHandItem);
		setNextAnimation(anim);
		WorldTasks.delay(delay, () -> wearItems(prevRight, prevLeft));
	}

	public void nextTask() {
		getActionManager().forceStop();
		task = getNextPossibleTasks().get(0);
	}

	private List<Task> getNextPossibleTasks() {
		List<Task> nextTasks = new ArrayList<>();
		nextTasks.add(new MaxTaskWC());
		nextTasks.add(new MaxTaskFarm());
		nextTasks.add(new MaxTaskFM());
		nextTasks.add(new MaxTaskAlch());
		nextTasks.add(new MaxTaskSmith());
		nextTasks.add(new MaxTaskCook());
		Collections.shuffle(nextTasks);
		if (task == null)
			return nextTasks;
		return nextTasks.stream().filter(pred -> !pred.getClass().isAssignableFrom(task.getClass())).collect(Collectors.toList());
	}
	
	public static NPCClickHandler clickClose = new NPCClickHandler(new Object[] { NORM, PESTLE, FLETCH, SMITH, ADZE }, new String[] { "Talk-to", "Trade" }, e -> {
		if (!(e.getNPC() instanceof Max max))
			return;
		switch(e.getOption()) {
			case "Talk-to" -> e.getPlayer().startConversation(new MaxD(e.getPlayer(), max));
			case "Trade" -> MaxD.openTrade(e.getPlayer(), max);
		}
	});

	public static NPCClickHandler clickDistance = new NPCClickHandler(false, new Object[] { NORM, PESTLE, FLETCH, SMITH, ADZE }, new String[] { "Follow" }, e -> e.getPlayer().getActionManager().setAction(new EntityFollow(e.getNPC())));
	
	public static NPCInstanceHandler toFunc = new NPCInstanceHandler(new Object[] { NORM, PESTLE, FLETCH, SMITH, ADZE }, Max::getOrCreate);
}
