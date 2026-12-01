package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.camp.WorldTime;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 营地货商：每两天随机刷新四件普通地牢货物。 */
public class CampMerchant extends CampNPC {

	private static final String[] NAMES = {
			"治疗药水", "食物", "鉴定卷轴", "炸弹",
			"火焰药水", "传送卷轴", "魔法地图卷轴", "飞镖",
			"透视药水", "急速药水", "冰霜药水", "毒气药水",
			"麻痹药水", "祛邪卷轴", "恐惧卷轴", "催眠卷轴"
	};
	private static final int[] COSTS = {
			40, 25, 50, 60,
			80, 70, 80, 30,
			60, 120, 80, 80,
			80, 100, 100, 100
	};

	{
		spriteClass = ShopkeeperSprite.class;
	}

	@Override
	public String name() {
		return "营地货商";
	}

	private int nextRefreshDay() {
		return (WorldTime.dayNumber() / 2 + 1) * 2;
	}

	private List<Integer> stock() {
		long epoch = WorldTime.dayNumber() / 2;
		java.util.Random rng = new java.util.Random(Dungeon.seed * 1103515245L + epoch * 7919L + 17L);
		List<Integer> pool = new ArrayList<>();
		for (int i = 0; i < NAMES.length; i++) pool.add(i);
		Collections.shuffle(pool, rng);

		List<Integer> result = new ArrayList<>();
		for (int i = 0; i < 4; i++) result.add(pool.get(i));
		Collections.sort(result);
		return result;
	}

	@Override
	protected void openWindow() {
		List<Integer> stock = stock();
		String msg = "第 " + WorldTime.dayNumber() + " 天随机货单"
				+ "\n下次刷新：第 " + nextRefreshDay() + " 天"
				+ "\n金币：" + Dungeon.gold;

		String[] opts = new String[5];
		for (int i = 0; i < 4; i++) {
			int id = stock.get(i);
			opts[i] = NAMES[id] + "（" + COSTS[id] + "金）";
		}
		opts[4] = "离开";

		GameScene.show(new WndOptions("营地货商", msg, opts) {
			@Override
			protected void onSelect(int index) {
				if (index < 0 || index > 3) return;
				int id = stock.get(index);
				int cost = COSTS[id];
				if (Dungeon.gold < cost) {
					GLog.w("金币不够。");
					return;
				}
				Dungeon.gold -= cost;
				Item item = create(id);
				item.collect();
				GLog.h("你买了 " + item.name() + "。");
			}
		});
	}

	private Item create(int id) {
		switch (id) {
			case 0: return new PotionOfHealing();
			case 1: return new Food();
			case 2: return new ScrollOfIdentify();
			case 3: return new Bomb();
			case 4: return new PotionOfLiquidFlame();
			case 5: return new ScrollOfTeleportation();
			case 6: return new ScrollOfMagicMapping();
			case 7: return new Dart();
			case 8: return new PotionOfMindVision();
			case 9: return new PotionOfHaste();
			case 10: return new PotionOfFrost();
			case 11: return new PotionOfToxicGas();
			case 12: return new PotionOfParalyticGas();
			case 13: return new ScrollOfRemoveCurse();
			case 14: return new ScrollOfTerror();
			default: return new ScrollOfLullaby();
		}
	}
}
