package com.shatteredpixel.shatteredpixeldungeon.world;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Image;

import java.util.HashSet;

/**
 * 世界视野：360°、20 格。
 * 从没进过视野的格子纯黑；进过视野但当前不在 20 格内的格子用 visited 灰。
 * 记录按世界坐标保存，窗口平移不会丢。
 */
public class WorldVisFog extends Image {

	private static final int RADIUS = 20;

	private final Pixmap pm;
	private final int w, h;
	private final HashSet<Long> seen = new HashSet<>();

	public WorldVisFog(int w, int h) {
		super();
		this.w = w;
		this.h = h;
		pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
		texture = new SmartTexture(pm);
		frame(new com.watabou.utils.RectF(0, 0, 1, 1));
		scale.set(16f, 16f);
		x = 0;
		y = 0;
	}

	public void refresh(WorldWindowLevel level, int heroPos) {
		int hw = level.width();
		int hx = level.worldX() + heroPos % hw;
		int hy = level.worldY() + heroPos / hw;
		int r2 = RADIUS * RADIUS;

		for (int y = 0; y < h; y++) {
			int wy = level.worldY() + y;
			for (int x = 0; x < w; x++) {
				int wx = level.worldX() + x;
				int dx = wx - hx, dy = wy - hy;
				boolean lit = dx * dx + dy * dy <= r2;
				long key = (long) wx * 0x9E3779B9L ^ (long) wy;
				int color;
				if (lit) {
					seen.add(key);
					color = 0x00000000;
				} else if (seen.contains(key)) {
					color = 0x99000000;
				} else {
					color = 0xFF000000;
				}
				pm.drawPixel(x, y, color);
			}
		}
		texture.bitmap(pm);
	}
}
