package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.camp.CampUpgrades;
import com.shatteredpixel.shatteredpixeldungeon.camp.WorldTime;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampGardenSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;

/** 营地菜地：每几天可以收获一次食物。 */
public class CampGarden extends CampNPC {

	{
		spriteClass = CampGardenSprite.class;
	}

	private int readyDay = -1;

	@Override
	public String name() {
		return "菜地";
	}

	@Override
	protected void openWindow() {
		if (readyDay < 0) {
			readyDay = WorldTime.dayNumber() + 2;
		}
		int days = readyDay - WorldTime.dayNumber();
		if (days > 0) {
			GameScene.show(new WndOptions("菜地", "菜还没长好，还要 " + days + " 天。", "离开"));
			return;
		}

		GameScene.show(new WndOptions("菜地", "菜已经熟了，要收吗？", "收获", "离开") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					harvest();
				}
			}
		});
	}

	private void harvest() {
		int yield = CampUpgrades.gardenYield();
		for (int i = 0; i < yield; i++) {
			new Food().collect();
		}
		readyDay = WorldTime.dayNumber() + 2;
		GLog.h("你收了 " + yield + " 份菜。");
	}

	private static final String READY_DAY = "ready_day";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(READY_DAY, readyDay);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		readyDay = bundle.getInt(READY_DAY);
	}
}
