package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.camp.CampWeather;
import com.shatteredpixel.shatteredpixeldungeon.camp.WorldTime;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampWatchtowerSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

/** 营地瞭望塔：查看明天天气。 */
public class CampWatchtower extends CampNPC {

	{
		spriteClass = CampWatchtowerSprite.class;
	}

	@Override
	public String name() {
		return "瞭望塔";
	}

	@Override
	protected void openWindow() {
		String msg = "今天：" + WorldTime.dateLabel()
				+ "\n明天：" + CampWeather.forecastLabel();
		GameScene.show(new WndOptions("瞭望塔", msg, "离开"));
	}
}
