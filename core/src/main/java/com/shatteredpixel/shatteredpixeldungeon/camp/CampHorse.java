package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

/** 马车前那匹会吃草/甩头的马。 */
public class CampHorse extends MovieClip {

	public CampHorse() {
		super(Assets.Environment.CAMP_HORSE);
		TextureFilm film = new TextureFilm(Assets.Environment.CAMP_HORSE, 24, 18);
		Animation idle = new Animation(4, true);
		// 站立 4 帧（1 秒）→ 低头吃草 12 帧（3 秒）→ 抬头 4 帧（1 秒）
		idle.frames(film,
				0, 0, 0, 0,
				1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
				0, 0, 0, 0);
		play(idle);
		scale.set(1f);
	}
}
