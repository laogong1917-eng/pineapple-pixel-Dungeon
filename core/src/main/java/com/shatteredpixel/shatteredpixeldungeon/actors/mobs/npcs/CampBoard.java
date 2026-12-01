package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.camp.CampUpgrades;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampBoardSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

/** 营地升级板：花金币升级仓库、水井和菜地。 */
public class CampBoard extends CampNPC {

	{
		spriteClass = CampBoardSprite.class;
	}

	@Override
	public String name() {
		return "营地升级板";
	}

	@Override
	protected void openWindow() {
		String msg = "仓库容量：" + CampUpgrades.stashCapacity()
				+ "\n水井恢复：" + CampUpgrades.wellHeal()
				+ "\n菜地产量：" + CampUpgrades.gardenYield()
				+ "\n金币：" + Dungeon.gold;

		String stash = CampUpgrades.stash >= CampUpgrades.MAX
				? "仓库已满级" : "升级仓库（" + CampUpgrades.stashCost() + "金）";
		String well = CampUpgrades.well >= CampUpgrades.MAX
				? "水井已满级" : "升级水井（" + CampUpgrades.wellCost() + "金）";
		String garden = CampUpgrades.garden >= CampUpgrades.MAX
				? "菜地已满级" : "升级菜地（" + CampUpgrades.gardenCost() + "金）";

		GameScene.show(new WndOptions("营地升级", msg, stash, well, garden, "离开") {
			@Override
			protected void onSelect(int index) {
				upgrade(index);
			}
		});
	}

	private void upgrade(int index) {
		int cost;
		if (index == 0) {
			if (CampUpgrades.stash >= CampUpgrades.MAX) return;
			cost = CampUpgrades.stashCost();
			if (!pay(cost)) return;
			CampUpgrades.stash++;
			GLog.h("仓库扩建完成，容量 " + CampUpgrades.stashCapacity());
		} else if (index == 1) {
			if (CampUpgrades.well >= CampUpgrades.MAX) return;
			cost = CampUpgrades.wellCost();
			if (!pay(cost)) return;
			CampUpgrades.well++;
			GLog.h("水井修整完成，每次恢复 " + CampUpgrades.wellHeal());
		} else if (index == 2) {
			if (CampUpgrades.garden >= CampUpgrades.MAX) return;
			cost = CampUpgrades.gardenCost();
			if (!pay(cost)) return;
			CampUpgrades.garden++;
			GLog.h("菜地扩建完成，每次收 " + CampUpgrades.gardenYield() + " 份");
		}
	}

	private boolean pay(int cost) {
		if (Dungeon.gold < cost) {
			GLog.w("金币不够，还差 " + (cost - Dungeon.gold));
			return false;
		}
		Dungeon.gold -= cost;
		return true;
	}
}
