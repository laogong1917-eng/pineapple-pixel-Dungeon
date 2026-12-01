package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

/** 轻量粒子层：空气中的尘埃/微光。 */
public class DustMotes extends Group {

	private final Image[] motes;
	private final float[] vx, vy, phase;

	public DustMotes() {
		super();
		camera = PixelScene.uiCamera;
		motes = new Image[24];
		vx = new float[motes.length];
		vy = new float[motes.length];
		phase = new float[motes.length];
		for (int i = 0; i < motes.length; i++) {
			Image m = new Image(Assets.Environment.CAMP_MOTE);
			m.alpha(0.35f + Random.Float() * 0.25f);
			m.scale.set(0.7f + Random.Float() * 0.8f);
			m.x = Random.Float() * PixelScene.uiCamera.width;
			m.y = Random.Float() * PixelScene.uiCamera.height;
			vx[i] = Random.Float(-4f, 4f);
			vy[i] = Random.Float(-2f, 2f);
			phase[i] = Random.Float(6.28f);
			motes[i] = m;
			add(m);
		}
	}

	@Override
	public void update() {
		super.update();
		float dt = Math.min(Game.elapsed, 0.05f);
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		for (int i = 0; i < motes.length; i++) {
			Image m = motes[i];
			m.x += (vx[i] + (float) Math.sin(Game.elapsed * 0.8f + phase[i]) * 2f) * dt;
			m.y += (vy[i] + (float) Math.cos(Game.elapsed * 0.6f + phase[i]) * 1.5f) * dt;
			if (m.x < -8) m.x = w + 8;
			if (m.x > w + 8) m.x = -8;
			if (m.y < -8) m.y = h + 8;
			if (m.y > h + 8) m.y = -8;
		}
	}
}
