package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.TextureFilm;

/**
 * 视口流式地形。视野比屏幕大一圈（80×56），只有相机离开上次取景中心
 * 8 格以上、或世界窗口平移时才重填；普通移动/拖镜头只移动相机，不重算区块。
 */
public class WorldViewTilemap extends Tilemap {
	public static final int VIEW_W = 128, VIEW_H = 80;
	private static final int REFILL_STEP = 8;

	private final WorldGenerator gen;
	private final ChunkCache cache;
	private final long seed;
	private final int[] data = new int[VIEW_W * VIEW_H];

	private int lastCenterX = Integer.MIN_VALUE, lastCenterY = Integer.MIN_VALUE;
	private int lastVisualX = Integer.MIN_VALUE, lastVisualY = Integer.MIN_VALUE;

	public WorldViewTilemap(long seed) {
		super(Assets.Environment.WORLD_TILES,
				new TextureFilm(Assets.Environment.WORLD_TILES, 16, 16));
		this.seed = seed;
		gen = new WorldGenerator(seed);
		cache = new ChunkCache(gen, 48);
		map(data, VIEW_W);
	}

	public void follow(WorldWindowLevel level, com.watabou.noosa.Camera cam) {
		int centerX = (int) Math.floor((cam.scroll.x + cam.width / 2f) / 16f);
		int centerY = (int) Math.floor((cam.scroll.y + cam.height / 2f) / 16f);

		boolean originChanged = level.visualWorldX() != lastVisualX || level.visualWorldY() != lastVisualY;
		if (!originChanged && lastCenterX != Integer.MIN_VALUE
				&& Math.abs(centerX - lastCenterX) < REFILL_STEP
				&& Math.abs(centerY - lastCenterY) < REFILL_STEP) {
			return;
		}

		lastCenterX = centerX;
		lastCenterY = centerY;
		lastVisualX = level.visualWorldX();
		lastVisualY = level.visualWorldY();

		int left = centerX - VIEW_W / 2;
		int top = centerY - VIEW_H / 2;
		x = left * 16;
		y = top * 16;

		int worldLeft = level.visualWorldX() + left;
		int worldTop = level.visualWorldY() + top;
		for (int iy = 0; iy < VIEW_H; iy++) {
			int wy = worldTop + iy;
			for (int ix = 0; ix < VIEW_W; ix++) {
				int wx = worldLeft + ix;
				Chunk chunk = cache.get(Math.floorDiv(wx, Chunk.SIZE), Math.floorDiv(wy, Chunk.SIZE));
				int t = chunk.get(Math.floorMod(wx, Chunk.SIZE), Math.floorMod(wy, Chunk.SIZE));
				data[iy * VIEW_W + ix] = visualOf(t, wx, wy);
			}
		}
		map(data, VIEW_W);
	}

	private int visualOf(int t, int wx, int wy) {
		long h = WorldNoise.mix(seed ^ 0x5EED5EEDL
				^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
		switch (t) {
			case Terrain.WATER:
				return 7;
			case Terrain.DEEP_WATER:
				return 8;
			case Terrain.WALL:
			case Terrain.WALL_DECO:
			case Terrain.CHASM:
				return 9;
			case Terrain.EMPTY:
			case Terrain.EMPTY_DECO:
				return (h & 1) == 0 ? 5 : 6;
			case Terrain.EMPTY_SP:
				return 4;
			case Terrain.GRASS:
			case Terrain.HIGH_GRASS:
			case Terrain.FURROWED_GRASS:
				int r = (int) ((h >>> 8) & 0xFF);
				if (r < 6) return 12;
				if (r < 9) return 13;
				if (r < 14) return 14;
				if (r < 20) return (h & 1) == 0 ? 3 : 15;
				return 0;
			default:
				return 0;
		}
	}
}
