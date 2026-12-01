package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.TextureFilm;

/**
 * 真正的视口流式渲染：每帧按相机位置从世界生成器取视野内的格子。
 * 不依赖 128×128 的逻辑窗口，所以不会在窗口边缘突然换出一大块区块。
 */
public class WorldViewTilemap extends Tilemap {

	//视野外多留一圈，防止相机平滑时露出空边
	public static final int VIEW_W = 64, VIEW_H = 48;

	private final WorldGenerator gen;
	private final ChunkCache cache;
	private final long seed;
	private final int[] data = new int[VIEW_W * VIEW_H];

	private int lastWorldX = Integer.MIN_VALUE, lastWorldY = Integer.MIN_VALUE;

	public WorldViewTilemap(long seed) {
		super(Assets.Environment.WORLD_TILES,
				new TextureFilm(Assets.Environment.WORLD_TILES, 16, 16));
		this.seed = seed;
		gen = new WorldGenerator(seed);
		cache = new ChunkCache(gen, 48);
		map(data, VIEW_W);
	}

	/** 由渲染线程每帧调用：跟随相机，只重填跨过格子边界时变化的那部分。 */
	public void follow(WorldWindowLevel level, com.watabou.noosa.Camera cam) {
		int centerX = (int) Math.floor((cam.scroll.x + cam.width / 2f) / 16f);
		int centerY = (int) Math.floor((cam.scroll.y + cam.height / 2f) / 16f);
		int left = centerX - VIEW_W / 2;
		int top = centerY - VIEW_H / 2;

		x = left * 16;
		y = top * 16;

		int worldLeft = level.visualWorldX() + left;
		int worldTop = level.visualWorldY() + top;
		if (worldLeft == lastWorldX && worldTop == lastWorldY) return;
		lastWorldX = worldLeft;
		lastWorldY = worldTop;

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
				if (r < 6) return 12;                        // 灌木
				if (r < 9) return 13;                        // 石头
				if (r < 14) return 14;                       // 高草
				if (r < 20) return (h & 1) == 0 ? 3 : 15;    // 花
				return (int) Math.floorMod(h, 3);            // 草地三种底色
			default:
				return 0;
		}
	}
}
