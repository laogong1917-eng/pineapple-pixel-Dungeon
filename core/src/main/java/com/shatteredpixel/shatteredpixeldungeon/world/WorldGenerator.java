package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/**
 * 纯函数世界生成器：seed + 世界坐标决定一切，不保留跨区块状态。
 *
 * 地形由多层连续噪声场叠加得到：
 *   海拔 elevation、湿度 moisture、温度 temperature、森林 forest、崎岖度 roughness。
 * 结构（池塘、岩丘、树林、空地）按固定大小的 region 单独布置在地形之上，
 * 和 MC 的“地形噪声 + 结构”一个思路；未加载区域也能用同样公式推出来。
 */
public final class WorldGenerator {

	public static final float SEA = 0.46f;
	public static final int REGION = 64;

	//结构类型
	public static final int STRUCT_NONE = 0;
	public static final int STRUCT_POND = 1;
	public static final int STRUCT_ROCK = 2;
	public static final int STRUCT_GROVE = 3;
	public static final int STRUCT_CLEARING = 4;

	private static final long S_WARP_X = 0x21E45L;
	private static final long S_WARP_Y = 0x77AA1L;
	private static final long S_ELEV   = 0x0E0C3L;
	private static final long S_MOIST  = 0x0BE7L;
	private static final long S_TEMP   = 0x4F1BBL;
	private static final long S_FOREST = 0x3F0E57L;
	private static final long S_ROUGH  = 0x2B0A11L;
	private static final long S_STRUCT = 0xA5A5A5A5L;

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
		float rough = noise.fbm01(S_ROUGH, wx2 / 52f, wy2 / 52f, 3);

		//结构层：先判断这块地是否被池塘/岩丘覆盖
		int st = structureTerrain(wx, wy);
		if (st == Terrain.WATER) return Terrain.WATER;
		if (st == Terrain.EMPTY_SP) return Terrain.EMPTY_SP;
		if (st == Terrain.WALL) return Terrain.WALL;

		if (elev < SEA - 0.035f) return Terrain.DEEP_WATER;
		if (elev < SEA) return Terrain.WATER;
		if (elev < SEA + 0.018f) return Terrain.EMPTY_SP;

		//高地用连续崎岖度决定，而不是逐格哈希
		if (elev > 0.70f + rough * 0.05f) return Terrain.WALL;

		float moist = noise.fbm01(S_MOIST, wx2 / 120f, wy2 / 120f, 4);
		float temp = noise.fbm01(S_TEMP, wx2 / 260f, wy2 / 260f, 3);

		if (moist < 0.36f && temp > 0.50f) return Terrain.EMPTY;
		if (moist > 0.66f && temp > 0.35f) return Terrain.HIGH_GRASS;
		return Terrain.GRASS;
	}

	/**
	 * 森林密度 0..1：由连续森林场 + 树林/空地结构调制。
	 * 树层用这个密度决定是否长树，所以森林是成片、可预测的。
	 */
	public float treeDensity(int wx, int wy) {
		float forest = noise.fbm01(S_FOREST, wx / 90f, wy / 90f, 4);
		float d = smooth(0.54f, 0.78f, forest) * 0.045f + 0.006f;
		int rx = Math.floorDiv(wx, REGION), ry = Math.floorDiv(wy, REGION);
		for (int oy = -1; oy <= 1; oy++) {
			for (int ox = -1; ox <= 1; ox++) {
				int cx = rx + ox, cy = ry + oy;
				int type = structureType(cx, cy);
				if (type == STRUCT_NONE) continue;
				float dist = (float) Math.sqrt(dist2(wx, wy, cx, cy));
				float radius = structRadius(cx, cy);
				if (type == STRUCT_GROVE && dist < radius) {
					d += 0.030f * (1f - dist / radius);
				} else if (type == STRUCT_CLEARING && dist < radius) {
					d *= 0.12f;
				}
			}
		}
		return Math.min(0.09f, d);
	}

	/** 结构覆盖的地形：池塘中心水、边圈沙；岩丘是石墙；其余返回 -1 不覆盖。 */
	private int structureTerrain(int wx, int wy) {
		int rx = Math.floorDiv(wx, REGION), ry = Math.floorDiv(wy, REGION);
		for (int oy = -1; oy <= 1; oy++) {
			for (int ox = -1; ox <= 1; ox++) {
				int cx = rx + ox, cy = ry + oy;
				int type = structureType(cx, cy);
				if (type != STRUCT_POND && type != STRUCT_ROCK) continue;
				float dist = (float) Math.sqrt(dist2(wx, wy, cx, cy));
				float r = structRadius(cx, cy);
				if (type == STRUCT_POND) {
					if (dist < r) return Terrain.WATER;
					if (dist < r + 1.4f) return Terrain.EMPTY_SP;
				} else if (type == STRUCT_ROCK) {
					if (dist < r) return Terrain.WALL;
				}
			}
		}
		return -1;
	}

	private double dist2(int wx, int wy, int rx, int ry) {
		long h = structHash(rx, ry);
		int cx = rx * REGION + 8 + (int) ((h >>> 8) & (REGION - 16));
		int cy = ry * REGION + 8 + (int) ((h >>> 24) & (REGION - 16));
		double dx = wx - cx, dy = wy - cy;
		return dx * dx + dy * dy;
	}

	private float structRadius(int rx, int ry) {
		long h = structHash(rx, ry);
		return 4f + ((h >>> 40) & 15);
	}

	private long structHash(int rx, int ry) {
		return WorldNoise.mix(seed ^ S_STRUCT
				^ (rx * 0x9E3779B97F4A7C15L) ^ (ry * 0xC2B2AE3D27D4EB4FL));
	}

	private int structureType(int rx, int ry) {
		long h = structHash(rx, ry);
		int r = (int) (h & 0xFF);
		if (r < 12) return STRUCT_POND;
		if (r < 24) return STRUCT_ROCK;
		if (r < 52) return STRUCT_GROVE;
		if (r < 62) return STRUCT_CLEARING;
		return STRUCT_NONE;
	}

	private static float smooth(float a, float b, float t) {
		float x = (t - a) / (b - a);
		x = Math.max(0f, Math.min(1f, x));
		return x * x * (3 - 2 * x);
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

	/** 这个 region 是否有结构，供调试/小地图使用。 */
	public boolean hasStructure(int rx, int ry) {
		return structureType(rx, ry) != STRUCT_NONE;
	}

	public int structureTypeAt(int rx, int ry) {
		return structureType(rx, ry);
	}

	public int structureCenterX(int rx, int ry) {
		long h = structHash(rx, ry);
		return rx * REGION + 8 + (int) ((h >>> 8) & (REGION - 16));
	}

	public int structureCenterY(int rx, int ry) {
		long h = structHash(rx, ry);
		return ry * REGION + 8 + (int) ((h >>> 24) & (REGION - 16));
	}

	public float structureRadius(int rx, int ry) {
		return structRadius(rx, ry);
	}
}
