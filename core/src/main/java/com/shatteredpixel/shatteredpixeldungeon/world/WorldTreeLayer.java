package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * 独立的大树层：树不再是 16×16 的地形格，而是 2 倍大小、锚在格子底部的精灵。
 * 橡树/松树都以根为轴做小角度摆动，不再整块左右平移。
 */
public class WorldTreeLayer extends Group {

	private static final int HALF_W = 40, HALF_H = 28;
	private static final int REFILL_STEP = 12;
	private static final float SCALE = 2f;

	private final WorldGenerator gen;
	private final ChunkCache cache;
	private final long seed;
	private final ArrayList<Image> oaks = new ArrayList<>();
	private final ArrayList<Image> pines = new ArrayList<>();

	private final float[] oakPhase = new float[120];
	private final float[] pinePhase = new float[80];
	private int oakUsed, pineUsed;
	private float windTime;

	private int lastCenterX = Integer.MIN_VALUE, lastCenterY = Integer.MIN_VALUE;
	private int lastVisualX = Integer.MIN_VALUE, lastVisualY = Integer.MIN_VALUE;

	public WorldTreeLayer(long seed) {
		this.seed = seed;
		this.gen = new WorldGenerator(seed);
		this.cache = new ChunkCache(gen, 48);
		for (int i = 0; i < 120; i++) {
			Image oak = newTree(Assets.Environment.TREE_OAK);
			oak.origin.set(8, 32);
			oaks.add(oak);
		}
		for (int i = 0; i < 80; i++) {
			Image pine = newTree(Assets.Environment.TREE_PINE);
			pine.origin.set(8, 16);
			pines.add(pine);
		}
	}

	private Image newTree(String tex) {
		Image im = new Image(tex);
		im.scale.set(SCALE);
		im.visible = false;
		add(im);
		return im;
	}

	public void update(WorldWindowLevel level, Camera cam) {
		int centerX = (int) Math.floor((cam.scroll.x + cam.width / 2f) / 16f);
		int centerY = (int) Math.floor((cam.scroll.y + cam.height / 2f) / 16f);
		int left = centerX - HALF_W, top = centerY - HALF_H;
		boolean originChanged = level.visualWorldX() != lastVisualX || level.visualWorldY() != lastVisualY;
		if (!originChanged && lastCenterX != Integer.MIN_VALUE
				&& Math.abs(centerX - lastCenterX) < REFILL_STEP
				&& Math.abs(centerY - lastCenterY) < REFILL_STEP) {
			return;
		}
		lastCenterX = centerX;
		lastCenterY = centerY;
		lastVisualX = level.visualWorldX();
		lastVisualY = level.visualWorldY();

		oakUsed = 0;
		pineUsed = 0;
		for (int iy = 0; iy < HALF_H * 2; iy++) {
			int wy = level.visualWorldY() + top + iy;
			for (int ix = 0; ix < HALF_W * 2; ix++) {
				int wx = level.visualWorldX() + left + ix;
				long h = WorldNoise.mix(seed ^ 0x7A11E5EEDL
						^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
				float roll = ((h >>> 32) & 0xFFFF) / 65535f;
				if (roll >= 0.10f) continue;
				float density = gen.treeDensity(wx, wy);
				if (roll >= density) continue;
				Chunk chunk = cache.get(Math.floorDiv(wx, Chunk.SIZE), Math.floorDiv(wy, Chunk.SIZE));
				if (chunk.get(Math.floorMod(wx, Chunk.SIZE), Math.floorMod(wy, Chunk.SIZE)) != Terrain.GRASS) continue;

				int lx = left + ix, ly = top + iy;
				float phase = ((h >>> 16) & 0xFF) / 255f * 6.283f;
				if ((h & 0x100) == 0) {
					if (oakUsed >= oaks.size()) continue;
					Image oak = oaks.get(oakUsed);
					oakPhase[oakUsed] = phase;
					oakUsed++;
					oak.visible = true;
					oak.x = lx * 16 - 8;
					oak.y = ly * 16 - 48;
					oak.angle = 0;
				} else {
					if (pineUsed >= pines.size()) continue;
					Image pine = pines.get(pineUsed);
					pinePhase[pineUsed] = phase;
					pineUsed++;
					pine.visible = true;
					pine.x = lx * 16 - 8;
					pine.y = ly * 16 - 16;
					pine.angle = 0;
				}
			}
		}
		for (int i = oakUsed; i < oaks.size(); i++) oaks.get(i).visible = false;
		for (int i = pineUsed; i < pines.size(); i++) pines.get(i).visible = false;
	}

	/** 平移提交时先把现有树一起移动，避免相机已移、树还留在旧位置的一帧。 */
	public void shiftVisuals(float sx, float sy) {
		for (Image im : oaks) { im.x += sx; im.y += sy; }
		for (Image im : pines) { im.x += sx; im.y += sy; }
	}

	/** 每帧调用：整棵树绕根部小角度倾斜，看起来像被风吹。 */
	public void animate(float delta) {
		windTime += delta;
		for (int i = 0; i < oakUsed; i++) {
			oaks.get(i).angle = (float) Math.sin(windTime * 1.15f + oakPhase[i]) * 2.4f;
		}
		for (int i = 0; i < pineUsed; i++) {
			pines.get(i).angle = (float) Math.sin(windTime * 0.9f + pinePhase[i]) * 1.5f;
		}
	}
}
