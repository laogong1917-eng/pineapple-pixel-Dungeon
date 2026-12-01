package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/** 纯函数世界生成器：seed + 世界坐标决定一切，不保留跨区块状态。 */
public final class WorldGenerator {

	public static final float SEA = 0.46f;
	public static final int REGION_CHUNKS = 16;

	private static final long S_WARP_X = 0x21E45L;
	private static final long S_WARP_Y = 0x77AA1L;
	private static final long S_ELEV   = 0x0E0C3L;
	private static final long S_MOIST  = 0x0BE7L;
	private static final long S_TEMP   = 0x4F1BBL;
	private static final long S_DETAIL = 0x7C377E12L;

	private final long seed;
	private final WorldNoise noise;

	public WorldGenerator(long seed) {
		this.seed = seed;
		this.noise = new WorldNoise(seed);
	}

	public long seed() {
		return seed;
	}

	public int terrainAt(int wx, int wy) {
		float wx2 = wx + noise.noise(S_WARP_X, wx / 140f, wy / 140f) * 26f;
		float wy2 = wy + noise.noise(S_WARP_Y, wx / 140f, wy / 140f) * 26f;

		float elev = noise.fbm01(S_ELEV, wx2 / 190f, wy2 / 190f, 6);
		elev += noise.fbm01(S_ELEV ^ 0x51ED270BL, wx2 / 38f, wy2 / 38f, 3) * 0.08f;

		if (elev < SEA) return Terrain.WATER;
		//沙滩收窄：只在海平面以上一点点，避免大片纯沙地
		if (elev < SEA + 0.012f) return Terrain.EMPTY_SP;

		float moist = noise.fbm01(S_MOIST, wx2 / 120f, wy2 / 120f, 4);
		float temp = noise.fbm01(S_TEMP, wx2 / 260f, wy2 / 260f, 3);

		long h = WorldNoise.mix(seed ^ S_DETAIL ^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
		if (elev > 0.72f && (h & 7) < 3) return Terrain.WALL;
		//干燥、温暖的地方露出土地，打断整片绿色
		if (moist < 0.40f && temp > 0.48f && (h & 7) == 0) return Terrain.EMPTY;
		if (moist > 0.62f && temp > 0.35f && (h & 3) == 0) return Terrain.HIGH_GRASS;
		return Terrain.GRASS;
	}

	public int decorAt(int wx, int wy) {
		if (terrainAt(wx, wy) != Terrain.GRASS) return -1;
		return decorFor(wx, wy);
	}

	/** 只算装饰，不再重复算地形噪声。 */
	public int decorFor(int wx, int wy) {
		long h = WorldNoise.mix(seed ^ 0x5EED5EEDL ^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
		int r = (int) (h & 0xFF);
		return r < 34 ? 4 : r < 42 ? 5 : -1;
	}

	public Chunk generate(int cx, int cy) {
		Chunk chunk = new Chunk(cx, cy);
		int ox = cx * Chunk.SIZE, oy = cy * Chunk.SIZE;
		for (int y = 0; y < Chunk.SIZE; y++) {
			for (int x = 0; x < Chunk.SIZE; x++) {
				chunk.terrain[y * Chunk.SIZE + x] = terrainAt(ox + x, oy + y);
			}
		}
		return chunk;
	}

	/** 一个 region 是否有大结构，位置由 region 哈希决定，跨区块一致。 */
	public boolean hasStructure(int rx, int ry) {
		long h = WorldNoise.mix(seed ^ 0xA5A5A5A5L ^ (rx * 0x9E3779B97F4A7C15L) ^ (ry * 0xC2B2AE3D27D4EB4FL));
		return (h & 0xFF) < 18;
	}
}
