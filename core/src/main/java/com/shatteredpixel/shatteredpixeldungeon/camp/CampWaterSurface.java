package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

/** 预烘焙的像素级弧形水面：正常地牢水纹理，按椭圆遮罩裁边。 */
public class CampWaterSurface extends MovieClip {

	public CampWaterSurface() {
		super(Assets.Environment.CAMP_LAKE_SMOOTH);
		TextureFilm film = new TextureFilm(Assets.Environment.CAMP_LAKE_SMOOTH, 976, 784);
		Animation anim = new Animation(6, true);
		Integer[] ids = new Integer[8];
		for (int i = 0; i < 8; i++) ids[i] = i;
		anim.frames(film, ids);
		play(anim);
		x = 0;
		y = 0;
	}
}
