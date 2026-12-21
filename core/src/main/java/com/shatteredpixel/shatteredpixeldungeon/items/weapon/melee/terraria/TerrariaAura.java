
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** Expanding Resonance Scepter aura. */
public class TerrariaAura extends Image {

	private final TerrariaProjectileUser weapon;
	private final Char owner;
	private final int damage;
	private float life = 1.1f;
	private float tick;

	public TerrariaAura(String asset, TerrariaProjectileUser weapon, Char owner, int damage, PointF center){
		super(asset);
		this.weapon = weapon;
		this.owner = owner;
		this.damage = damage;
		origin.set(width / 2f, height / 2f);
		x = center.x - origin.x;
		y = center.y - origin.y;
		scale.set(0.5f, 0.5f);
	}

	@Override
	public void update(){
		super.update();
		life -= Game.elapsed;
		tick += Game.elapsed;
		if (tick >= 0.25f){
			tick = 0f;
			damageNear();
		}
		float p = Math.max(0f, Math.min(1f, life / 1.1f));
		alpha(p);
		scale.set(0.5f + 0.25f * (1f - p), 0.5f + 0.25f * (1f - p));
		if (life <= 0f) killAndErase();
	}

	private void damageNear(){
		PointF center = new PointF(x + origin.x, y + origin.y);
		for (Char ch : Actor.chars()){
			if (ch == owner || ch == null || !ch.isAlive() || ch.sprite == null || ch.alignment == owner.alignment) continue;
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			PointF cc = ch.sprite.center();
			float dx = cc.x - center.x, dy = cc.y - center.y;
			if (dx*dx + dy*dy <= 48f*48f){
				TerrariaProjectiles.scheduleHit(weapon, owner, ch, damage);
			}
		}
	}
}
