package com.shatteredpixel.shatteredpixeldungeon.world;

/** 玩家附近的固定窗口：只有这一小块进入 Level/渲染，移动时从区块缓存重组。 */
public final class WorldWindow {

	public static final int SIZE = 64;

	private final WorldGenerator generator;
	private final ChunkCache cache;
	private int originChunkX, originChunkY;
	private final int[] tiles = new int[SIZE * SIZE];

	public WorldWindow(WorldGenerator generator, ChunkCache cache) {
		this.generator = generator;
		this.cache = cache;
	}

	public int originX() { return originChunkX * Chunk.SIZE; }
	public int originY() { return originChunkY * Chunk.SIZE; }
	public int tileAt(int wx, int wy) {
		int lx = wx - originX(), ly = wy - originY();
		if (lx < 0 || ly < 0 || lx >= SIZE || ly >= SIZE) return generator.terrainAt(wx, wy);
		return tiles[ly * SIZE + lx];
	}

	/** 以世界像素坐标为中心重组窗口；只有窗口覆盖的区块会被加载。 */
	public void centerOn(int worldX, int worldY) {
		int cx = Math.floorDiv(worldX, Chunk.SIZE) - SIZE / Chunk.SIZE / 2;
		int cy = Math.floorDiv(worldY, Chunk.SIZE) - SIZE / Chunk.SIZE / 2;
		if (cx == originChunkX && cy == originChunkY) return;
		originChunkX = cx;
		originChunkY = cy;

		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				int wx = originX() + x, wy = originY() + y;
				Chunk c = cache.get(Math.floorDiv(wx, Chunk.SIZE), Math.floorDiv(wy, Chunk.SIZE));
				tiles[y * SIZE + x] = c.get(Math.floorMod(wx, Chunk.SIZE), Math.floorMod(wy, Chunk.SIZE));
			}
		}
		cache.keepOnly(originChunkX + SIZE / Chunk.SIZE / 2,
				originChunkY + SIZE / Chunk.SIZE / 2, 2, null);
	}

	public int[] tiles() {
		return tiles;
	}
}
