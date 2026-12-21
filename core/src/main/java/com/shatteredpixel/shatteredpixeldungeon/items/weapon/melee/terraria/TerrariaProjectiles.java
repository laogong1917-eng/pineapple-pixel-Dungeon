
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Shared projectile/effect layer for the data-driven Terraria melee weapons.
 * The base weapon data says whether a weapon has a projectile; this class
 * decides how that projectile looks and behaves.
 */
public final class TerrariaProjectiles {

	private TerrariaProjectiles(){}
	private static float lastStarfuryUse = -10f;

	public static void fire(TerrariaMeleeWeapon weapon, Char attacker, Char target, int meleeDamage){
		if (weapon == null || attacker == null || target == null
				|| attacker.sprite == null || attacker.sprite.parent == null) return;
		String kind = weapon.projectileKind();
		if (kind == null) return;
		int dmg = Math.max(1, Math.round(meleeDamage * 0.2f));
		switch (kind){
			case "bees":
				fireHoming(weapon, attacker, target, dmg, 1 + Random.Int(3), MagicMissile.FOLIAGE, 4, 2);
				break;
			case "eaters":
				fireHoming(weapon, attacker, target, dmg, 2, MagicMissile.SHADOW, 4);
				break;
			case "knives":
				fireKnives(weapon, attacker, target, dmg);
				break;
			case "knife":
				fireHoming(weapon, attacker, target, dmg, 1, weapon.missileType(), 4);
				break;
			case "cats":
				fireBounce(weapon, attacker, target, dmg, 3, false);
				break;
			case "stars":
				fireStars(weapon, attacker, target, dmg);
				break;
			case "seedler":
				fireBounce(weapon, attacker, target, dmg, 1, true);
				break;
			case "whip":
				fireWhip(weapon, attacker, target, dmg);
				break;
			case "snowflakes":
				fireBounce(weapon, attacker, target, dmg, 3, false);
				break;
			case "bubbles":
				fireHoming(weapon, attacker, target, dmg, 3, MagicMissile.SPECK + Speck.BUBBLE, 4);
				break;
			case "petals":
				fireHoming(weapon, attacker, target, dmg, 2, MagicMissile.FOLIAGE, 4);
				break;
			case "pumpkins":
				fireHoming(weapon, attacker, target, dmg, 2, MagicMissile.FIRE, 4);
				break;
			case "zenith":
				fireZenith(weapon, attacker, target, dmg);
				break;
			case "influx":
				fireHoming(weapon, attacker, target, dmg, 2, MagicMissile.LIGHT_MISSILE, 5);
				break;
			case "christmas":
				fireHoming(weapon, attacker, target, dmg, 2, MagicMissile.SPECK + Speck.STAR, 4);
				break;
			case "sky":
				fireHoming(weapon, attacker, target, dmg, 2, MagicMissile.FIRE, 4);
				break;
			case "sickle":
				fireBeam(weapon, attacker, target, dmg, weapon.missileType());
				break;
			case "volcano":
				fireExplode(weapon, attacker, target, dmg, MagicMissile.FIRE, 1);
				break;
			case "return":
			case "yoyo":
			case "boomerang":
			case "flail":
				fireReturn(weapon, attacker, target, dmg);
				break;
			case "spear":
				fireBeam(weapon, attacker, target, dmg, weapon.missileType());
				break;
			case "beam":
			default:
				fireBeam(weapon, attacker, target, dmg, weapon.missileType());
		}
	}

	/** Excalibur's wide swing: hits a couple of extra enemies close to the target. */
	public static void aura(TerrariaMeleeWeapon weapon, Char attacker, Char primary, int meleeDamage){
		if (weapon == null || attacker == null || attacker.sprite == null) return;
		int hits = 0;
		for (Char ch : Actor.chars()){
			if (hits >= 2) break;
			if (ch == attacker || ch == primary || !ch.isAlive() || ch.alignment == attacker.alignment) continue;
			if (Dungeon.level.distance(attacker.pos, ch.pos) <= 2){
				weapon.projectileHit(attacker, ch, Math.max(1, Math.round(meleeDamage * 0.5f)));
				CellEmitter.get(ch.pos).burst(SparkParticle.FACTORY, 4);
				hits++;
			}
		}
		if (hits > 0) Sample.INSTANCE.play(Assets.Sounds.RAY, 0.25f, 1.8f);
	}

