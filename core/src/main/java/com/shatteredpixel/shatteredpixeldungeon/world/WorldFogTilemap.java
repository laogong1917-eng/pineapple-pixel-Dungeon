package com.shatteredpixel.shatteredpixeldungeon.world;

import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

import java.util.HashSet;

/**
 * 世界雾：每 2×2 格合成一个 32px 雾格，64×64 的 Tilemap 绘制，避免 128×128 顶点超限。
 * 0 透明（有视野）、1 visited 灰、2 未探索黑、3 mapped 蓝。
 */
public class WorldFogTilemap extends Tilemap {

	private static final String TEX = "environment/camp/fx/fog_tiles.png";
	private static final int RADIUS = 20;

	private final int w, h, fw, fh;
	private final int[] data;
	private final HashSet<Long> seen = new HashSet<>();

	public WorldFogTilemap(int w, int h) {
		super(TEX, new TextureFilm(TEX, 32, 32));
		this.w = w;
		this.h = h;
		this.fw = (w + 1) / 2;
		this.fh = (h + 1) / 2;
		this.data = new int[fw * fh];
		x = 0;
		y = 0;
		map(data, fw);
	}

	public void refresh(WorldWindowLevel level, int heroPos) {
		int hw = level.width();
		int hx = level.worldX() + heroPos % hw;
		int hy = level.worldY() + heroPos / hw;
		int r2 = RADIUS * RADIUS;

		for (int fy = 0; fy < fh; fy++) {
			int wy0 = level.worldY() + fy * 2;
			for (int fx = 0; fx < fw; fx++) {
				int wx0 = level.worldX() + fx * 2;
				boolean lit = false, visited = false, mapped = false;
				for (int oy = 0; oy < 2; oy++) {
					for (int ox = 0; ox < 2; ox++) {
						int wx = wx0 + ox, wy = wy0 + oy;
						int dx = wx - hx, dy = wy - hy;
						boolean l = dx * dx + dy * dy <= r2;
						long key = (long) wx * 0x9E3779B9L ^ (long) wy;
						if (l) {
							lit = true;
							seen.add(key);
						} else if (seen.contains(key)) {
							visited = true;
							int lx = wx - level.worldX(), ly = wy - level.worldY();
							if (lx >= 0 && ly >= 0 && lx < w && ly < h) {
								int c = ly * w + lx;
								if (level.mapped != null && level.mapped[c]) mapped = true;
							}
						}
					}
				}
				data[fy * fw + fx] = lit ? 0 : mapped ? 3 : visited ? 1 : 2;
			}
		}
		map(data, fw);
	}
}
