package com.shatteredpixel.shatteredpixeldungeon.world;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

/** 世界坐标逐格雾：有视野透明、visited 灰、未探索黑。用 Group+Image，确保能进绘制列表。 */
public class WorldFovOverlay extends Group {

	private final int w, h;
	private final Pixmap pm;
	private final SmartTexture tex;
	private final Image img;

	public WorldFovOverlay(int w, int h) {
		super();
		this.w = w;
		this.h = h;
		pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
		tex = new SmartTexture(pm);
		img = new Image();
		img.texture = tex;
		img.frame(new RectF(0, 0, 1, 1));
		img.scale.set(16f, 16f);
		img.x = 0;
		img.y = 0;
		add(img);
	}

	public void refresh(boolean[] vis, boolean[] seen, boolean[] mapped) {
		for (int y = 0; y < h; y++) {
			int row = y * w;
			for (int x = 0; x < w; x++) {
				int c = row + x;
				int color;
				if (c < vis.length && vis[c]) color = 0x00000000;
				else if (c < seen.length && seen[c]) color = 0x99000000;
				else if (c < mapped.length && mapped[c]) color = 0x99193366;
				else color = 0xFF000000;
				pm.drawPixel(x, y, color);
			}
		}
		tex.bitmap(pm);
	}
}
