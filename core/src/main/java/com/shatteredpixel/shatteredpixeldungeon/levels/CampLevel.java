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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBed;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampWell;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampWatchtower;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampGarden;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBoard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampKeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampMerchant;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampNPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampScout;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampSmith;
import com.shatteredpixel.shatteredpixeldungeon.camp.CampHorse;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.camp.CampWeather;
import com.shatteredpixel.shatteredpixeldungeon.camp.Expedition;
import com.shatteredpixel.shatteredpixeldungeon.camp.WorldTime;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndWorldMap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * 玩家的初始营地。
 *
 * 地形本身全是普通地面，整张营地场景（草地、土路、森林、帐篷、谷仓、汽车、
 * 篝火、木箱等）画在 CampScene 这张 customTiles 里。障碍物不写成墙，而是在
 * createItems 里直接改 passable/solid/losBlocking，这样地图边缘不会出现
 * 一堵难看的石头墙，而是被树线自然收住。
 */
public class CampLevel extends Level {

	public static final int W = 61;
	public static final int H = 49;
	public static final int OX = 8, OY = 8;
	private final boolean[] lakeShallow = new boolean[W * H];
	private final boolean[] lakeDeep = new boolean[W * H];
	private final byte[] lakeDepth = new byte[W * H];

	private static final int ENTRANCE_X = 13 + OX, ENTRANCE_Y = 13 + OY;
	private static final int GATE_X     = 16 + OX, GATE_Y     = 21 + OY;

	private static final int FIRE_X = 15 + OX, FIRE_Y = 11 + OY;

	private static final int KEEPER_X = 22 + OX, KEEPER_Y = 7 + OY;
	private static final int SCOUT_X  = 9 + OX,  SCOUT_Y  = 15 + OY;
	private static final int SMITH_X  = 25 + OX, SMITH_Y  = 19 + OY;


