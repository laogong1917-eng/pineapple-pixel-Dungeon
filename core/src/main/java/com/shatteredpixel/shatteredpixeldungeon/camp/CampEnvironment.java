/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;


import java.util.ArrayList;

/**
 * 营地专属的昼夜/天气表现层：
 * - 全屏色调：黎明暖色、黄昏橙色、夜晚深蓝，阴雨/雾/雪再压一层；
 * - 屏幕空间粒子：雨、雪、萤火虫、落叶；
 * - 雷雨闪电；
 * - 顶部时间/天气/预报 HUD。
 *
 * 这一层加在迷雾之上、状态栏和工具栏之下，所以不会挡住 UI。
 */
public class CampEnvironment extends Group {

	private static final int RAIN_POOL = 180;
	private static final int SNOW_POOL = 120;
	private static final int FIREFLY_POOL = 20;
	private static final int LEAF_POOL = 14;

	private ColorBlock nightTint;
	private ColorBlock dawnTint;
	private ColorBlock duskTint;
	private ColorBlock weatherTint;
	private ColorBlock snowTint;
	private ColorBlock fogTint;
	private ColorBlock flash;

	private ColorBlock bar;
	private RenderedTextBlock timeText;
	private RenderedTextBlock weatherText;

	private Group fx;
	private final java.util.Random fxRng = new java.util.Random();

	private CampGlow fireGlow, tentGlow, barnGlow, smithGlow;
	private float nightDarkness;

	private float rf(){ return fxRng.nextFloat(); }
	private float rf(float max){ return fxRng.nextFloat() * max; }
	private float rf(float min, float max){ return min + fxRng.nextFloat() * (max - min); }
	private final ArrayList<Particle> rain = new ArrayList<>();
	private final ArrayList<Particle> snow = new ArrayList<>();
	private final ArrayList<Particle> fireflies = new ArrayList<>();
	private final ArrayList<Particle> leaves = new ArrayList<>();

	private float flashTimer = 0f;
	private float hudTimer = 0f;
	private float restClock = 0f;
	private String lastTime = "";
	private String lastWeather = "";
	private int screenW = -1;
	private int screenH = -1;

	private static class Particle {
		Image sprite;
		float vx, vy, phase;
		float wx, wy;
	}

	public CampEnvironment() {
		super();
		camera = PixelScene.uiCamera;

		int w = Math.max(1, (int) PixelScene.uiCamera.width);
		int h = Math.max(1, (int) PixelScene.uiCamera.height);

		nightTint = new ColorBlock(w, h, 0xFF08102A);
		nightTint.alpha(0);
		add(nightTint);

		dawnTint = new ColorBlock(w, h, 0xFFFFB070);
		dawnTint.alpha(0);
		add(dawnTint);

		duskTint = new ColorBlock(w, h, 0xFFFF6A3A);
		duskTint.alpha(0);
		add(duskTint);

		weatherTint = new ColorBlock(w, h, 0xFF202830);
		weatherTint.alpha(0);
		add(weatherTint);

		snowTint = new ColorBlock(w, h, 0xFFE8F4FF);
		snowTint.alpha(0);
		add(snowTint);

		fogTint = new ColorBlock(w, h, 0xFFB8C4CC);
		fogTint.alpha(0);
		add(fogTint);

		fireGlow = new CampGlow(); add(fireGlow);
		tentGlow = new CampGlow(); add(tentGlow);
		barnGlow = new CampGlow(); add(barnGlow);
		smithGlow = new CampGlow(); add(smithGlow);

		fx = new Group();
		add(fx);

		flash = new ColorBlock(w, h, 0xFFFFFFFF);
		flash.alpha(0);
		add(flash);

		bar = new ColorBlock(140, 24, 0xFF0B0F14);
		bar.alpha(0.45f);
		bar.visible = false;
		add(bar);

		timeText = PixelScene.renderTextBlock(7);
		timeText.hardlight(0xFFF0C0);
		add(timeText);

		weatherText = PixelScene.renderTextBlock(7);
		weatherText.hardlight(0xD8E4C0);
		add(weatherText);

		buildPools(w, h);
		updateHud(w, h);
	}

