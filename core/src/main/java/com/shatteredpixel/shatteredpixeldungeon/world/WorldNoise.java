package com.shatteredpixel.shatteredpixeldungeon.world;

/** 种子驱动的无限噪声场：同一个世界坐标永远得到同一个值。 */
public final class WorldNoise {

	private final long seed;

	public WorldNoise(long seed) {
		this.seed = seed;
	}

	public static long mix(long z) {
		z = (z ^ (z >>> 33)) * 0xff51afd7ed558ccdL;
		z = (z ^ (z >>> 33)) * 0xc4ceb9fe1a85ec53L;
		return z ^ (z >>> 33);
	}

	private long hash(int x, int y, long salt) {
		return mix(seed ^ salt ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL));
	}

	private static float fade(float t) {
		return t * t * t * (t * (t * 6 - 15) + 10);
	}

	private static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}

	/** 二维梯度噪声，约 [-1,1]。 */
	public float noise(long salt, float x, float y) {
		int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
		float fx = x - x0, fy = y - y0;
		float u = fade(fx), v = fade(fy);

		float[] g = new float[2];
		grad(hash(x0, y0, salt), g);
		float n00 = g[0] * fx + g[1] * fy;
		grad(hash(x0 + 1, y0, salt), g);
		float n10 = g[0] * (fx - 1) + g[1] * fy;
		grad(hash(x0, y0 + 1, salt), g);
		float n01 = g[0] * fx + g[1] * (fy - 1);
		grad(hash(x0 + 1, y0 + 1, salt), g);
		float n11 = g[0] * (fx - 1) + g[1] * (fy - 1);

		return lerp(lerp(n00, n10, u), lerp(n01, n11, u), v);
	}

	private static void grad(long h, float[] out) {
		float a = ((h >>> 40) & 0xFFFF) / 65535f * 6.2831855f;
		out[0] = (float) Math.cos(a);
		out[1] = (float) Math.sin(a);
	}

	/** 分形噪声，约 [-1,1]。 */
	public float fbm(long salt, float x, float y, int octaves) {
		float sum = 0, amp = 1, norm = 0;
		for (int i = 0; i < octaves; i++) {
			sum += noise(salt + i * 0x9E3779B9L, x, y) * amp;
			norm += amp;
			amp *= 0.5f;
			x *= 2.0f;
			y *= 2.0f;
		}
		return sum / norm;
	}

	/** 0..1 的分形噪声。 */
	public float fbm01(long salt, float x, float y, int octaves) {
		return fbm(salt, x, y, octaves) * 0.5f + 0.5f;
	}
}
