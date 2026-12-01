package com.shatteredpixel.shatteredpixeldungeon.world;

import java.util.HashMap;

/** 按 32×32 区块用位图记录探索过的世界格，内存与查询都远小于 HashSet。 */
public class WorldVisited {

	public static final int SIZE = 32;
	private static final int WORDS = SIZE * SIZE / 64;

	private final HashMap<Long, long[]> chunks = new HashMap<>();

	private static long key(int cx, int cy) {
		return ((long) cx << 32) | (cy & 0xffffffffL);
	}

	private long[] chunk(int wx, int wy) {
		int cx = Math.floorDiv(wx, SIZE), cy = Math.floorDiv(wy, SIZE);
		long k = key(cx, cy);
		long[] bits = chunks.get(k);
		if (bits == null) {
			bits = new long[WORDS];
			chunks.put(k, bits);
		}
		return bits;
	}

	public void mark(int wx, int wy) {
		int lx = Math.floorMod(wx, SIZE), ly = Math.floorMod(wy, SIZE);
		int bit = ly * SIZE + lx;
		chunk(wx, wy)[bit >>> 6] |= 1L << (bit & 63);
	}

	public boolean contains(int wx, int wy) {
		long[] bits = chunks.get(key(Math.floorDiv(wx, SIZE), Math.floorDiv(wy, SIZE)));
		if (bits == null) return false;
		int bit = Math.floorMod(wy, SIZE) * SIZE + Math.floorMod(wx, SIZE);
		return (bits[bit >>> 6] & (1L << (bit & 63))) != 0;
	}

	/** 序列化：每个区块 key + WORDS 个 long。 */
	public long[] serialize() {
		long[] out = new long[chunks.size() * (WORDS + 1)];
		int i = 0;
		for (HashMap.Entry<Long, long[]> e : chunks.entrySet()) {
			out[i++] = e.getKey();
			System.arraycopy(e.getValue(), 0, out, i, WORDS);
			i += WORDS;
		}
		return out;
	}

	public void load(long[] data) {
		chunks.clear();
		int i = 0;
		while (i + WORDS < data.length) {
			long k = data[i++];
			long[] bits = new long[WORDS];
			System.arraycopy(data, i, bits, 0, WORDS);
			i += WORDS;
			chunks.put(k, bits);
		}
	}
}