	private void buildPools(int w, int h) {
		for (int i = 0; i < RAIN_POOL; i++) {
			Particle p = new Particle();
			p.sprite = new ColorBlock(1, 4, 0xFF9CB8DC);
			p.sprite.alpha(0.7f);
			p.sprite.visible = false;
			fx.add(p.sprite);
			rain.add(p);
		}
		for (int i = 0; i < SNOW_POOL; i++) {
			Particle p = new Particle();
			p.sprite = new ColorBlock(2, 2, 0xFFE8F0F8);
			p.sprite.alpha(0.85f);
			p.sprite.visible = false;
			fx.add(p.sprite);
			snow.add(p);
		}
		for (int i = 0; i < FIREFLY_POOL; i++) {
			Particle p = new Particle();
			p.sprite = new CampFirefly();
			p.sprite.alpha(0.6f);
			p.sprite.visible = false;
			p.phase = rf(6.28f);
			fx.add(p.sprite);
			fireflies.add(p);
		}
		for (int i = 0; i < LEAF_POOL; i++) {
			Particle p = new Particle();
			p.sprite = new ColorBlock(2, 2, 0xFFC0783A);
			p.sprite.alpha(0.8f);
			p.sprite.visible = false;
			p.phase = rf(6.28f);
			fx.add(p.sprite);
			leaves.add(p);
		}
	}

	@Override
	public void update() {
		super.update();

		int w = Math.max(1, (int) PixelScene.uiCamera.width);
		int h = Math.max(1, (int) PixelScene.uiCamera.height);
		float dt = Math.min(Game.elapsed, 0.1f);

		if (w != screenW || h != screenH) {
			resizeScreen(w, h);
		}

		// 长按休息时按真实时间推进世界时钟
		if (Dungeon.hero != null && Dungeon.hero.resting && Dungeon.level instanceof CampLevel) {
			restClock += dt * 3f;
			while (restClock >= 1f) {
				restClock -= 1f;
				WorldTime.advanceRestTurn();
			}
		} else {
			restClock = 0f;
		}
		updateTint(dt);
		updateGlows();
		updateParticles(dt, w, h);
		updateLightning(dt);
		CampAmbience.update();

		hudTimer += dt;
		if (hudTimer >= 0.25f) {
			hudTimer = 0;
			updateHud(w, h);
		}
	}

	private void resizeScreen(int w, int h) {
		screenW = w;
		screenH = h;
		nightTint.size(w, h);
		dawnTint.size(w, h);
		duskTint.size(w, h);
		weatherTint.size(w, h);
		snowTint.size(w, h);
		fogTint.size(w, h);
		flash.size(w, h);
		updateHud(w, h);
	}

	private void updateHud(int w, int h) {
		String time = WorldTime.dateLabel();
		String comfort = (Dungeon.level instanceof CampLevel) ? ((CampLevel) Dungeon.level).comfortLabel() : "";
		String weather = CampWeather.label() + " · 明日 " + CampWeather.forecastLabel() + " · " + comfort;

		if (!time.equals(lastTime)) {
			lastTime = time;
			timeText.text(time);
			timeText.maxWidth(Math.max(40, w - 20));
		}
		if (!weather.equals(lastWeather)) {
			lastWeather = weather;
			weatherText.text(weather);
			weatherText.maxWidth(Math.max(40, w - 20));
		}

		float textW = Math.max(timeText.width(), weatherText.width());
		float bw = Math.min(w - 8, textW + 12);
		float bh = 32;

		bar.visible = true;
		bar.size(bw, bh);
		bar.x = (w - bw) / 2f;
		bar.y = 4;

		timeText.setPos((w - timeText.width()) / 2f, 6);
		weatherText.setPos((w - weatherText.width()) / 2f, 20);
	}

	private void updateGlows() {
		float a = nightDarkness;
		if (a < 0.02f) {
			fireGlow.visible = false;
			tentGlow.visible = false;
			barnGlow.visible = false;
			smithGlow.visible = false;
			return;
		}

		float t = Game.elapsed;
		float fire = a * (0.62f + 0.12f * (float)Math.sin(t * 8.7f) + 0.06f * (float)Math.sin(t * 15.3f));
		placeGlow(fireGlow, cell(15, 11), 104f, fire);
		placeGlow(tentGlow, cell(10, 7), 42f, a * 0.42f);
		placeGlow(barnGlow, cell(22, 5), 48f, a * 0.36f);
		placeGlow(smithGlow, cell(25, 17), 40f, a * 0.34f);
	}

