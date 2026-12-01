package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * 独立的大树层：树不再是 16×16 的地形格，而是 2 倍大小、锚在格子底部的精灵。
 * 橡树分树干和树冠两层，树干不动、树冠随风左右摆；松树整棵轻摆。
 */
public class WorldTreeLayer extends Group {

	private static final int HALF_W = 28, HALF_H = 20;
	private static final float SCALE = 2f;

	private final WorldGenerator gen;
	private final long seed;
	private final ArrayList<Image> oakTrunks = new ArrayList<>();
	private final ArrayList<Image> oakCrowns = new ArrayList<>();
	private final ArrayList<Image> pines = new ArrayList<>();

	private final float[] oakBaseX = new float[100];
	private final float[] oakPhase = new float[100];
	private final float[] pineBaseX = new float[80];
	private final float[] pinePhase = new float[80];
	private int oakUsed, pineUsed;

	private int lastLeft = Integer.MIN_VALUE, lastTop = Integer.MIN_VALUE;

	public WorldTreeLayer(long seed) {
		this.seed = seed;
		this.gen = new WorldGenerator(seed);
		for (int i = 0; i < 100; i++) {
			oakTrunks.add(newTree(Assets.Environment.TREE_OAK_TRUNK));
			oakCrowns.add(newTree(Assets.Environment.TREE_OAK_CROWN));
		}
		for (int i = 0; i < 80; i++) {
			pines.add(newTree(Assets.Environment.TREE_PINE));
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
		if (left == lastLeft && top == lastTop) return;
		lastLeft = left;
		lastTop = top;

		oakUsed = 0;
		pineUsed = 0;
		for (int iy = 0; iy < HALF_H * 2; iy++) {
			int wy = level.worldY() + top + iy;
			for (int ix = 0; ix < HALF_W * 2; ix++) {
				int wx = level.worldX() + left + ix;
				long h = WorldNoise.mix(seed ^ 0x7A11E5EEDL
						^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
				if ((h & 0xFF) >= 16) continue;
				if (gen.terrainAt(wx, wy) != Terrain.GRASS) continue;

				int lx = left + ix, ly = top + iy;
				float phase = ((h >>> 16) & 0xFF) / 255f * 6.283f;
				if ((h & 0x100) == 0) {
					if (oakUsed >= oakTrunks.size()) continue;
					int i = oakUsed++;
					Image trunk = oakTrunks.get(i);
					Image crown = oakCrowns.get(i);
					trunk.visible = true;
					crown.visible = true;
					trunk.x = lx * 16 - 8;
					trunk.y = ly * 16 - 16;
					oakBaseX[i] = lx * 16 - 8;
					oakPhase[i] = phase;
					crown.x = oakBaseX[i];
					crown.y = ly * 16 - 48;
				} else {
					if (pineUsed >= pines.size()) continue;
					int i = pineUsed++;
					Image pine = pines.get(i);
					pine.visible = true;
					pineBaseX[i] = lx * 16 - 8;
					pinePhase[i] = phase;
					pine.x = pineBaseX[i];
					pine.y = ly * 16 - 16;
				}
			}
		}
		for (int i = oakUsed; i < oakTrunks.size(); i++) {
			oakTrunks.get(i).visible = false;
			oakCrowns.get(i).visible = false;
		}
		for (int i = pineUsed; i < pines.size(); i++) pines.get(i).visible = false;
	}

	/** 每帧调用：树冠/松树随时间的横向摆动，相位由世界坐标决定。 */
	public void animate(float delta) {
		windTime += delta;
		for (int i = 0; i < oakUsed; i++) {
			oakCrowns.get(i).x = oakBaseX[i] + (float) Math.sin(windTime * 1.15f + oakPhase[i]) * 2.2f;
		}
		for (int i = 0; i < pineUsed; i++) {
			pines.get(i).x = pineBaseX[i] + (float) Math.sin(windTime * 0.9f + pinePhase[i]) * 1.4f;
		}
	}

	private float windTime;
}
