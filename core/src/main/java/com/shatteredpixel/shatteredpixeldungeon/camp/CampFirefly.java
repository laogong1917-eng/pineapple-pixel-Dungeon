package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Image;

/** WA 风格的萤火虫光点：柔和的加法光，不随 UI 缩放。 */
public class CampFirefly extends Image {

	public CampFirefly() {
		super(Assets.Environment.CAMP_FIREFLY);
	}

	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}
}
