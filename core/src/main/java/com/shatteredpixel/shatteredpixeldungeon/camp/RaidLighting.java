package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.utils.PointF;

/** 出击地图的夜间光照层：整体压暗，英雄附近保留一小圈可见光。 */
public class RaidLighting extends Group {

	private final ColorBlock dark;
	private final CampGlow heroLight;

	public RaidLighting() {
		super();
		camera = PixelScene.uiCamera;

		dark = new ColorBlock(1, 1, 0xFF050914);
		dark.alpha(0f);
		add(dark);

		heroLight = new CampGlow();
		heroLight.visible = false;
		add(heroLight);
	}

	@Override
	public void update() {
		super.update();
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		dark.size(w, h);

		boolean night = WorldTime.phase() == WorldTime.Phase.NIGHT
				|| WorldTime.phase() == WorldTime.Phase.DUSK;
		float a = night ? 0.42f : 0f;
		dark.alpha(a);
		heroLight.visible = a > 0.02f;

		if (heroLight.visible && Dungeon.hero != null && Dungeon.hero.sprite != null) {
			PointF c = Dungeon.hero.sprite.center();
			float sx = (c.x - Camera.main.scroll.x) * Camera.main.zoom + Camera.main.x;
			float sy = (c.y - Camera.main.scroll.y) * Camera.main.zoom + Camera.main.y;
			float ux = (sx - PixelScene.uiCamera.x) / PixelScene.uiCamera.zoom;
			float uy = (sy - PixelScene.uiCamera.y) / PixelScene.uiCamera.zoom;

			float scale = (110f * Camera.main.zoom) / (128f * PixelScene.uiCamera.zoom);
			heroLight.scale.set(scale);
			heroLight.x = ux - heroLight.width() / 2f;
			heroLight.y = uy - heroLight.height() / 2f;
			heroLight.alpha(0.42f);
		}
	}
}
