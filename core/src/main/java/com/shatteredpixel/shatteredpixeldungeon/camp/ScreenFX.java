package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

/** 轻量后处理层：暗角 + 轻微冷色调。 */
public class ScreenFX extends Group {

	private final Image vignette;
	private final ColorBlock grade;

	public ScreenFX() {
		super();
		camera = PixelScene.uiCamera;

		vignette = new Image(Assets.Environment.CAMP_VIGNETTE);
		vignette.scale.set(4f);
		vignette.alpha(0.28f);
		add(vignette);

		grade = new ColorBlock(1, 1, 0x00101830);
		add(grade);
	}

	@Override
	public void update() {
		super.update();
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		vignette.scale.set(w / 256f, h / 256f);
		vignette.x = 0;
		vignette.y = 0;
		grade.size(w, h);
	}
}
