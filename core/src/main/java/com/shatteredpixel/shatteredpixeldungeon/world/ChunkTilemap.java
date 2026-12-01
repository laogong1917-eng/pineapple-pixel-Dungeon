package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

/** 世界坐标 tilemap：以相机中心取区块，只提交视口内的 tile。 */
public class ChunkTilemap extends Tilemap {

	public static final int VIEW_W = 64, VIEW_H = 48;
	private final WorldGenerator gen;
	private final ChunkCache cache;
	private final int[] data = new int[VIEW_W * VIEW_H];

	public ChunkTilemap(long seed) {
		super(Assets.Environment.TILES_CITY, new TextureFilm(Assets.Environment.TILES_CITY, 16, 16));
		gen = new WorldGenerator(seed);
		cache = new ChunkCache(gen, 25);
	}

	public void updateWorld(int centerX, int centerY) {
		int ccx = Math.floorDiv(centerX, Chunk.SIZE);
		int ccy = Math.floorDiv(centerY, Chunk.SIZE);
		for (int y = 0; y < VIEW_H; y++) {
			for (int x = 0; x < VIEW_W; x++) {
				int wx = centerX + x - VIEW_W / 2;
				int wy = centerY + y - VIEW_H / 2;
				int cx = Math.floorDiv(wx, Chunk.SIZE), cy = Math.floorDiv(wy, Chunk.SIZE);
				int idx = 3;
				if (Math.abs(cx - ccx) <= 2 && Math.abs(cy - ccy) <= 2) {
					Chunk c = cache.get(cx, cy);
					int t = c.get(Math.floorMod(wx, Chunk.SIZE), Math.floorMod(wy, Chunk.SIZE));
					idx = DungeonTileSheet.directVisuals.get(t, 0);
				}
				data[y * VIEW_W + x] = idx;
			}
		}
		map(data, VIEW_W);
		cache.keepOnly(ccx, ccy, 2, null);
	}
}
