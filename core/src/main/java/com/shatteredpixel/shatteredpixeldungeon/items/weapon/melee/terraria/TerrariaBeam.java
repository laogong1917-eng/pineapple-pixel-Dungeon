
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** Short-lived tinted beam used by Terraria beam weapons. */
public class TerrariaBeam extends Image {

	public static final String ASSET = "sprites/terraria_cast_projectiles/white_beam.png";
	private static final float DURATION = 0.25f;
	private float timeLeft;

	public TerrariaBeam(PointF start, PointF end, int color){
		super(ASSET);
		origin.set(0, height / 2f);
		x = start.x - origin.x;
		y = start.y - origin.y;
		float dx = end.x - start.x, dy = end.y - start.y;
		angle = (float)Math.toDegrees(Math.atan2(dy, dx));
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		scale.x = len / width;
		tint(color);
		timeLeft = DURATION;
	}

	@Override
	public void update(){
		super.update();
		float p = Math.max(0f, timeLeft / DURATION);
		alpha(p);
		scale.y = 0.65f + 0.35f * p;
		if ((timeLeft -= Game.elapsed) <= 0f){
			killAndErase();
		}
	}
}