	private static void fireBolt(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg, int color){
		if (attacker.sprite == null || attacker.sprite.parent == null){
			weapon.projectileHit(attacker, target, dmg);
			return;
		}
		MagicMissile.boltFromChar(attacker.sprite.parent, color, attacker.sprite, target.pos, new Callback() {
			@Override
			public void call(){
				scheduleHit(weapon, attacker, target, dmg);
			}
		});
		Sample.INSTANCE.play(Assets.Sounds.RAY, 0.28f, 1.4f + Random.Float(0.4f));
	}

	private static void fireHoming(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg, int count, int color, int radius){
		fireHoming(weapon, attacker, target, dmg, count, color, radius, 0);
	}

	private static void fireHoming(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg, int count, int color, int radius, int pierce){
		ArrayList<Char> targets = findTargets(attacker, target, radius);
		if (targets.isEmpty()) targets.add(target);
		//spread across valid targets instead of always sending every bee at the primary
		int offset = targets.size() > 1 ? Random.Int(targets.size()) : 0;
		String asset = TerrariaProjectileSprites.image(weapon.weaponKey());
		if (asset != null && attacker.sprite != null){
			for (int i = 0; i < count; i++){
				TerrariaShot shot = new TerrariaShot(asset, weapon, attacker, targets.get((i + offset) % targets.size()),
						dmg, TerrariaShot.Mode.HOMING, true, false, 0);
				shot.setPierce(pierce);
				GameScene.effect(shot);
			}
			return;
		}
		for (int i = 0; i < count; i++){
			fireBolt(weapon, attacker, targets.get((i + offset) % targets.size()), dmg, color);
		}
	}

	private static void fireBounce(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg, int count, boolean explodes){
		ArrayList<Char> targets = findTargets(attacker, target, 4);
		if (targets.isEmpty()) targets.add(target);
		String asset = TerrariaProjectileSprites.image(weapon.weaponKey());
		if (asset != null && attacker.sprite != null){
			for (int i = 0; i < count; i++){
				GameScene.effect(new TerrariaShot(asset, weapon, attacker, targets.get(i % targets.size()),
						dmg, TerrariaShot.Mode.BOUNCE, true, explodes, 3));
			}
			return;
		}
		for (int i = 0; i < count; i++){
			fireBolt(weapon, attacker, targets.get(i % targets.size()), dmg, weapon.missileType());
		}
	}

	private static void fireKnives(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg){
		int count = 4 + Random.Int(5);
		ArrayList<Char> targets = findTargets(attacker, target, 4);
		if (targets.isEmpty()) targets.add(target);
		String asset = TerrariaProjectileSprites.image(weapon.weaponKey());
		if (asset != null && attacker.sprite != null){
			for (int i = 0; i < count; i++){
				GameScene.effect(new TerrariaShot(asset, weapon, attacker, targets.get(i % targets.size()),
						dmg, TerrariaShot.Mode.STRAIGHT, true, false, 0));
			}
			return;
		}
		for (int i = 0; i < count; i++){
			fireBolt(weapon, attacker, targets.get(i % targets.size()), dmg, MagicMissile.SHAMAN_RED);
		}
	}

	private static boolean spawnShot(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg,
									 TerrariaShot.Mode mode, boolean collide, boolean explodes, int bounces){
		String asset = TerrariaProjectileSprites.image(weapon.weaponKey());
		if (asset == null || attacker == null || attacker.sprite == null) return false;
		TerrariaShot shot = new TerrariaShot(asset, weapon, attacker, target, dmg, mode, collide, explodes, bounces);
		//Melee projectile art is authored at Terraria's much larger pixel scale.
		shot.setMaxSize(48f);
		//Terraria AI 27 (Enchanted Sword / Beam Sword) uses atan2 + 45 degrees
		if ("enchanted_sword".equals(weapon.weaponKey()) || "beam_sword".equals(weapon.weaponKey())){
			shot.setRotationOffset(0.785f);
		}
		//Terraria AI 113 (Daybreak) uses atan2 + 90 degrees for its vertical spear sprite.
		String key = weapon.weaponKey();
		if ("daybreak".equals(key)){
			shot.setRotationOffset((float)Math.PI / 2f);
		}
		//Spear projectile images are much larger than normal 16px projectiles in Terraria.
		if ("daybreak".equals(key) || "storm_spear".equals(key) || "chlorophyte_partisan".equals(key)
				|| "ghastly_glaive".equals(key) || "mushroom_spear".equals(key)
				|| "obsidian_swordfish".equals(key) || "north_pole".equals(key)){
			shot.setMaxSize(48f);
		}
		GameScene.effect(shot);
		return true;
	}

