/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hanzi.HanziLoot;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.tiles.ExpeditionSurface;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 「营地 + 出击」玩法的核心状态。
 *
 * 营地本身是一个 depth=0、branch=CAMP_BRANCH 的特殊关卡；
 * 每次出击会把某个 Zone 对应的 depth 重新生成一次，并把关卡里的出入口都接到营地。
 * 玩家从出口楼梯离开就算撤离成功，随身物资保留；倒下则被拖回营地并丢失随身物资。
 */
public class Expedition {

	public static final int CAMP_BRANCH = 2;

	//最近一次出击的地点，用于界面显示（读档后也能靠 depth 反查）
	private static Zone lastZone;

	private static boolean rescuing = false;

	public static boolean inCamp() {
		return Dungeon.depth == 0 && Dungeon.branch == CAMP_BRANCH;
	}

	public static boolean inRaid() {
		return Dungeon.hero != null && Dungeon.depth > 0 && Dungeon.branch == 0;
	}

	public static Zone zone() {
		if (lastZone != null && lastZone.depth() == Dungeon.depth) {
			return lastZone;
		}
		return Zone.byDepth(Dungeon.depth);
	}

	public static String zoneName() {
		Zone z = zone();
		return z == null ? "未知区域" : z.title();
	}

	/** 从营地出发，前往指定地点。 */
	public static void start(Zone zone) {
		if (!inCamp() || Dungeon.hero == null || Dungeon.level == null) {
			return;
		}

		lastZone = zone;

		//每次出击都要一张新地图：换一个随机盐，并清掉旧的生成记录
		Dungeon.raidSalt = Random.Long();
		Dungeon.generatedLevels.remove((Integer) zone.depth());

		InterlevelScene.curTransition = new LevelTransition(
				Dungeon.level,
				Dungeon.hero.pos,
				LevelTransition.Type.REGULAR_EXIT,
				zone.depth(),
				0,
				LevelTransition.Type.REGULAR_ENTRANCE
		);
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene(InterlevelScene.class);
	}

	/**
	 * 关卡生成完毕后的加工：
	 * 1. 把该关卡的所有楼梯都改成通往营地，这样出口就是撤离点；
	 * 2. 额外撒一批物资，密度随危险度上升。
	 */
	public static void prepareLevel(Level level) {
		if (level == null || Dungeon.branch != 0 || Dungeon.depth <= 0) {
			return;
		}

		Zone zone = Zone.byDepth(Dungeon.depth);
		if (zone == null) {
			return;
		}
		lastZone = zone;

		ExpeditionWorld.expand(level);

		for (LevelTransition t : new ArrayList<>(level.transitions)) {
			if (t.type == LevelTransition.Type.REGULAR_ENTRANCE) {
				//入口不再作为撤离点：进图后不能原路退出
				level.transitions.remove(t);
			} else if (t.type == LevelTransition.Type.REGULAR_EXIT) {
				//只有真正的出口通向营地
				t.destDepth = 0;
				t.destBranch = CAMP_BRANCH;
				t.destType = LevelTransition.Type.REGULAR_ENTRANCE;
			}
		}

		//出生点周围留出安全区，别一下地就贴脸
		int spawn = level.entrance();
		for (Mob mob : new ArrayList<>(level.mobs)) {
			if (level.distance(spawn, mob.pos) <= 8) {
				level.mobs.remove(mob);
			}
		}
		//保证出口和入口分离，出口放在离出生点最远的 EXIT 格
		int entrance = level.entrance();
		int best = -1;
		int bestDist = -1;
		for (int i = 0; i < level.length(); i++) {
			if (level.map[i] == Terrain.EXIT) {
				int d = level.distance(entrance, i);
				if (d > bestDist) { bestDist = d; best = i; }
			}
		}
		if (best == -1) {
			for (int i = 0; i < level.length(); i++) {
				if (level.passable[i]) {
					int d = level.distance(entrance, i);
					if (d > bestDist) { bestDist = d; best = i; }
				}
			}
			if (best != -1) {
				level.map[best] = Terrain.EXIT;
				level.passable[best] = true;
				level.solid[best] = false;
			}
		}
		if (best != -1) {
			for (LevelTransition t : new ArrayList<>(level.transitions)) {
				if (t.type == LevelTransition.Type.REGULAR_EXIT) level.transitions.remove(t);
			}
			level.exit = best;
			level.transitions.add(new LevelTransition(level, best,
					LevelTransition.Type.REGULAR_EXIT, 0, CAMP_BRANCH,
					LevelTransition.Type.REGULAR_ENTRANCE));
		}
		//清理被建筑/墙体覆盖的怪物，避免刷在墙里
		for (Mob mob : new ArrayList<>(level.mobs)) {
			if (!level.insideMap(mob.pos) || !level.passable[mob.pos]) {
				level.mobs.remove(mob);
			}
		}
		ExpeditionWorld.connectRoads(level);

		ExpeditionSurface surface = new ExpeditionSurface();
		surface.setRect(0, 0, level.width(), level.height());
		level.customTiles.add(surface);
		int extra = zone.extraLoot();
		for (int i = 0; i < extra; i++) {
			int cell = level.randomRespawnCell(null);
			if (cell == -1) {
				continue;
			}
			level.drop(randomLoot(), cell);
		}
	}

