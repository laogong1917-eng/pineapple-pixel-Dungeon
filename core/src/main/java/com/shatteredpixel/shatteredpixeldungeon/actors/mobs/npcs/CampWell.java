package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.camp.CampUpgrades;
import com.shatteredpixel.shatteredpixeldungeon.camp.WorldTime;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampWellSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;

/** 营地水井：每天只能喝一次，升级提高恢复量。 */
public class CampWell extends CampNPC {

	{
		spriteClass = CampWellSprite.class;
	}

	private int lastDay = -1;

	@Override
	public String name() {
		return "水井";
	}

	@Override
	protected void openWindow() {
		if (lastDay == WorldTime.dayNumber()) {
			GameScene.show(new WndOptions("水井", "今天已经喝过井水了，明天再来吧。", "离开"));
			return;
		}

		GameScene.show(new WndOptions("水井", "井水清凉，能洗掉一身寒气。\n今天还能喝一次。", "喝一口", "离开") {
			@Override
			protected void onSelect(int index) {
				if (index == 0 && Dungeon.hero != null && lastDay != WorldTime.dayNumber()) {
					lastDay = WorldTime.dayNumber();
					int heal = CampUpgrades.wellHeal();
					Dungeon.hero.HP = Math.min(Dungeon.hero.HT, Dungeon.hero.HP + heal);
					Buff.detach(Dungeon.hero, Chill.class);
					GLog.h("你喝了几口井水，恢复了 " + heal + " 点生命。");
				}
			}
		});
	}

	private static final String LAST_DAY = "last_day";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LAST_DAY, lastDay);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		lastDay = bundle.getInt(LAST_DAY);
	}
}