	{
		color1 = 0x4b6636;
		color2 = 0x6a8a3e;
		viewDistance = 40;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.THEME_1, true);
	}

	@Override
	protected boolean build() {
		setSize(W, H);
		Arrays.fill(map, Terrain.EMPTY);

		int entrance = ENTRANCE_Y * W + ENTRANCE_X;
		transitions.add(new LevelTransition(this, entrance,
				LevelTransition.Type.REGULAR_ENTRANCE, 0, Expedition.CAMP_BRANCH,
				LevelTransition.Type.REGULAR_ENTRANCE));

		int gate = GATE_Y * W + GATE_X;
		transitions.add(new LevelTransition(this, gate,
				LevelTransition.Type.REGULAR_EXIT, 0, Expedition.CAMP_BRANCH,
				LevelTransition.Type.REGULAR_ENTRANCE));

		customTiles.add(new CampScene());
		return true;
	}

	@Override
	protected void createMobs() {
		//Level.reset() 也会调用 createMobs()，这里避免重复生成居民
		if (!hasMob(CampKeeper.class)) {
			CampKeeper keeper = new CampKeeper();
			keeper.pos = KEEPER_Y * W + KEEPER_X;
			keeper.stash.add(new Food());
			keeper.stash.add(new Food());
			mobs.add(keeper);
		}

		if (!hasMob(CampScout.class)) {
			CampScout scout = new CampScout();
			scout.pos = SCOUT_Y * W + SCOUT_X;
			mobs.add(scout);
		}

		if (!hasMob(CampSmith.class)) {
			CampSmith smith = new CampSmith();
			smith.pos = SMITH_Y * W + SMITH_X;
			mobs.add(smith);
		}

		if (!hasMob(CampMerchant.class)) {
			CampMerchant merchant = new CampMerchant();
			merchant.pos = cell(11, 12);
			mobs.add(merchant);
		}
		if (!hasMob(CampWell.class)) {
			CampWell well = new CampWell();
			well.pos = cell(4, 5);
			mobs.add(well);
		}
		if (!hasMob(CampGarden.class)) {
			CampGarden garden = new CampGarden();
			garden.pos = cell(9, 18);
			mobs.add(garden);
		}
		if (!hasMob(CampWatchtower.class)) {
			CampWatchtower tower = new CampWatchtower();
			tower.pos = cell(26, 6);
			mobs.add(tower);
		}
		if (!hasMob(CampBoard.class)) {
			CampBoard board = new CampBoard();
			board.pos = cell(12, 8);
			mobs.add(board);
		}

		if (!hasMob(CampBed.class)) {
			CampBed bed = new CampBed();
			bed.pos = cell(10, 9);
			mobs.add(bed);
		}
		configureNpcPosts();
	}

	private boolean nearShelter() {
		if (Dungeon.hero == null) return true;
		int x = Dungeon.hero.pos % W;
		int y = Dungeon.hero.pos / W;
		boolean fire = Math.abs(x - (15 + OX)) <= 3 && Math.abs(y - (11 + OY)) <= 3;
		boolean tent = x >= 9 + OX - 1 && x <= 11 + OX + 1
				&& y >= 6 + OY - 1 && y <= 9 + OY;
		return fire || tent;
	}

	public String comfortLabel() {
		if (nearShelter()) return "温暖";
		boolean wet = CampWeather.isRain() || CampWeather.isStorm();
		boolean cold = CampWeather.isSnow()
				|| WorldTime.phase() == WorldTime.Phase.NIGHT
				|| WorldTime.phase() == WorldTime.Phase.DUSK;
		if (wet && cold) return "湿冷";
		if (wet) return "潮湿";
		if (cold) return "寒冷";
		return "舒适";
	}

	public void updateComfort() {
		if (Dungeon.hero == null) return;
		if (nearShelter()) {
			Buff.detach(Dungeon.hero, Chill.class);
		} else if (CampWeather.isSnow()
				|| (CampWeather.isRain() && (WorldTime.phase() == WorldTime.Phase.NIGHT
						|| WorldTime.phase() == WorldTime.Phase.DUSK))
				|| WorldTime.phase() == WorldTime.Phase.NIGHT) {
			Buff.affect(Dungeon.hero, Chill.class, 5f);
		}
	}

	public void updateNpcSchedule() {
		for (Mob m : mobs) {
			if (m instanceof CampNPC) {
				((CampNPC) m).updateSchedule();
			}
		}
	}
	private void configureNpcPosts() {
		for (Mob m : mobs) {
			if (m instanceof CampKeeper) {
				((CampNPC) m).setPosts(cell(22, 7), cell(22, 7));
			} else if (m instanceof CampScout) {
				((CampNPC) m).setPosts(cell(9, 15), cell(14, 14));
			} else if (m instanceof CampSmith) {
				((CampNPC) m).setPosts(cell(25, 19), cell(24, 19));
			}
		}
	}

	private int cell(int x, int y) {
		return (y + OY) * W + (x + OX);
	}

	private boolean hasMob(Class<?> cls) {
		for (Mob m : mobs) {
			if (cls.isInstance(m)) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void createItems() {
		applyCollisions();

		//营地不需要探索，整张地图一开始就可见
		for (int i = 0; i < length(); i++) {
			visited[i] = true;
			mapped[i] = true;
		}
	}

	/**
	 * 把场景图里的建筑/树木/车辆变成真正的障碍和视线遮挡。
	 * 坐标和 camp_scene.png 里的画面对应。
	 */
	private void applyCollisions() {
		//外围森林：不再画墙，直接用树线挡住
		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				if (x < OX + 3 || x >= OX + 30 || y < OY + 3 || y >= OY + 22) {
					block(x, y, true);
				}
			}
		}

		//玩家帐篷、铁匠帐篷、谷仓、汽车、篝火
		blockRect(9 + OX, 6 + OY, 3, 3, true);    // 玩家帐篷
		blockRect(24 + OX, 16 + OY, 3, 3, true);  // 铁匠帐篷
		blockRect(21 + OX, 4 + OY, 3, 3, true);   // 谷仓（仓库）
		blockRect(5 + OX, 13 + OY, 4, 2, true);   // 马车
		blockRect(15 + OX, 11 + OY, 2, 2, false); // 篝火（挡路但不完全挡视线）
		blockRect(4 + OX, 5 + OY, 2, 2, true);     // 水井
		blockRect(4 + OX, 17 + OY, 5, 3, true);    // 菜地
		blockRect(9 + OX, 18 + OY, 1, 1, true);    // 菜地木牌
		blockRect(26 + OX, 6 + OY, 2, 3, true);    // 瞭望塔
		blockRect(12 + OX, 8 + OY, 2, 2, true);    // 营地升级板

		//南门门柱，中间留一格给玩家踩上去
		block(15 + OX, 20 + OY, true);
		block(17 + OX, 20 + OY, true);
		block(15 + OX, 21 + OY, true);
		block(17 + OX, 21 + OY, true);

		//木箱/木桶/麻袋
		block(19 + OX, 7 + OY, false);
		block(20 + OX, 7 + OY, false);
		block(20 + OX, 8 + OY, false);
		block(18 + OX, 8 + OY, false);
		block(21 + OX, 8 + OY, false);
		block(22 + OX, 19 + OY, false);
		block(23 + OX, 19 + OY, false);
		block(23 + OX, 18 + OY, false);
		block(5 + OX, 15 + OY, false);
		block(5 + OX, 16 + OY, false);
		buildBigLake();
	}

	public static int waterDepth(int cell) {
		return Dungeon.level instanceof CampLevel
				? ((CampLevel) Dungeon.level).lakeDepth[cell] : 0;
	}

	public static boolean isShallowWater(int cell) {
		return Dungeon.level instanceof CampLevel
				&& ((CampLevel) Dungeon.level).lakeShallow[cell];
	}

	public static boolean isDeepWater(int cell) {
		return Dungeon.level instanceof CampLevel
				&& ((CampLevel) Dungeon.level).lakeDeep[cell];
	}

	private void buildBigLake() {
		com.badlogic.gdx.graphics.Pixmap pm = new com.badlogic.gdx.graphics.Pixmap(
				com.badlogic.gdx.Gdx.files.internal(Assets.Environment.CAMP_LAKE_MASK));
		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				int p = pm.getPixel(x, y);
				boolean wet = ((p >>> 24) & 0xff) > 127;
				boolean shallow = ((p >>> 16) & 0xff) > 127;
				if (!wet) continue;
				int cell = y * W + x;
				map[cell] = Terrain.WATER;
				water[cell] = true;
				lakeShallow[cell] = shallow;
				lakeDeep[cell] = !shallow;
				lakeDepth[cell] = (byte)(shallow ? 0 : 1);
				passable[cell] = shallow;
				solid[cell] = !shallow;
				openSpace[cell] = shallow;
				losBlocking[cell] = !shallow;
			}
		}
		pm.dispose();
	}
	private void blockRect(int x, int y, int w, int h, boolean los) {
		for (int yy = y; yy < y + h; yy++) {
			for (int xx = x; xx < x + w; xx++) {
				block(xx, yy, los);
			}
		}
	}

	private void block(int x, int y, boolean los) {
		if (x < 0 || x >= W || y < 0 || y >= H) {
			return;
		}
		int cell = y * W + x;
		passable[cell] = false;
		solid[cell] = true;
		openSpace[cell] = false;
		if (los) {
			losBlocking[cell] = true;
		}
	}

	@Override
	public void updateFieldOfView(Char c, boolean[] fieldOfView) {
		//营地是安全区，整张图直接全亮，避免边缘出现一块块的战争迷雾
		Arrays.fill(fieldOfView, true);
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int mobLimit() {
		return 0;
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		//旧版营地存档是 21x15 的，尺寸不同时不要套新布局的碰撞
		if (width() == W && height() == H) {
			applyCollisions();
			configureNpcPosts();
			updateNpcSchedule();
		}
		for (int i = 0; i < length(); i++) {
			visited[i] = true;
			mapped[i] = true;
		}
	}

	@Override
	public Group addVisuals() {
		Group visuals = super.addVisuals();

		if (width() != W || height() != H) {
			return visuals;
		}


		//会随风摆动的树层，画在地面之上、角色之下
		visuals.add(new com.shatteredpixel.shatteredpixeldungeon.camp.CampTrees());
		visuals.add(new com.shatteredpixel.shatteredpixeldungeon.camp.CampCritters());
		visuals.add(new com.shatteredpixel.shatteredpixeldungeon.camp.CampLaundry());
		CampHorse horse = new CampHorse();
		horse.x = (5 + OX) * 16 + 34;
		horse.y = (13 + OY) * 16 + 7;
		visuals.add(horse);
		PointF fire = DungeonTilemap.tileToWorld(FIRE_Y * W + FIRE_X);

		MovieClip campfire = new MovieClip(Assets.Environment.CAMP_FIRE);
		TextureFilm film = new TextureFilm(Assets.Environment.CAMP_FIRE, 64, 64);
		MovieClip.Animation anim = new MovieClip.Animation(12, true);
		Object[] frames = new Object[30];
		for (int i = 0; i < frames.length; i++) {
			frames[i] = i;
		}
		anim.frames(film, frames);
		campfire.play(anim);
		campfire.scale.set(0.6f);
		campfire.x = fire.x - 2;
		campfire.y = fire.y - 6;
		visuals.add(campfire);
		visuals.add(new com.shatteredpixel.shatteredpixeldungeon.camp.CampLightLayer());

		return visuals;
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (Dungeon.hero != null && Expedition.inCamp()) {
						GameScene.show(new WndWorldMap());
					}
				}
			});
		}
		//营地内不执行任何真正的关卡切换
		return false;
	}
}
