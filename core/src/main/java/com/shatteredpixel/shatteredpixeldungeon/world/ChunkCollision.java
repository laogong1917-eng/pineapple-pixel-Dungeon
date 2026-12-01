package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/** 世界坐标碰撞查询：不依赖 Level 数组。 */
public class ChunkCollision {
	private final WorldGenerator generator;

	public ChunkCollision(long seed) {
		generator = new WorldGenerator(seed);
	}

	public boolean passable(int wx, int wy) {
		int t = generator.terrainAt(wx, wy);
		return t != Terrain.WALL && t != Terrain.WATER;
	}

	public int terrain(int wx, int wy) {
		return generator.terrainAt(wx, wy);
	}
}
