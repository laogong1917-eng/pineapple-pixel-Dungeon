
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** Persistent damaging line for Rainbow Gun / Clinger Staff. */
public class TerrariaPersistentLine extends Image {

	private final TerrariaProjectileUser weapon;
	private final Char owner;
	private final int damage;
	private final PointF a = new PointF();
	private final PointF b = new PointF();
	private final float duration;
	private float life;
	private float tick;

	public TerrariaPersistentLine(PointF start, PointF end, int color, boolean rainbow,
								  float duration, TerrariaProjectileUser weapon, Char owner, int damage){
		super(rainbow ? TerrariaPrismBeam.ASSET : TerrariaBeam.ASSET);
		origin.set(0, height / 2f);
		x = start.x;
		y = start.y - height / 2f;
		float dx = end.x - start.x, dy = end.y - start.y;
		angle = (float)Math.toDegrees(Math.atan2(dy, dx));
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		scale.x = Math.max(0.01f, len / width);
		if (!rainbow) tint(color);
		a.set(start);
		b.set(end);
		this.duration = duration;
		this.life = duration;
		this.weapon = weapon;
		this.owner = owner;
		this.damage = damage;
	}

	@Override
	public void update(){
		super.update();
		life -= Game.elapsed;
		tick += Game.elapsed;
		if (tick >= 0.5f){
			tick = 0f;
			damageNear();
		}
		alpha(Math.min(1f, Math.max(0f, life)));
		if (life <= 0f){
			killAndErase();
		}
	}

	private void damageNear(){
		float vx = b.x - a.x, vy = b.y - a.y;
		float len2 = vx*vx + vy*vy;
		for (Char ch : Actor.chars()){
			if (ch == owner || ch == null || !ch.isAlive() || ch.sprite == null || ch.alignment == owner.alignment) continue;
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			PointF c = ch.sprite.center();
			float t = len2 > 0.01f ? ((c.x - a.x) * vx + (c.y - a.y) * vy) / len2 : 0f;
			t = Math.max(0f, Math.min(1f, t));
			float px = a.x + t * vx, py = a.y + t * vy;
			float dx = c.x - px, dy = c.y - py;
			if (dx*dx + dy*dy > 196f) continue;
			TerrariaProjectiles.scheduleHit(weapon, owner, ch, damage);
		}
	}
}
