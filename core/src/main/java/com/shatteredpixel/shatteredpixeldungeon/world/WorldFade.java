package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;

/** 窗口换页时的短暂黑场，遮住地形与英雄重定位。 */
public class WorldFade extends Group {

	private final ColorBlock black;
	private float life;

	public WorldFade() {
		super();
		camera = PixelScene.uiCamera;
		black = new ColorBlock(1, 1, 0xff000000);
		black.alpha(0f);
		add(black);
	}

	public void trigger() {
		life = 0.28f;
		black.alpha(1f);
	}

	@Override
	public void update() {
		super.update();
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		black.size(w, h);
		if (life > 0) {
			life -= Game.elapsed;
			black.alpha(Math.max(0, life / 0.28f));
		}
	}
}