	private static void fireBeam(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg, int color){
		if (attacker.sprite == null){
			weapon.projectileHit(attacker, target, dmg);
			return;
		}
		Ballistica path = new Ballistica(attacker.pos, target.pos, Ballistica.STOP_TARGET);
		damageLine(weapon, attacker, path, dmg);
		if (spawnShot(weapon, attacker, target, dmg, TerrariaShot.Mode.STRAIGHT, false, false, 0)){
			CellEmitter.get(target.pos).burst(SparkParticle.FACTORY, 4);
			Sample.INSTANCE.play(Assets.Sounds.RAY, 0.3f, 1.5f);
			return;
		}
		GameScene.effect(new Beam.LightRay(attacker.sprite.center(),
				DungeonTilemap.raisedTileCenterToWorld(target.pos)));
		CellEmitter.get(target.pos).burst(SparkParticle.FACTORY, 4);
		Sample.INSTANCE.play(Assets.Sounds.RAY, 0.3f, 1.5f);
	}

	private static void fireReturn(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg){
		if (attacker.sprite == null){
			weapon.projectileHit(attacker, target, dmg);
			return;
		}
		if (spawnShot(weapon, attacker, target, dmg, TerrariaShot.Mode.RETURN, true, false, 0)) return;
		Ballistica path = new Ballistica(attacker.pos, target.pos, Ballistica.STOP_TARGET);
		damageLine(weapon, attacker, path, dmg);
		int color = weapon.missileType();
		MagicMissile.boltFromChar(attacker.sprite.parent, color, attacker.sprite, target.pos, new Callback() {
			@Override
			public void call(){
				if (attacker.sprite != null && attacker.sprite.parent != null) {
					final MagicMissile back = new MagicMissile();
					back.reset(color, target.pos, attacker.pos, new Callback() {
						@Override
						public void call(){
							back.killAndErase();
						}
					});
					attacker.sprite.parent.add(back);
				}
			}
		});
		Sample.INSTANCE.play(Assets.Sounds.RAY, 0.28f, 1.6f);
	}

	private static void fireExplode(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg, int color, int radius){
		if (attacker.sprite == null || attacker.sprite.parent == null){
			weapon.projectileHit(attacker, target, dmg);
			return;
		}
		if (spawnShot(weapon, attacker, target, dmg, TerrariaShot.Mode.STRAIGHT, true, true, 0)) return;
		MagicMissile.boltFromChar(attacker.sprite.parent, color, attacker.sprite, target.pos, new Callback() {
			@Override
			public void call(){
				CellEmitter.get(target.pos).burst(FlameParticle.FACTORY, 10);
				Sample.INSTANCE.play(Assets.Sounds.TERRARIA_ITEM_14, 0.5f, 1f);
				scheduleArea(weapon, attacker, target.pos, dmg, radius);
			}
		});
	}

	private static void fireStars(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg){
		String key = weapon.weaponKey();
		int count = "star_wrath".equals(key) ? 3 : 1;
		//Starfury only keeps one star in flight; this also prevents rapid clicks
		//from stacking multiple stars on the same target.
		if ("starfury".equals(key)){
			if (Game.timeTotal - lastStarfuryUse < 0.5f) return;
			lastStarfuryUse = Game.timeTotal;
		}
		String asset = TerrariaProjectileSprites.image(key);
		if (asset != null && attacker.sprite != null){
			for (int i = 0; i < count; i++){
				GameScene.effect(new TerrariaShot(asset, weapon, attacker, target, dmg,
						TerrariaShot.Mode.FALL, false, true, 0));
			}
			return;
		}
		for (int i = 0; i < count; i++){
			int cell = target.pos;
			if (i > 0){
				int n = target.pos + PathFinder.NEIGHBOURS9[Random.Int(PathFinder.NEIGHBOURS9.length)];
				if (Dungeon.level.insideMap(n)) cell = n;
			}
			CellEmitter.get(cell).burst(SparkParticle.FACTORY, 10);
			CellEmitter.get(cell).burst(FlameParticle.FACTORY, 4);
			damageArea(weapon, attacker, cell, dmg, 1);
		}
		Sample.INSTANCE.play(Assets.Sounds.TERRARIA_ITEM_14, 0.45f, 1f);
	}

