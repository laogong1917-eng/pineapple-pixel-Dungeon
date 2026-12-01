package com.shatteredpixel.shatteredpixeldungeon.world;

/** 一个 32×32 的无限世界区块。 */
public final class Chunk {

	public static final int SIZE = 32;

	public final int cx, cy;
	public final int[] terrain = new int[SIZE * SIZE];
	public boolean dirty;

	public Chunk(int cx, int cy) {
		this.cx = cx;
		this.cy = cy;
	}

	public int get(int x, int y) {
		return terrain[y * SIZE + x];
	}

	public void set(int x, int y, int t) {
		terrain[y * SIZE + x] = t;
		dirty = true;
	}

	public static long key(int cx, int cy) {
		return ((long) cx << 32) ^ (cy & 0xffffffffL);
	}
}
