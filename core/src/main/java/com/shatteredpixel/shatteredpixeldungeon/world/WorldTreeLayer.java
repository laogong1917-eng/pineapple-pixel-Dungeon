package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * 独立的大树层：树不再是 16×16 的地形格，而是 2 倍大小、锚在格子底部的精灵。
 * 橡树是 WA 的两格树冠+树干，松树是 WA 的单格松树。
 */
public class WorldTreeLayer extends Group {

	private static final int HALF_W = 28, HALF_H = 20;
	private static final float SCALE = 2f;

	private final WorldGenerator gen;
	private final long seed;
	private final ArrayList<Image> oaks = new ArrayList<>();
	private final ArrayList<Image> pines = new ArrayList<>();

	private int lastLeft = Integer.MIN_VALUE, lastTop = Integer.MIN_VALUE;

	public WorldTreeLayer(long seed) {
		this.seed = seed;
		this.gen = new WorldGenerator(seed);
		for (int i = 0; i < 120; i++) {
			oaks.add(newTree(Assets.Environment.TREE_OAK));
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

		int oakUsed = 0, pineUsed = 0;
		//从上往下加，下面的树后画，重叠时压住上面的树
		for (int iy = 0; iy < HALF_H * 2; iy++) {
			int wy = level.worldY() + top + iy;
			for (int ix = 0; ix < HALF_W * 2; ix++) {
				int wx = level.worldX() + left + ix;
				long h = WorldNoise.mix(seed ^ 0x7A11E5EEDL
						^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
				if ((h & 0xFF) >= 16) continue;
				if (gen.terrainAt(wx, wy) != Terrain.GRASS) continue;

				int lx = left + ix, ly = top + iy;
				Image im;
				boolean oak = (h & 0x100) == 0;
				if (oak) {
					if (oakUsed >= oaks.size()) continue;
					im = oaks.get(oakUsed++);
				} else {
					if (pineUsed >= pines.size()) continue;
					im = pines.get(pineUsed++);
				}
				im.visible = true;
				float w = im.width() * SCALE, hgt = im.height() * SCALE;
				im.x = lx * 16 + 8 - w / 2f;
				im.y = ly * 16 + 16 - hgt;
			}
		}
		for (int i = oakUsed; i < oaks.size(); i++) oaks.get(i).visible = false;
		for (int i = pineUsed; i < pines.size(); i++) pines.get(i).visible = false;
	}
}
