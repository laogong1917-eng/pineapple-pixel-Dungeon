package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Image;

/** 加法混合的暖色光斑，用来做篝火/灯笼的光。 */
public class CampGlow extends Image {

	public CampGlow() {
		super(Assets.Environment.CAMP_GLOW);
	}

	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}
}
