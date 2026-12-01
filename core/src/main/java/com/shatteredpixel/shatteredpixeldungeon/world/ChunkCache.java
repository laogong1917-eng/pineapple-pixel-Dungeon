package com.shatteredpixel.shatteredpixeldungeon.world;

import java.util.LinkedHashMap;
import java.util.Map;

/** 有上限的区块缓存：只保留玩家附近，离开的区块可卸载。 */
public final class ChunkCache {

	private final WorldGenerator generator;
	private final int max;
	private final LinkedHashMap<Long, Chunk> chunks;

	public ChunkCache(WorldGenerator generator, int max) {
		this.generator = generator;
		this.max = max;
		this.chunks = new LinkedHashMap<Long, Chunk>(16, 0.75f, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Chunk> eldest) {
				return size() > ChunkCache.this.max;
			}
		};
	}

	public Chunk get(int cx, int cy) {
		long key = Chunk.key(cx, cy);
		Chunk c = chunks.get(key);
		if (c == null) {
			c = generator.generate(cx, cy);
			chunks.put(key, c);
		}
		return c;
	}

	public int loaded() {
		return chunks.size();
	}

	/** 卸载不在范围内的区块；dirty 的之后接存档，这里先交回调。 */
	public void keepOnly(int centerX, int centerY, int radius, SaveCallback save) {
		java.util.Iterator<Map.Entry<Long, Chunk>> it = chunks.entrySet().iterator();
		while (it.hasNext()) {
			Chunk c = it.next().getValue();
			if (Math.abs(c.cx - centerX) > radius || Math.abs(c.cy - centerY) > radius) {
				if (c.dirty && save != null) save.save(c);
				it.remove();
			}
		}
	}

	public interface SaveCallback {
		void save(Chunk chunk);
	}
}