	private static Item randomLoot() {
		if (HanziLoot.active()) {
			return HanziLoot.randomLoot();
		}
		int roll = Random.Int(6);
		if (roll == 0) {
			return Generator.random(Generator.Category.FOOD);
		} else if (roll == 1) {
			return Generator.random(Generator.Category.POTION);
		} else {
			return Generator.random();
		}
	}

	/**
	 * 出击失败时丢失随身物资，返回丢失的件数。绑定物品（例如物品合成器）会保留。
	 */
	public static int dropCarried() {
		if (Dungeon.hero == null) {
			return 0;
		}
		int lost = 0;
		for (Item item : new ArrayList<>(Dungeon.hero.belongings.backpack.items)) {
			if (item == null || item.keptThoughLostInvent || item.quantity() <= 0) {
				continue;
			}
			item.detachAll(Dungeon.hero.belongings.backpack);
			lost++;
		}
		return lost;
	}

	/**
	 * 在出击中倒下：丢失随身物资（保留绑定物品），被同伴拖回营地。
	 * 不改用原版死亡结算，所以不会删档。
	 */
	public static void rescue(Object cause) {
		if (rescuing) {
			return;
		}
		rescuing = true;

		Hero hero = Dungeon.hero;
		if (hero == null) {
			rescuing = false;
			return;
		}

		//先让英雄活下来，否则后续逻辑会把他当成尸体
		hero.HP = Math.max(1, hero.HT / 4);
		Buff.prolong(hero, Invulnerability.class, 30f);

		//清掉身上的负面状态，避免回到营地后继续掉血
		for (Buff b : hero.buffs().toArray(new Buff[0])) {
			if (b.type == Buff.buffType.NEGATIVE) {
				b.detach();
			}
		}

		int lost = dropCarried();

		//水袋是生存必需品，丢了就再也拿不到了，救援时补发一个空的
		if (hero.belongings.getItem(Waterskin.class) == null) {
			Waterskin skin = new Waterskin();
			if (!skin.collect()) {
				Dungeon.level.drop(skin, hero.pos);
			}
		}

		final int lostCount = lost;
		final String where = zoneName();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(
						"撤离失败",
						"你倒在了「" + where + "」。\n\n"
								+ "同伴把你拖回了营地。你丢失了随身携带的 " + lostCount + " 件物资，"
								+ "但营地仓库里的东西还在。",
						"回到营地") {
					@Override
					protected void onSelect(int index) {
						returnToCamp();
					}

					@Override
					public void onBackPressed() {
						//关掉窗口也要回营地，避免把英雄丢在出击地图里
						returnToCamp();
					}
				});
			}
		});
	}

	/** 直接从当前关卡回到营地（被打倒返回、或任务中断时使用）。 */
	public static void returnToCamp() {
		rescuing = false;

		if (Dungeon.level == null || Dungeon.hero == null) {
			return;
		}

		Level.beforeTransition();

		InterlevelScene.curTransition = new LevelTransition(
				Dungeon.level,
				Dungeon.hero.pos,
				LevelTransition.Type.REGULAR_ENTRANCE,
				0,
				CAMP_BRANCH,
				LevelTransition.Type.REGULAR_ENTRANCE
		);
		InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
		Game.switchScene(InterlevelScene.class);
	}
}
