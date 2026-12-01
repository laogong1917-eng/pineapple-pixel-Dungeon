package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Tilemap;

/** 区域荒野的地表 tilemap，用营地的室外素材覆盖地牢地板/墙体。 */
public class ExpeditionSurface extends CustomTilemap {

	public static final int ROOF = 40;

	public ExpeditionSurface() {
		texture = Assets.Environment.SURFACE_TILES;
	}

	@Override
	public Tilemap create() {
		Level level = Dungeon.level;
		if (level != null) {
			setRect(0, 0, level.width(), level.height());
		}
		try {
			TextureCache.get(texture).filter(Texture.NEAREST, Texture.NEAREST);
		} catch (Throwable ignored) {}
		Tilemap v = super.create();
		int[] data = new int[tileW * tileH];
		updateAll(data);
		v.map(data, tileW);
		return v;
	}

	@Override
	protected void updateAll(int[] data) {
		Level level = Dungeon.level;
		if (level == null) return;
		int w = level.width();
		for (int y = 0; y < tileH; y++) {
			for (int x = 0; x < tileW; x++) {
				int cell = (tileY + y) * w + (tileX + x);
				data[y * tileW + x] = tileFor(level, cell, x, y);
			}
		}
	}

	private int tileFor(Level level, int cell, int x, int y) {
		int t = level.map[cell];

		if (level.water[cell] || t == Terrain.WATER) return 6;
		if (t == ROOF) return 10;

		switch (t) {
			case Terrain.WALL:
			case Terrain.WALL_DECO:
			case Terrain.SECRET_DOOR:
				return 8;
			case Terrain.DOOR:
			case Terrain.OPEN_DOOR:
			case Terrain.LOCKED_DOOR:
			case Terrain.HERO_LKD_DR:
				return 11;
			case Terrain.BARRICADE:
				return 9;
			case Terrain.HIGH_GRASS:
				return 3;
			case Terrain.FURROWED_GRASS:
			case Terrain.EMPTY:
			case Terrain.EMPTY_SP:
			case Terrain.EMPTY_DECO:
			case Terrain.EMBERS:
				return 4;
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
			case Terrain.EXIT:
			case Terrain.LOCKED_EXIT:
			case Terrain.UNLOCKED_EXIT:
				return 5;
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return 12;
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return 13;
			default:
				int h = (x * 7 + y * 13) % 7;
				if (h == 0) return 14;
				return h % 3;
		}
	}

	@Override
	public String name(int tileX, int tileY) {
		Level level = Dungeon.level;
		if (level == null) return "荒野";
		int cell = (this.tileY + tileY) * level.width() + this.tileX + tileX;
		int t = level.map[cell];
		if (level.water[cell] || t == Terrain.WATER) return "水面";
		if (t == Terrain.WALL || t == Terrain.WALL_DECO) return "石墙";
		if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR) return "门";
		if (t == ROOF) return "屋顶";
		if (t == Terrain.HIGH_GRASS) return "高草";
		if (t == Terrain.EMPTY || t == Terrain.EMPTY_SP) return "土地";
		return "草地";
	}

	@Override
	public String desc(int tileX, int tileY) {
		return "";
	}
}
