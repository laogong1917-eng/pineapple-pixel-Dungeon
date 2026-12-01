package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

/** pixelfx 的荒野鸟和蝴蝶，会飞、会躲人。 */
public class CampCritters extends Group {

	private static class Critter extends MovieClip {
		float vx, vy;
		float minX, minY, maxX, maxY;
		float phase;
		boolean bird;

		Critter(String asset, int fw, int fh, int frames, int fps, float scl, boolean bird) {
			super(asset);
			TextureFilm film = new TextureFilm(asset, fw, fh);
			Animation anim = new Animation(fps, true);
			Integer[] ids = new Integer[frames];
			for (int i = 0; i < frames; i++) ids[i] = i;
			anim.frames(film, ids);
			play(anim);
			scale.set(scl);
			this.bird = bird;
		}
	}

	private final Critter[] critters;

	public CampCritters() {
		this(0, 0, 784, 656, 3, 4);
	}

	public CampCritters(float x0, float y0, float x1, float y1, int birds, int butterflies) {
		super();
		critters = new Critter[birds + butterflies];

		for (int i = 0; i < birds; i++) {
			Critter c = new Critter(Assets.Environment.CAMP_BIRD, 112, 80, 72, 10, 0.28f, true);
			c.minX = x0 + 8; c.maxX = x1 - 8;
			c.minY = y0 + 8; c.maxY = y1 - 8;
			c.x = x0 + Random.Float() * (x1 - x0);
			c.y = y0 + Random.Float() * (y1 - y0) * 0.65f;
			c.vx = Random.Float(-45f, 45f);
			c.vy = Random.Float(-20f, 20f);
			c.phase = Random.Float(6.28f);
			critters[i] = c;
			add(c);
		}

		for (int i = 0; i < butterflies; i++) {
			Critter c = new Critter(Assets.Environment.CAMP_BUTTERFLY, 128, 88, 96, 12, 0.22f, false);
			c.minX = x0 + 4; c.maxX = x1 - 4;
			c.minY = y0 + 4; c.maxY = y1 - 4;
			c.x = x0 + Random.Float() * (x1 - x0);
			c.y = y0 + Random.Float() * (y1 - y0);
			c.vx = Random.Float(-20f, 20f);
			c.vy = Random.Float(-15f, 15f);
			c.phase = Random.Float(6.28f);
			critters[birds + i] = c;
			add(c);
		}
	}

	@Override
	public void update() {
		super.update();
		float dt = Math.min(Game.elapsed, 0.05f);
		float t = Game.elapsed;
		float hx = -9999, hy = -9999;
		if (Dungeon.hero != null && Dungeon.hero.sprite != null) {
			hx = Dungeon.hero.sprite.center().x;
			hy = Dungeon.hero.sprite.center().y;
		}

		for (Critter c : critters) {
			if (c == null) continue;

			float dx = c.x - hx;
			float dy = c.y - hy;
			float dist = (float) Math.sqrt(dx * dx + dy * dy);
			float flee = c.bird ? 95f : 42f;

			if (dist < flee && dist > 0.01f) {
				float speed = c.bird ? 165f : 65f;
				c.vx = dx / dist * speed;
				c.vy = dy / dist * speed;
			} else if (c.bird) {
				c.vx += (float) Math.sin(t * 1.3f + c.phase) * 18f * dt;
				c.vy += (float) Math.cos(t * 1.7f + c.phase) * 10f * dt;
				c.vx = clamp(c.vx, -60f, 60f);
				c.vy = clamp(c.vy, -30f, 30f);
			} else {
				c.vx += (float) Math.sin(t * 2.1f + c.phase) * 28f * dt;
				c.vy += (float) Math.cos(t * 2.8f + c.phase) * 22f * dt;
				c.vx = clamp(c.vx, -30f, 30f);
				c.vy = clamp(c.vy, -25f, 25f);
			}

			c.x += c.vx * dt;
			c.y += c.vy * dt;

			if (c.x < c.minX) { c.x = c.minX; c.vx = Math.abs(c.vx); }
			if (c.x > c.maxX) { c.x = c.maxX; c.vx = -Math.abs(c.vx); }
			if (c.y < c.minY) { c.y = c.minY; c.vy = Math.abs(c.vy); }
			if (c.y > c.maxY) { c.y = c.maxY; c.vy = -Math.abs(c.vy); }

			c.flipHorizontal = c.vx < 0;
		}
	}

	private static float clamp(float v, float min, float max) {
		return Math.max(min, Math.min(max, v));
	}
}
