
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/**
 * Persistent curved rainbow for the Rainbow Gun. Drawn as short rainbow
 * segments following a quadratic curve; damage ticks much faster than the
 * old straight line.
 */
public class TerrariaRainbow extends Group {

	private static final int SEGMENTS = 18;
	private static final float LIFE = 8f;
	private static final float TICK = 0.15f;

	private final TerrariaProjectileUser weapon;
	private final Char owner;
	private final int damage;
	private final PointF start = new PointF();
	private final PointF control = new PointF();
	private final PointF end = new PointF();
	private final Image[] segments = new Image[SEGMENTS];

	private float life = LIFE;
	private float tick = TICK;

	public TerrariaRainbow(PointF start, PointF end, TerrariaProjectileUser weapon, Char owner, int damage){
		this.start.set(start);
		this.end.set(end);
		this.weapon = weapon;
		this.owner = owner;
		this.damage = damage;

		float dx = end.x - start.x, dy = end.y - start.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		float bend = Math.min(110f, len * 0.3f);
		float perpX = len > 0.01f ? -dy / len : 1f;
		float perpY = len > 0.01f ? dx / len : 0f;
		//prefer a downward sag, matching Terraria's rainbow arc
		if (perpY < 0f){
			perpX = -perpX;
			perpY = -perpY;
		}
		control.set((start.x + end.x) / 2f + perpX * bend,
				(start.y + end.y) / 2f + perpY * bend);

		for (int i = 0; i < SEGMENTS; i++){
			Image seg = new Image(TerrariaPrismBeam.ASSET);
			seg.origin.set(0, seg.height / 2f);
			add(seg);
			segments[i] = seg;
		}
		placeSegments();
	}

	private PointF point(float t){
		float u = 1f - t;
		return new PointF(
				u*u*start.x + 2f*u*t*control.x + t*t*end.x,
				u*u*start.y + 2f*u*t*control.y + t*t*end.y);
	}

	private void placeSegments(){
		for (int i = 0; i < SEGMENTS; i++){
			PointF a = point(i / (float)SEGMENTS);
			PointF b = point((i + 1) / (float)SEGMENTS);
			Image seg = segments[i];
			float dx = b.x - a.x, dy = b.y - a.y;
			float len = (float)Math.sqrt(dx*dx + dy*dy);
			seg.x = a.x;
			seg.y = a.y - seg.height / 2f;
			seg.angle = (float)Math.toDegrees(Math.atan2(dy, dx));
			seg.scale.x = Math.max(0.01f, len / seg.width);
			seg.scale.y = 0.9f;
		}
	}

	@Override
	public void update(){
		super.update();
		life -= Game.elapsed;
		tick -= Game.elapsed;
		if (tick <= 0f){
			tick += TICK;
			damageNear();
		}
		float p = Math.max(0f, Math.min(1f, life));
		for (Image seg : segments){
			seg.alpha(p);
		}
		if (life <= 0f){
			killAndErase();
		}
	}

	private void damageNear(){
		java.util.HashSet<Char> hit = new java.util.HashSet<>();
		for (Char ch : Actor.chars()){
			if (ch == owner || ch == null || !ch.isAlive() || ch.sprite == null || ch.alignment == owner.alignment) continue;
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			PointF c = ch.sprite.center();
			boolean touches = false;
			for (int i = 0; i <= 36 && !touches; i++){
				PointF q = point(i / 36f);
				float dx = c.x - q.x, dy = c.y - q.y;
				if (dx*dx + dy*dy <= 14f*14f){
					touches = true;
				}
			}
			if (touches && hit.add(ch)){
				TerrariaProjectiles.scheduleHit(weapon, owner, ch, damage);
			}
		}
	}
}