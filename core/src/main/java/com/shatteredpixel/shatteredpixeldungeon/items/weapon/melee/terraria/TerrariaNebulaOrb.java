
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/** Nebula Arcanum: a homing orb that hits three times and bursts into shards. */
public class TerrariaNebulaOrb extends Image {

	private final TerrariaProjectileUser weapon;
	private final Char owner;
	private final int damage;
	private final String asset;
	private final PointF pos = new PointF();
	private final PointF vel = new PointF();
	private final java.util.HashMap<Char, Float> hitCooldown = new java.util.HashMap<>();
	private Char target;
	private int hits;
	private float life = 8f;
	private int bounces = 6;
	private boolean finished;

	public TerrariaNebulaOrb(String asset, TerrariaProjectileUser weapon, Char owner, Char target,
							 int damage, PointF aim){
		super(asset);
		this.asset = asset;
		this.weapon = weapon;
		this.owner = owner;
		this.target = target;
		this.damage = damage;
		pos.set(owner.sprite.center());
		float dx = aim.x - pos.x, dy = aim.y - pos.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len > 0.01f) vel.set(dx / len * 170f, dy / len * 170f);
		origin.set(width / 2f, height / 2f);
		scale.set(0.5f, 0.5f);
	}

	@Override
	public void update(){
		super.update();
		if (finished) return;
		life -= Game.elapsed;
		if (life <= 0f){
			burst();
			return;
		}
		if (target == null || !target.isAlive() || !validTarget(target)){
			target = nearestEnemy();
		}
		if (target != null){
			PointF tc = target.sprite.center();
			float dx = tc.x - pos.x, dy = tc.y - pos.y;
			float len = (float)Math.sqrt(dx*dx + dy*dy);
			if (len > 0.01f) vel.set(dx / len * 170f, dy / len * 170f);
		}
		float nx = pos.x + vel.x * Game.elapsed;
		float ny = pos.y + vel.y * Game.elapsed;
		if (wallAt(nx, pos.y)){
			vel.x = -vel.x;
			bounces--;
		}
		if (wallAt(pos.x, ny)){
			vel.y = -vel.y;
			bounces--;
		}
		if (bounces < 0){
			burst();
			return;
		}
		pos.x += vel.x * Game.elapsed;
		pos.y += vel.y * Game.elapsed;
		for (Char ch : Actor.chars()){
			if (ch == owner || ch == null || !ch.isAlive() || ch.sprite == null || ch.alignment == owner.alignment) continue;
			PointF cc = ch.sprite.center();
			float dx = cc.x - pos.x, dy = cc.y - pos.y;
			if (dx*dx + dy*dy <= 20f*20f && life >= hitCooldown.getOrDefault(ch, 0f)){
				hitCooldown.put(ch, life + 0.2f);
				TerrariaProjectiles.scheduleHit(weapon, owner, ch, damage);
				hits++;
				if (hits >= 3){
					burst();
					return;
				}
			}
		}
		x = pos.x - width / 2f;
		y = pos.y - height / 2f;
		alpha(Math.min(1f, life));
	}

	private void burst(){
		if (finished) return;
		finished = true;
		for (int i = 0; i < 12; i++){
			TerrariaShot shard = new TerrariaShot(asset, weapon, owner, null, Math.max(1, Math.round(damage * 0.65f)),
					TerrariaShot.Mode.STRAIGHT, true, false, 0);
			//Shards must be born at the orb, not at the player.
			shard.setStartPoint(pos.x, pos.y);
			float angle = Random.Float((float)Math.PI * 2f);
			shard.setTargetPoint(pos.x + (float)Math.cos(angle) * 180f,
					pos.y + (float)Math.sin(angle) * 180f);
			shard.setMaxLife(2f);
			shard.setMaxSize(12f);
			shard.setSpeed(220f);
			GameScene.effect(shard);
		}
		killAndErase();
	}

	private Char nearestEnemy(){
		Char best = null;
		float bestDist = Float.MAX_VALUE;
		for (Char ch : Actor.chars()){
			if (!validTarget(ch)) continue;
			PointF c = ch.sprite.center();
			float dx = c.x - pos.x, dy = c.y - pos.y;
			float d = dx*dx + dy*dy;
			if (d < bestDist){
				bestDist = d;
				best = ch;
			}
		}
		return best;
	}

	private boolean validTarget(Char ch){
		if (ch == null || ch == owner || !ch.isAlive() || ch.sprite == null) return false;
		if (owner == null || ch.alignment == owner.alignment) return false;
		if (Dungeon.level.distance(owner.pos, ch.pos) > 15) return false;
		if (owner == Dungeon.hero && !Dungeon.level.heroFOV[ch.pos]) return false;
		int from = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
		if (!Dungeon.level.insideMap(from)) from = owner.pos;
		return new Ballistica(from, ch.pos, Ballistica.STOP_SOLID).collisionPos == ch.pos;
	}

	private boolean wallAt(float px, float py){
		int cell = DungeonTilemap.worldToTile(px, py, Dungeon.level.width());
		return !Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell];
	}
}