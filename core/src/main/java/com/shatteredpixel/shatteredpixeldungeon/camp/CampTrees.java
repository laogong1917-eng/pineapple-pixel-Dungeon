package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

/**
 * 营地树层的风摆：8 帧树冠左右偏移，按风速播放，风向为西时反向播放。
 * 画面只影响树冠，地面和树影保持不动。
 */
public class CampTrees extends Image {

	private static final String[] FRAMES = {
			Assets.Environment.CAMP_TREES_0,
			Assets.Environment.CAMP_TREES_1,
			Assets.Environment.CAMP_TREES_2,
			Assets.Environment.CAMP_TREES_3,
			Assets.Environment.CAMP_TREES_4,
			Assets.Environment.CAMP_TREES_5,
			Assets.Environment.CAMP_TREES_6,
			Assets.Environment.CAMP_TREES_7,
			Assets.Environment.CAMP_TREES_8,
			Assets.Environment.CAMP_TREES_9,
			Assets.Environment.CAMP_TREES_10,
			Assets.Environment.CAMP_TREES_11,
	};

	private int frame = 0;
	private float time = 0;

	public CampTrees() {
		super(FRAMES[0]);
		x = 0;
		y = 0;
	}

	@Override
	public void update() {
		super.update();

		float wind = CampWeather.campWind();
		float dir = CampWeather.windAngle();
		float horizontal = (float) Math.cos(dir);

		float speed = 1.0f + Math.min(0.8f, wind * 0.05f);
		time += Game.elapsed * speed;

		int f = ((int) (time * 12f)) % 12;
		if (horizontal < 0) {
			f = 11 - f;
		}

		if (f != frame) {
			frame = f;
			texture(FRAMES[f]);
		}
	}
}
