
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.RainbowParticle;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.HashMap;

/**
 * A real-time Terraria projectile rendered with its original sprite.
 * Modes cover straight shots, homing, wall bounces, out-and-back weapons and
 * falling stars. Damage is applied when the projectile reaches a target.
 */
public class TerrariaShot extends MovieClip {

	public enum Mode { STRAIGHT, HOMING, BOUNCE, RETURN, FALL, ARC }

	public void setPierce(int pierce){
		this.pierce = pierce;
	}

	public void setRotationOffset(float offset){
		this.rotationOffset = offset;
	}

	private final TerrariaProjectileUser weapon;
	private final Char owner;
	private Char target;
	private final Mode mode;
	private final int damage;
	private final boolean collide;
	private final boolean explodes;
	private int bounces;
	private int pierce;
	private final boolean rainbowTrail;
	private float rotationOffset;
	private Emitter trail;
	private float speed;
	private float maxLife;
	private float targetRange = 4f;
	private float targetOffsetX;
	private float targetOffsetY;
	private float fallOffsetX, fallOffsetY;
	private boolean fallOffsetSet;
	private boolean trackTarget;
	private float startDelay;
	private float arcGravity;
	private int homingBounces;
	private float homingPause;
	private float waveAmp;
	private float waveFreq;
	private float trailClock;
	private boolean ignoreWalls;
	private final boolean rainbowTint;
	private boolean explodeOnPierceEnd;
	private float life;
	private final PointF pos = new PointF();
	private final PointF vel = new PointF();
	private final PointF targetPos = new PointF();
	private boolean returning;
	private boolean finished;
	private boolean exploded;
	private static final float HIT_COOLDOWN = 0.2f;
	private final HashMap<Char, Float> hitCooldown = new HashMap<>();

	public TerrariaShot(String asset, TerrariaProjectileUser weapon, Char owner, Char target,
						int damage, Mode mode, boolean collide, boolean explodes, int bounces){
		super(asset);
		int[] animation = TerrariaCastProjectileSprites.animation(asset);
		if (animation == null) animation = TerrariaProjectileSprites.animation(asset);
		if (animation != null && animation[0] > 1){
			RectF[] frames = new RectF[animation[0]];
			for (int i = 0; i < frames.length; i++){
				frames[i] = new RectF(i / (float)animation[0], 0, (i + 1) / (float)animation[0], 1);
			}
			play(new MovieClip.Animation(animation[1], true).frames(frames));
			frame(frames[0]);
		}
		this.weapon = weapon;
		this.owner = owner;
		this.target = target;
		this.damage = damage;
		this.mode = mode;
		String weaponKey = weapon.weaponKey();
		boolean rainbowRod = "rainbow_rod".equals(weaponKey);
		//Piercing homing shots must retarget after every hit rather than dying in
		//checkCollisions after the first enemy they pass through.
		boolean targetOnlyHoming = rainbowRod || "wasp_gun".equals(weaponKey)
				|| "bee_gun".equals(weaponKey) || "book_of_skulls".equals(weaponKey)
				|| "nightglow".equals(weaponKey) || "spectre_staff".equals(weaponKey)
				|| "shadowflame_hex_doll".equals(weaponKey) || "razorblade_typhoon".equals(weaponKey)
				|| "stellar_tune".equals(weaponKey) || "weather_pain".equals(weaponKey);
		this.collide = collide && !targetOnlyHoming;
		this.explodes = explodes;
		this.explodeOnPierceEnd = rainbowRod;
		this.bounces = bounces;
		this.homingBounces = "wasp_gun".equals(weaponKey) ? 3
				: (("razorblade_typhoon".equals(weaponKey) || "weather_pain".equals(weaponKey)) ? 999 : 0);
		this.rainbowTrail = "meowmere".equals(weaponKey) || rainbowRod;
		this.rainbowTint = rainbowRod;

		float maxDim = Math.max(width, height);
		float maxSize = 32f;
		if (weapon instanceof TerrariaCastWeapon && !((TerrariaCastWeapon)weapon).isMagic()){
			maxSize = 16f;
		} else if (weapon instanceof TerrariaMeleeWeapon){
			maxSize = 48f;
		}
		float sc = Math.min(1f, maxSize / maxDim);
		scale.set(sc, sc);
		origin.set(width / 2f, height / 2f);

		pos.set(owner.sprite.center());
		if (mode == Mode.FALL && target != null && target.sprite != null){
			targetPos.set(target.sprite.center());
			pos.x = targetPos.x;
			pos.y = targetPos.y - 110f;
			speed = 260f;
			maxLife = 1.5f;
			vel.set(0, speed);
		} else {
			PointF to;
			if (target != null){
				to = target.sprite != null ? target.sprite.center()
						: DungeonTilemap.tileCenterToWorld(target.pos);
			} else {
				to = owner.sprite.center();
			}
			if (mode == Mode.RETURN){
				//thrown weapons should visibly leave the hand even if the melee hit
				//already killed the target
				PointF oc = owner.sprite.center();
				float dx = to.x - oc.x, dy = to.y - oc.y;
				float dist = (float)Math.sqrt(dx*dx + dy*dy);
				if (dist < 0.01f){
					dx = 0f; dy = -1f; dist = 1f;
				}
				float min = 5f * 16f;
				if (dist < min){
					to = new PointF(oc.x + dx / dist * min, oc.y + dy / dist * min);
				}
			}
			targetPos.set(to);
			speed = mode == Mode.HOMING ? 190f : 240f;
			maxLife = mode == Mode.RETURN || mode == Mode.BOUNCE ? 2.0f : 1.2f;
			float dx = to.x - pos.x, dy = to.y - pos.y;
			float len = (float)Math.sqrt(dx*dx + dy*dy);
			if (len > 0.01f){
				vel.set(dx / len * speed, dy / len * speed);
			} else {
				vel.set(0, speed);
			}
		}
		updateSprite();
	}

