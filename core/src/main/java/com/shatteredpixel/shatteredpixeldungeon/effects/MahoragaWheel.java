
package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mahoraga;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.glwrap.Matrix;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** The eight-spoked wheel floating above a character while the Mahoraga challenge is active. */
public class MahoragaWheel extends EmoIcon {

	private static final float SCALE = 0.34f;
	private static final float PERSPECTIVE = 0.60f;
	private static final float SHADOW_SCALE = 0.31f;
	private static final float BODY_OFFSET = 1.5f;
	private static final float SPIN_DEGREES = 45f;
	private static final float SPIN_SPEED = 360f;

	private float spinTarget = 0f;
	private Body body;
	private Shadow shadow;

	public MahoragaWheel(CharSprite owner){
		super(owner);
		copy(new Image("sprites/mahoraga_wheel.png"));
		scale.set(SCALE, SCALE * PERSPECTIVE);
		origin.set(width / 2f, height / 2f);
		visible = owner.visible;

		body = new Body(owner);
		if (body.parent != null) body.parent.sendToBack(body);

		shadow = new Shadow(owner);
		if (shadow.parent != null) shadow.parent.sendToBack(shadow);
	}

	@Override
	public void killAndErase(){
		if (body != null){
			body.killAndErase();
			body = null;
		}
		if (shadow != null){
			shadow.killAndErase();
			shadow = null;
		}
		super.killAndErase();
	}

	public void spin(){
		spinTarget += SPIN_DEGREES;
	}

	//Project the wheel flat (like a halo) before applying its spin.
	@Override
	protected void updateMatrix(){
		Matrix.setIdentity(matrix);
		Matrix.translate(matrix, x, y);
		if (origin.x != 0 || origin.y != 0) Matrix.translate(matrix, origin.x, origin.y);
		if (scale.x != 1 || scale.y != 1) Matrix.scale(matrix, scale.x, scale.y);
		if (angle != 0) Matrix.rotate(matrix, angle);
		if (origin.x != 0 || origin.y != 0) Matrix.translate(matrix, -origin.x, -origin.y);
	}

	@Override
	public void update(){
		if (owner == null || owner.ch == null || owner.ch.sprite != owner
				|| !Mahoraga.isActive(owner.ch)){
			killAndErase();
			return;
		}

		visible = owner.visible && owner.ch.isAlive();
		if (visible && camera != null){
			//Because the wheel is scaled around its origin, its visual center is
			//at (x + origin.x, y + origin.y), not at half its scaled size.
			PointF center = new PointF(owner.x + owner.width() / 2f,
					owner.y - height() / 2f - 2f);
			x = PixelScene.align(camera, center.x - origin.x);
			y = PixelScene.align(camera, center.y - origin.y);
		}
		boolean healthBarVisible = owner.ch.HP < owner.ch.HT
				|| owner.ch.shielding() > 0 || owner.ch.incomingDOT() > 0;
		if (body != null){
			body.visible = visible && !healthBarVisible;
			if (body.visible && camera != null){
				body.x = PixelScene.align(camera, x);
				body.y = PixelScene.align(camera, y + BODY_OFFSET);
			}
		}
		if (shadow != null){
			shadow.visible = visible && !healthBarVisible;
			if (shadow.visible && camera != null){
				PointF shadowCenter = new PointF(owner.x + owner.width() / 2f, owner.y - 2f);
				shadow.x = PixelScene.align(camera, shadowCenter.x - shadow.width() / 2f);
				shadow.y = PixelScene.align(camera, shadowCenter.y - shadow.height() / 2f);
			}
		}
		if (angle < spinTarget){
			angle = Math.min(spinTarget, angle + Game.elapsed * SPIN_SPEED);
		}
	}

	private static class Body extends EmoIcon {
		Body(CharSprite owner){
			super(owner);
			copy(new Image("sprites/mahoraga_wheel_side.png"));
			scale.set(SCALE, SCALE * PERSPECTIVE);
			origin.set(width / 2f, height / 2f);
			visible = false;
		}

		@Override
		public void update(){
			//Position (and perspective) is driven by the wheel.
		}
	}

	private static class Shadow extends EmoIcon {
		Shadow(CharSprite owner){
			super(owner);
			copy(new Image("sprites/mahoraga_shadow.png"));
			scale.set(SHADOW_SCALE, SHADOW_SCALE);
			visible = false;
		}

		@Override
		public void update(){
			//Position and visibility are driven by the wheel.
		}
	}
}