	private static void fireWhip(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg){
		if (attacker.sprite == null){
			weapon.projectileHit(attacker, target, dmg);
			return;
		}
		Ballistica path = new Ballistica(attacker.pos, target.pos, Ballistica.STOP_TARGET);
		damageLine(weapon, attacker, path, dmg);
		if (spawnShot(weapon, attacker, target, dmg, TerrariaShot.Mode.STRAIGHT, false, false, 0)){
			CellEmitter.get(target.pos).burst(FlameParticle.FACTORY, 10);
			Sample.INSTANCE.play(Assets.Sounds.RAY, 0.35f, 1.25f);
			return;
		}
		GameScene.effect(new Beam.SunRay(attacker.sprite.center(),
				DungeonTilemap.raisedTileCenterToWorld(target.pos)));
		CellEmitter.get(target.pos).burst(FlameParticle.FACTORY, 10);
		Sample.INSTANCE.play(Assets.Sounds.RAY, 0.35f, 1.25f);
	}

	private static void fireZenith(TerrariaMeleeWeapon weapon, Char attacker, Char target, int dmg){
		ArrayList<Char> targets = findTargets(attacker, target, 5);
		if (targets.isEmpty()) targets.add(target);
		int max = Math.min(4, targets.size());
		for (int i = 0; i < max; i++){
			fireBeam(weapon, attacker, targets.get(i), dmg, MagicMissile.LIGHT_MISSILE);
		}
	}

	private static ArrayList<Char> findTargets(Char attacker, Char primary, int radius){
		ArrayList<Char> list = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch == attacker || ch == primary || !ch.isAlive() || ch.alignment == attacker.alignment) continue;
			if (Dungeon.level.distance(primary.pos, ch.pos) > radius) continue;
			if (attacker == Dungeon.hero && !Dungeon.level.heroFOV[ch.pos]) continue;
			if (new Ballistica(attacker.pos, ch.pos, Ballistica.STOP_SOLID).collisionPos != ch.pos) continue;
			list.add(ch);
		}
		list.sort((a, b) -> Integer.compare(Dungeon.level.distance(primary.pos, a.pos),
				Dungeon.level.distance(primary.pos, b.pos)));
		list.add(0, primary);
		return list;
	}

	static void scheduleHit(TerrariaProjectileUser weapon, Char attacker, Char target, int dmg){
		if (target == null || !target.isAlive()) return;
		Actor.add(new Actor() {
			{
				//run before the hero so an on-screen hit resolves immediately,
				//rather than waiting for the player's next action
				actPriority = VFX_PRIO;
				spendConstant(-1f);
			}
			@Override
			protected boolean act(){
				Actor.remove(this);
				if (target.isAlive()){
					weapon.projectileHit(attacker, target, dmg);
				}
				return true;
			}
		});
		if (Actor.wakeIfHeroIdle()) GameScene.wakeActorThread();
	}

	static void scheduleArea(TerrariaProjectileUser weapon, Char attacker, int center, int dmg, int radius){
		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
				spendConstant(-1f);
			}
			@Override
			protected boolean act(){
				Actor.remove(this);
				damageArea(weapon, attacker, center, dmg, radius);
				return true;
			}
		});
		Actor.wakeIfHeroIdle();
	}

	private static void damageLine(TerrariaMeleeWeapon weapon, Char attacker, Ballistica path, int dmg){
		for (int cell : path.path){
			Char ch = Actor.findChar(cell);
			if (ch != null && ch != attacker && ch.alignment != attacker.alignment && ch.isAlive()){
				weapon.projectileHit(attacker, ch, dmg);
			}
		}
	}

	static void damageArea(TerrariaProjectileUser weapon, Char attacker, int center, int dmg, int radius){
		for (int dx = -radius; dx <= radius; dx++){
			for (int dy = -radius; dy <= radius; dy++){
				int cell = center + dx + dy * Dungeon.level.width();
				if (!Dungeon.level.insideMap(cell)) continue;
				Char ch = Actor.findChar(cell);
				if (ch != null && ch != attacker && ch.alignment != attacker.alignment && ch.isAlive()){
					weapon.projectileHit(attacker, ch, dmg);
				}
			}
		}
	}
}