	/** Lets long projectiles (like Daybreak's spear) use a larger visual scale. */
	public void setMaxSize(float maxSize){
		float maxDim = Math.max(width, height);
		float sc = Math.min(1f, maxSize / maxDim);
		scale.set(sc, sc);
		updateSprite();
	}

	public void setMaxLife(float life){
		maxLife = life;
	}

	/** Adds a sinusoidal offset to a homing projectile's flight path. */
	public void setWave(float amplitude, float frequency){
		waveAmp = amplitude;
		waveFreq = frequency;
	}

	public void setTargetRange(float range){
		targetRange = range;
	}

	public void setAngleSpread(float degrees){
		if (mode != Mode.STRAIGHT) return;
		float rad = (float)Math.toRadians(degrees);
		float cos = (float)Math.cos(rad), sin = (float)Math.sin(rad);
		float tx = targetPos.x - pos.x, ty = targetPos.y - pos.y;
		targetPos.set(pos.x + tx*cos - ty*sin, pos.y + tx*sin + ty*cos);
		float dx = targetPos.x - pos.x, dy = targetPos.y - pos.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len > 0.01f) vel.set(dx / len * speed, dy / len * speed);
	}

	public void setTargetOffset(float ox, float oy){
		targetOffsetX = ox;
		targetOffsetY = oy;
		if (mode == Mode.STRAIGHT){
			targetPos.x += ox;
			targetPos.y += oy;
			float dx = targetPos.x - pos.x, dy = targetPos.y - pos.y;
			float len = (float)Math.sqrt(dx*dx + dy*dy);
			if (len > 0.01f){
				vel.set(dx / len * speed, dy / len * speed);
			}
		}
	}

	/** Positions a FALL projectile above a target cell (Lunar Flare). */
	public void setStartPoint(float x, float y){
		pos.set(x, y);
		updateSprite();
	}

	/** Solves a ballistic arc so the paintball lands on targetPos. */
	public void setArcGravity(float gravity){
		arcGravity = gravity;
		float dx = targetPos.x - pos.x, dy = targetPos.y - pos.y;
		float dist = (float)Math.sqrt(dx*dx + dy*dy);
		float t = Math.max(0.08f, dist / Math.max(1f, speed));
		vel.set(dx / t, dy / t - 0.5f * gravity * t);
	}

	public void setStartDelay(float delay){
		startDelay = Math.max(0f, delay);
	}

	public void setIgnoreWalls(boolean ignore){
		ignoreWalls = ignore;
	}

	/** For a straight sky shot, keep its aim point on the moving target. */
	public void setTrackTarget(boolean track){
		trackTarget = track;
	}

	public void setFallTarget(float x, float y){
		targetPos.set(x, y);
		pos.set(x, y - 160f);
		updateSprite();
	}

	public void setSpeed(float newSpeed){
		float len = (float)Math.sqrt(vel.x*vel.x + vel.y*vel.y);
		if (len > 0.01f){
			vel.set(vel.x / len * newSpeed, vel.y / len * newSpeed);
		}
		speed = newSpeed;
	}

	/** Lets ranged / magic weapons fire at an arbitrary cell (not only at a Char). */
	public void setTargetPoint(float tx, float ty){
		targetPos.set(tx, ty);
		float dx = tx - pos.x, dy = ty - pos.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len > 0.01f){
			vel.set(dx / len * speed, dy / len * speed);
		}
		updateSprite();
	}

	@Override
	public void update(){
		super.update();
		if (finished) return;
		if (startDelay > 0f){
			startDelay -= Game.elapsed;
			alpha(0f);
			if (startDelay > 0f) return;
			alpha(1f);
		}
		float dt = Math.min(Game.elapsed, 0.05f);
		if (dt <= 0f) return;
		life += dt;
		if (rainbowTint){
			float hue = (life * 1.1f) % 1f;
			tint(new com.badlogic.gdx.graphics.Color().fromHsv(hue * 360f, 1f, 1f).toIntBits());
		}
		if (life > maxLife){
			finish(explodes && mode == Mode.BOUNCE);
			return;
		}

		//break fast projectiles into short steps so they cannot skip over a wall or enemy
		int steps = Math.max(1, (int)Math.ceil(speed * dt / 6f));
		float sub = dt / steps;
		for (int i = 0; i < steps && !finished; i++){
			switch (mode){
				case HOMING:
					updateHoming(sub);
					break;
				case RETURN:
					updateReturn(sub);
					break;
				case BOUNCE:
					updateBounce(sub);
					break;
				case FALL:
					updateFall(sub);
					break;
				case ARC:
					updateArc(sub);
					break;
				case STRAIGHT:
				default:
					updateStraight(sub);
					break;
			}
		}
		if (!finished){
			updateSprite();
			if (rainbowTrail){
				if (trail == null && parent != null){
					trail = new Emitter();
					trail.pour(RainbowParticle.BURST, 0.02f);
					parent.add(trail);
				}
				if (trail != null){
					trail.pos(pos);
				}
			} else {
				trailClock += dt;
				if (trailClock >= 0.06f){
					trailClock -= 0.06f;
					boolean magic = weapon instanceof TerrariaCastWeapon
							&& ((TerrariaCastWeapon)weapon).isMagic();
					TerrariaEffects.trail(pos, magic);
				}
			}
		}
	}

	private void updateHoming(float dt){
		if (homingPause > 0f){
			homingPause -= dt;
			float nx = pos.x + vel.x * dt, ny = pos.y + vel.y * dt;
			if (wallAt(nx, ny)){
				finish(explodes);
				return;
			}
			pos.x = nx;
			pos.y = ny;
			if (collide) checkCollisions();
			return;
		}
		if (target == null || !validTarget(target)){
			target = nearestEnemy();
		}
		if (target == null){
			//the target died (or left the room): let the projectile keep its
			//last direction briefly so killing blows still show bees/bolts
			pos.x += vel.x * dt;
			pos.y += vel.y * dt;
			if (wallAt(pos.x, pos.y)){
				finish(explodes);
				return;
			}
			if (collide){
				checkCollisions();
			}
			return;
		}
		PointF tc = target.sprite.center();
		float waveX = 0f, waveY = 0f;
		if (waveAmp != 0f){
			float phase = life * waveFreq;
			waveX = (float)Math.sin(phase) * waveAmp;
			waveY = (float)Math.cos(phase) * waveAmp;
		}
		float tx = tc.x + targetOffsetX + waveX, ty = tc.y + targetOffsetY + waveY;
		float dx = tx - pos.x, dy = ty - pos.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len < 10f){
			if (!canHit(target)){
				return;
			}
			markHit(target);
			//Rainbow Rod explodes only after its final pierce; other exploding
			//homing shots still explode on their first contact.
			if (explodes && !explodeOnPierceEnd){
				finish(true);
				return;
			}
			TerrariaProjectiles.scheduleHit(weapon, owner, target, damage);
			if (pierce > 0){
				pierce--;
				//Keep flying if the only nearby target is momentarily on hit-cooldown;
				//it can be hit again once the projectile comes back around.
				target = nearestEnemy();
				return;
			}
			finish(explodes && explodeOnPierceEnd);
			return;
		}
		vel.set(dx / len * speed, dy / len * speed);
		float nx = pos.x + vel.x * dt;
		float ny = pos.y + vel.y * dt;
		if (!ignoreWalls && wallAt(nx, ny)){
			if (homingBounces > 0){
				//Wasp Gun projectiles ricochet off walls before homing again.
				if (wallAt(nx, pos.y)) vel.x = -vel.x;
				if (wallAt(pos.x, ny)) vel.y = -vel.y;
				homingBounces--;
				homingPause = 0.25f;
				return;
			}
			finish(explodes);
			return;
		}
		pos.x = nx;
		pos.y = ny;
		if (collide){
			checkCollisions();
		}
	}

	private void updateReturn(float dt){
		if (!returning){
			float dx = targetPos.x - pos.x, dy = targetPos.y - pos.y;
			float len = (float)Math.sqrt(dx*dx + dy*dy);
			if (len < 12f || life > 0.9f){
				returning = true;
				return;
			}
			float nx = pos.x + dx / len * speed * dt;
			float ny = pos.y + dy / len * speed * dt;
			if (wallAt(nx, ny)){
				returning = true;
				return;
			}
			pos.x = nx;
			pos.y = ny;
			checkCollisions();
			return;
		}

		if (owner == null || owner.sprite == null){
			finish(false);
			return;
		}
		PointF oc = owner.sprite.center();
		float dx = oc.x - pos.x, dy = oc.y - pos.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len < 14f){
			finish(false);
			return;
		}
		float nx = pos.x + dx / len * speed * dt;
		float ny = pos.y + dy / len * speed * dt;
		if (wallAt(nx, ny)){
			finish(false);
			return;
		}
		pos.x = nx;
		pos.y = ny;
		checkCollisions();
	}

	private void updateBounce(float dt){
		if (bounces <= 0){
			finish(explodes);
			return;
		}
		if (wallAt(pos.x + vel.x * dt, pos.y)){
			vel.x = -vel.x;
			bounces--;
		}
		if (wallAt(pos.x, pos.y + vel.y * dt)){
			vel.y = -vel.y;
			bounces--;
		}
		pos.x += vel.x * dt;
		pos.y += vel.y * dt;
		if (bounces <= 0){
			finish(explodes);
			return;
		}
		checkCollisions();
	}

	private void updateFall(float dt){
		//If a falling shot was aimed at a monster, keep its landing point under
		//that monster while it falls instead of leaving it at the old position.
		if (target != null && target.isAlive() && target.sprite != null){
			PointF tc = target.sprite.center();
			if (!fallOffsetSet){
				fallOffsetX = targetPos.x - tc.x;
				fallOffsetY = targetPos.y - tc.y;
				fallOffsetSet = true;
			}
			targetPos.x = tc.x + fallOffsetX;
			targetPos.y = tc.y + fallOffsetY;
			pos.x = targetPos.x;
		}
		pos.y += speed * dt;
		if (pos.y >= targetPos.y){
			if (!explodes){
				if (target == null){
					int cell = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
					if (Dungeon.level.insideMap(cell)) target = Actor.findChar(cell);
				}
				if (target != null && target.isAlive() && canHit(target)){
					markHit(target);
					TerrariaProjectiles.scheduleHit(weapon, owner, target, damage);
				}
			}
			finish(explodes);
		}
	}

	private void updateArc(float dt){
		vel.y += arcGravity * dt;
		float nx = pos.x + vel.x * dt;
		float ny = pos.y + vel.y * dt;
		if (!ignoreWalls && wallAt(nx, ny)){
			finish(explodes);
			return;
		}
		pos.x = nx;
		pos.y = ny;
		if (collide){
			checkCollisions();
		}
	}

	private void updateStraight(float dt){
		if (trackTarget && target != null && target.isAlive() && target.sprite != null){
			targetPos.set(target.sprite.center());
		}
		float dx = targetPos.x - pos.x, dy = targetPos.y - pos.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len < 10f){
			if (explodes){
				finish(true);
			} else if (collide && target != null && target.isAlive()){
				if (canHit(target)){
					markHit(target);
					TerrariaProjectiles.scheduleHit(weapon, owner, target, damage);
					if (pierce > 0){
						pierce--;
						target = null;
						targetPos.x += dx / len * 200f;
						targetPos.y += dy / len * 200f;
						return;
					}
				}
				finish(false);
			} else {
				finish(false);
			}
			return;
		}
		float nx = pos.x + dx / len * speed * dt;
		float ny = pos.y + dy / len * speed * dt;
		if (!ignoreWalls && wallAt(nx, ny)){
			finish(explodes);
			return;
		}
		pos.x = nx;
		pos.y = ny;
		if (collide){
			checkCollisions();
		}
	}

	private void checkCollisions(){
		int projectileCell = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
		for (Char ch : Actor.chars()){
			if (ch == owner || ch == null || !ch.isAlive() || ch.sprite == null) continue;
			if (owner != null && ch.alignment == owner.alignment) continue;
			PointF cc = ch.sprite.center();
			float dx = cc.x - pos.x, dy = cc.y - pos.y;
			float r = 10f + ch.sprite.width * 0.25f;
			//A direct cell collision catches small/tall monsters and targets in
			//doorways or one-tile corridors even if their sprite center is offset.
			if ((dx*dx + dy*dy <= r*r || ch.pos == projectileCell) && canHit(ch)){
				markHit(ch);
				if (explodes){
					finish(true);
					return;
				}
				TerrariaProjectiles.scheduleHit(weapon, owner, ch, damage);
				if (mode == Mode.HOMING || mode == Mode.STRAIGHT || mode == Mode.ARC){
					finish(false);
					return;
				}
			}
		}
	}

	private boolean canHit(Char ch){
		return life >= hitCooldown.getOrDefault(ch, 0f);
	}

	private void markHit(Char ch){
		hitCooldown.put(ch, life + HIT_COOLDOWN);
	}

	private boolean validTarget(Char ch){
		if (ch == null || ch == owner || !ch.isAlive() || ch.sprite == null) return false;
		if (owner == null || ch.alignment == owner.alignment) return false;
		if (Dungeon.level.distance(owner.pos, ch.pos) > targetRange) return false;
		if (owner == Dungeon.hero && !Dungeon.level.heroFOV[ch.pos]) return false;
		int from = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
		if (!Dungeon.level.insideMap(from)) from = owner.pos;
		if (new Ballistica(from, ch.pos, Ballistica.STOP_SOLID).collisionPos == ch.pos) return true;
		//A monster standing in a doorway/edge cell can still be targeted.
		return Dungeon.level.solid[ch.pos] && Actor.findChar(ch.pos) == ch;
	}

	private Char nearestEnemy(){
		Char best = null;
		float bestDist = Float.MAX_VALUE;
		if (owner == null) return null;
		for (Char ch : Actor.chars()){
			if (!canHit(ch)) continue;
			if (!validTarget(ch)) continue;
			PointF cc = ch.sprite.center();
			float dx = cc.x - pos.x, dy = cc.y - pos.y;
			float d = dx*dx + dy*dy;
			if (d < bestDist){
				bestDist = d;
				best = ch;
			}
		}
		return best;
	}

	private boolean wallAt(float px, float py){
		int cell = DungeonTilemap.worldToTile(px, py, Dungeon.level.width());
		if (!Dungeon.level.insideMap(cell)) return true;
		if (!Dungeon.level.solid[cell]) return false;
		//Doors are passable but marked solid. If a monster occupies that cell,
		//allow the projectile into the cell so the collision check can hit it.
		Char ch = Actor.findChar(cell);
		return ch == null || owner == null || ch == owner || ch.alignment == owner.alignment;
	}

	private void finish(boolean explode){
		if (finished) return;
		finished = true;
		if (trail != null) trail.on = false;
		if (explode && explodes){
			explode();
		} else {
			killAndErase();
		}
	}

	private void explode(){
		if (exploded){
			killAndErase();
			return;
		}
		exploded = true;
		int cell = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
		if (!Dungeon.level.insideMap(cell)){
			cell = target != null ? target.pos : (owner != null ? owner.pos : 0);
		}
		if ("inferno_fork".equals(weapon.weaponKey())){
			PointF center = DungeonTilemap.tileCenterToWorld(cell);
			GameScene.effect(new TerrariaAura("sprites/terraria_cast_projectiles/inferno_explosion.png",
					weapon, owner, Math.max(1, Math.round(damage * 0.75f)), center));
			TerrariaEffects.explosion(cell, true, damage);
			Sample.INSTANCE.play(Assets.Sounds.TERRARIA_ITEM_14, 0.4f, 1f);
			killAndErase();
			return;
		}
		if ("toxic_flask".equals(weapon.weaponKey())){
			TerrariaEffects.explosion(cell, true, damage);
			PointF center = DungeonTilemap.tileCenterToWorld(cell);
			for (int i = 0; i < 3; i++){
				String cloud = "sprites/terraria_cast_projectiles/p_" + (511 + i)
						+ "_Toxic_Cloud_" + (i + 1) + "_projectile_png.png";
				PointF off = new PointF(center.x + Random.Float(-12f, 12f),
						center.y + Random.Float(-12f, 12f));
				GameScene.effect(new TerrariaAura(cloud, weapon, owner,
						Math.max(1, Math.round(damage * 0.5f)), off));
			}
			Sample.INSTANCE.play(Assets.Sounds.TERRARIA_ITEM_14, 0.4f, 1f);
			killAndErase();
			return;
		}
		TerrariaProjectiles.scheduleArea(weapon, owner, cell, damage, 1);
		boolean magic = weapon instanceof TerrariaCastWeapon && ((TerrariaCastWeapon)weapon).isMagic();
		TerrariaEffects.explosion(cell, magic, damage);
		Sample.INSTANCE.play(Assets.Sounds.TERRARIA_ITEM_14, 0.4f, 1f);
		killAndErase();
	}

	private void updateSprite(){
		//origin is the image centre, so the rendered centre is x + width/2
		//(not x + scaledWidth/2); using the scaled half was shifting every shot down/right
		x = pos.x - width / 2f;
		y = pos.y - height / 2f;
		float vx = vel.x, vy = vel.y;
		if (vx*vx + vy*vy > 0.01f){
			angle = (float)Math.toDegrees(Math.atan2(vy, vx) + rotationOffset);
		}
	}
}