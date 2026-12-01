package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

/** 玩家周围的圆形视野；圆外压黑，充当未探索迷雾。 */
public class WorldFog extends Group {

	private final Image fog;

	public WorldFog() {
		super();
		camera = PixelScene.uiCamera;
		fog = new Image(Assets.Environment.WORLD_FOG);
		add(fog);
	}

	@Override
	public void update() {
		super.update();
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		float d = Math.max(w, h);
		fog.scale.set(d / 512f);
		fog.x = (w - d) / 2f;
		fog.y = (h - d) / 2f;
	}
}