	private int cell(int x, int y) {
		return (y + CampLevel.OY) * CampLevel.W + (x + CampLevel.OX);
	}

	private void placeGlow(CampGlow glow, int cell, float worldSize, float alpha) {
		PointF p = DungeonTilemap.tileCenterToWorld(cell);
		float sx = (p.x - Camera.main.scroll.x) * Camera.main.zoom + Camera.main.x;
		float sy = (p.y - Camera.main.scroll.y) * Camera.main.zoom + Camera.main.y;
		float ux = (sx - PixelScene.uiCamera.x) / PixelScene.uiCamera.zoom;
		float uy = (sy - PixelScene.uiCamera.y) / PixelScene.uiCamera.zoom;

		float scale = (worldSize * Camera.main.zoom) / (128f * PixelScene.uiCamera.zoom);
		glow.scale.set(scale);
		glow.x = ux - glow.width() / 2f;
		glow.y = uy - glow.height() / 2f;
		glow.alpha(Math.max(0, Math.min(1, alpha)));
		glow.visible = alpha > 0.01f;
	}

	private void updateTint(float dt) {
		float hour = WorldTime.hour();

		float darkness;
		if (hour >= 20 || hour < 5) {
			darkness = 1f;
		} else if (hour < 7) {
			darkness = (7f - hour) / 2f;
		} else if (hour > 18) {
			darkness = (hour - 18f) / 2f;
		} else {
			darkness = 0f;
		}
		nightTint.alpha(0.55f * darkness);
		nightDarkness = darkness;

		float dawn = 0;
		if (hour >= 5 && hour <= 7) {
			dawn = 1f - Math.abs(hour - 6f);
		}
		dawnTint.alpha(0.13f * dawn);

		float dusk = 0;
		if (hour >= 18 && hour <= 20) {
			dusk = 1f - Math.abs(hour - 19f);
		}
		duskTint.alpha(0.16f * dusk);

		float overcast = 0;
		if (CampWeather.isOvercast()) overcast = 0.10f;
		if (CampWeather.isRain()) overcast = CampWeather.isStorm() ? 0.22f : 0.15f;
		if (CampWeather.isFog()) overcast = 0.12f;
		if (CampWeather.isSnow()) overcast = 0.05f;
		weatherTint.alpha(overcast);

		fogTint.alpha(CampWeather.isFog() ? 0.14f : 0);
		snowTint.alpha(CampWeather.isSnow() ? 0.15f : 0);

		if (flashTimer > 0) {
			flashTimer = Math.max(0, flashTimer - dt);
			flash.alpha(0.55f * (flashTimer / 0.35f));
		} else {
			flash.alpha(0);
		}
	}

