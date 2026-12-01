package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

/**
 * 120° 扇形视野：4 张朝下的扇形遮罩，按玩家移动方向切换。
 * 用 UI 相机绘制，半径按 8 格换算，镜头缩放时世界距离不变。
 */
public class WorldConeMask extends Group {

	private static final String[] CONES = {
			"environment/camp/fx/cone_right.png",
			"environment/camp/fx/cone_down.png",
			"environment/camp/fx/cone_left.png",
			"environment/camp/fx/cone_up.png"
	};

	private final Image[] cones = new Image[4];
	private int current = -1;

	public WorldConeMask() {
		super();
		camera = PixelScene.uiCamera;
		for (int i = 0; i < 4; i++) {
			cones[i] = new Image(CONES[i]);
			cones[i].visible = false;
			add(cones[i]);
		}
	}

	public void follow(int pos, int previousPos, float centerX, float centerY) {
		int idx = 1;
		if (previousPos >= 0) {
			int w = com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.width();
			int dx = Math.floorMod(pos, w) - Math.floorMod(previousPos, w);
			int dy = pos / w - previousPos / w;
			if (dx != 0 || dy != 0) {
				double deg = Math.toDegrees(Math.atan2(dy, dx));
				idx = Math.floorMod((int) Math.round(deg / 90.0), 4);
			}
		}
		if (idx != current) {
			if (current >= 0 && current < 4) cones[current].visible = false;
			current = idx;
			cones[idx].visible = true;
		}
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		float zoom = Camera.main.zoom;
		float d = Math.max(w, h) * (zoom / 2.4f) * 1.35f;
		for (Image cone : cones) {
			cone.scale.set(d / 512f);
			cone.x = (w - d) / 2f;
			cone.y = (h - d) / 2f;
		}
	}
}
