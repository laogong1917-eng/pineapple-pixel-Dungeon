package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.MovieClip;

/** 营地设施不能像人一样转向。 */
public abstract class CampFacilitySprite extends MobSprite {

	public CampFacilitySprite() {
		super();
		renderShadow = false;
	}

	@Override
	public void turnTo(int from, int to) {
		// 设施固定朝向
	}
}
