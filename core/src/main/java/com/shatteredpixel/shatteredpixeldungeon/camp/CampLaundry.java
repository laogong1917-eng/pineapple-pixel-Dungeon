package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;

/** 晾衣绳上随风摆动的三块布。绳子/木桩画在地面层，布由这里动态绘制。 */
public class CampLaundry extends Group {

	private static class Cloth {
		ColorBlock sprite;
		float baseX, baseY, phase;
	}

	private final Cloth[] cloths = new Cloth[3];

	public CampLaundry() {
		super();

		// 对应地面层 x=12*16 的晾衣绳，布的位置在绳下方
		int baseX = 12 * 16 + 6 + CampLevel.OX * 16;
		int baseY = 10 * 16 + 9 + CampLevel.OY * 16;

		int[] colors = {0xFF785A3C, 0xFF963C32, 0xFF8C6A48};
		for (int i = 0; i < 3; i++) {
			Cloth c = new Cloth();
			c.sprite = new ColorBlock(4, 6, colors[i]);
			c.baseX = baseX + i * 8;
			c.baseY = baseY;
			c.phase = i * 1.9f;
			c.sprite.x = c.baseX;
			c.sprite.y = c.baseY;
			cloths[i] = c;
			add(c.sprite);
		}
	}

	@Override
	public void update() {
		super.update();

		float wind = CampWeather.campWind();
		float dir = (float) Math.cos(CampWeather.windAngle());
		float amp = 0.7f + Math.min(1.2f, wind * 0.12f);
		float t = Game.elapsed * 2.6f;

		for (Cloth c : cloths) {
			float sway = (float) Math.sin(t + c.phase) * amp * dir;
			c.sprite.x = c.baseX + sway;
			c.sprite.y = c.baseY + Math.abs(sway) * 0.25f;
		}
	}
}
