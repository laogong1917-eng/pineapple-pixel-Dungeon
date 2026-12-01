package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.camp.WorldTime;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampBedSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

/** 帐篷里的床铺：可以睡到天亮。 */
public class CampBed extends CampNPC {

	{
		spriteClass = CampBedSprite.class;
	}

	@Override
	public String name() {
		return "床铺";
	}

	@Override
	protected void openWindow() {
		GameScene.show(new WndOptions("帐篷", "要睡到什么时候？", "睡到天亮", "睡到晚上", "再等等") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					sleep(false);
				} else if (index == 1) {
					sleep(true);
				}
			}
		});
	}

	private void sleep(boolean untilNight) {
		if (Dungeon.hero == null) {
			return;
		}
		Dungeon.hero.HP = Dungeon.hero.HT;
		Hunger hunger = Dungeon.hero.buff(Hunger.class);
		if (hunger != null) {
			hunger.affectHunger(untilNight ? 80f : 120f);
		}
		Buff.detach(Dungeon.hero, Chill.class);
		if (untilNight) {
			WorldTime.sleepUntilNight();
			GLog.h("你睡到入夜，体力恢复了。");
		} else {
			WorldTime.sleepUntilDawn();
			GLog.h("你睡到天亮，体力恢复了。");
		}
		GLog.h("现在是：" + WorldTime.dateLabel() + "，" + com.shatteredpixel.shatteredpixeldungeon.camp.CampWeather.label() + "。");
	}
}
