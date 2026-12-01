package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

/** 静态图集区块视口：不再每帧上传 Pixmap，只更新 tile data。 */
public class ChunkView extends Tilemap {

	public static final int VIEW_W = 64, VIEW_H = 48;

	private final WorldGenerator gen;
	private final ChunkCache cache;
	private final int[] data = new int[VIEW_W * VIEW_H];
	private int centerTileX, centerTileY;

	public ChunkView(long seed) {
		super(Assets.Environment.CHUNK_TILES, new TextureFilm(Assets.Environment.CHUNK_TILES, 16, 16));
		gen = new WorldGenerator(seed);
		cache = new ChunkCache(gen, 25);
		render();
	}

	public void setCenter(int x, int y) {
		centerTileX = x;
		centerTileY = y;
		render();
	}

	public void render() {
		int ccx = Math.floorDiv(centerTileX, Chunk.SIZE);
		int ccy = Math.floorDiv(centerTileY, Chunk.SIZE);
		for (int y = 0; y < VIEW_H; y++) {
			for (int x = 0; x < VIEW_W; x++) {
				int wx = centerTileX + x - VIEW_W / 2;
				int wy = centerTileY + y - VIEW_H / 2;
				int cx = Math.floorDiv(wx, Chunk.SIZE), cy = Math.floorDiv(wy, Chunk.SIZE);
				int idx;
				if (Math.abs(cx - ccx) > 2 || Math.abs(cy - ccy) > 2) {
					idx = 3; // unused dark; outside will be covered by fog
				} else {
					Chunk c = cache.get(cx, cy);
					int t = c.get(Math.floorMod(wx, Chunk.SIZE), Math.floorMod(wy, Chunk.SIZE));
					idx = t == Terrain.WATER ? 1 : t == Terrain.WALL ? 3 : t == Terrain.EMPTY_SP ? 2 : 0;
					if (idx == 0) {
						int d = gen.decorAt(wx, wy);
						if (d >= 0) idx = d;
					}
				}
				data[y * VIEW_W + x] = idx;
			}
		}
		map(data, VIEW_W);
		cache.keepOnly(ccx, ccy, 2, null);
	}
}