	private void updateParticles(float dt, int w, int h) {
		boolean raining = CampWeather.isRain();
		int rainCount = raining ? (int) (RAIN_POOL * (CampWeather.isStorm() ? 1f : 0.75f)) : 0;
		for (int i = 0; i < rain.size(); i++) {
			Particle p = rain.get(i);
			if (i >= rainCount) {
				p.sprite.visible = false;
				continue;
			}
			if (!p.sprite.visible) {
				resetRain(p, w, h, true);
			}
			p.sprite.y += p.vy * dt;
			p.sprite.x += (p.vx + CampWeather.wind() * 0.45f) * dt;
			if (p.sprite.y > h + 4 || p.sprite.x < -8 || p.sprite.x > w + 8) {
				resetRain(p, w, h, false);
			}
		}

		boolean snowing = CampWeather.isSnow();
		int snowCount = snowing ? SNOW_POOL : 0;
		for (int i = 0; i < snow.size(); i++) {
			Particle p = snow.get(i);
			if (i >= snowCount) {
				p.sprite.visible = false;
				continue;
			}
			if (!p.sprite.visible) {
				resetSnow(p, w, h, true);
			}
			p.phase += dt * 2f;
			p.sprite.y += p.vy * dt;
			p.sprite.x += (Math.sin(p.phase) * 12f + CampWeather.wind() * 0.3f) * dt;
			if (p.sprite.y > h + 4 || p.sprite.x < -8 || p.sprite.x > w + 8) {
				resetSnow(p, w, h, false);
			}
		}

		boolean night = WorldTime.phase() == WorldTime.Phase.NIGHT;
		boolean clearish = CampWeather.isClear();
		boolean fireflyTime = night && clearish;
		for (int i = 0; i < fireflies.size(); i++) {
			Particle p = fireflies.get(i);
			if (!fireflyTime) {
				p.sprite.visible = false;
				continue;
			}
			float maxX = CampLevel.W * 16f;
			float maxY = CampLevel.H * 16f;
			if (!p.sprite.visible) {
				p.sprite.visible = true;
				p.wx = rf((4 + CampLevel.OX) * 16f, (28 + CampLevel.OX) * 16f);
				p.wy = rf((5 + CampLevel.OY) * 16f, (25 + CampLevel.OY) * 16f);
				p.phase = rf(6.28f);
				p.vx = rf(-5, 5);
				p.vy = rf(-4, 4);
			}
			p.phase += dt * 1.6f;
			p.wx += (p.vx + Math.sin(p.phase) * 6f) * dt;
			p.wy += (p.vy + Math.cos(p.phase * 0.7f) * 4f) * dt;
			if (p.wx < 0) p.wx += maxX;
			if (p.wx > maxX) p.wx -= maxX;
			if (p.wy < 0) p.wy += maxY;
			if (p.wy > maxY) p.wy -= maxY;

			// 贴图跟随世界坐标和相机缩放，缩地图时不会保持屏幕大小
			float sx = (p.wx - Camera.main.scroll.x) * Camera.main.zoom + Camera.main.x;
			float sy = (p.wy - Camera.main.scroll.y) * Camera.main.zoom + Camera.main.y;
			p.sprite.x = (sx - PixelScene.uiCamera.x) / PixelScene.uiCamera.zoom;
			p.sprite.y = (sy - PixelScene.uiCamera.y) / PixelScene.uiCamera.zoom;
			float zoom = Camera.main.zoom / PixelScene.uiCamera.zoom;
			p.sprite.scale.set(0.6f * zoom);
			p.sprite.alpha(0.35f + 0.55f * (float) Math.abs(Math.sin(p.phase)));
		}

		boolean leafTime = WorldTime.season() == WorldTime.Season.AUTUMN
				&& WorldTime.phase() != WorldTime.Phase.NIGHT
				&& clearish;
		int leafCount = leafTime ? LEAF_POOL : 0;
		for (int i = 0; i < leaves.size(); i++) {
			Particle p = leaves.get(i);
			if (i >= leafCount) {
				p.sprite.visible = false;
				continue;
			}
			if (!p.sprite.visible) {
				resetLeaf(p, w, h, true);
			}
			p.phase += dt * 3f;
			p.sprite.y += p.vy * dt;
			p.sprite.x += (p.vx + Math.sin(p.phase) * 10f) * dt;
			if (p.sprite.y > h + 4 || p.sprite.x < -8 || p.sprite.x > w + 8) {
				resetLeaf(p, w, h, false);
			}
		}
	}

	private void resetRain(Particle p, int w, int h, boolean anywhere) {
		p.sprite.visible = true;
		p.sprite.x = rf(0, w);
		p.sprite.y = anywhere ? rf(-h * 0.2f, h) : rf(-12, -2);
		p.vy = 230 + rf(150);
		p.vx = rf(-10, 10);
	}

	private void resetSnow(Particle p, int w, int h, boolean anywhere) {
		p.sprite.visible = true;
		p.sprite.x = rf(0, w);
		p.sprite.y = anywhere ? rf(-h * 0.2f, h) : rf(-12, -2);
		p.vy = 30 + rf(35);
		p.phase = rf(6.28f);
	}

	private void resetLeaf(Particle p, int w, int h, boolean anywhere) {
		p.sprite.visible = true;
		p.sprite.x = rf(0, w);
		p.sprite.y = anywhere ? rf(-h * 0.2f, h) : rf(-12, -2);
		p.vy = 18 + rf(22);
		p.vx = rf(4, 18);
		p.phase = rf(6.28f);
	}

	private void updateLightning(float dt) {
		if (!CampWeather.isStorm()) {
			return;
		}
		if (flashTimer <= 0 && rf() < dt * 0.10f) {
			flashTimer = 0.35f;
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING, 0.7f);
		}
	}
}

