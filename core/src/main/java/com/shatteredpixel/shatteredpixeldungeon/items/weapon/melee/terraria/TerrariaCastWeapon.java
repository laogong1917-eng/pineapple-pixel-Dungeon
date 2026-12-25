
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mahoraga;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Data-driven Terraria ranged / magic weapon. Both kinds are used through a
 * "fire/cast" action; projectiles use the shared TerrariaShot engine.
 */
public class TerrariaCastWeapon extends MeleeWeapon implements TerrariaProjectileUser {

	private static final String KEY = "terraria_cast_key";
	private static final String AC_FIRE = "FIRE";
	private static final float MELEE_DAMAGE_FACTOR = 0.35f;
	private static final float MAGIC_DAMAGE_FACTOR = 0.75f;
	private static final float SHOTGUN_ANGLE_SPREAD = 15f;
	private static final int CLOSE_RANGE = 2;
	private static final float CLOSE_RANGE_ACCURACY = 0.75f;

	private String key;
	private TerrariaCastCatalog.Def def;

	private int phoenixCounter;
	private int vortexCounter;
	private int chargedBlasterStage;
	private int maxCharges;
	private int curCharges;
	private float partialCharge;

	public TerrariaCastWeapon(){}

	public TerrariaCastWeapon(TerrariaCastCatalog.Def def){
		this.def = def;
		this.key = def.key;
		applyDef();
	}

	private void applyDef(){
		if (def == null) def = TerrariaCastCatalog.byKey(key);
		if (def == null){
			def = TerrariaCastCatalog.ALL[0];
			key = def.key;
		}
		image = ItemSpriteSheet.TERRARIA_CAST_START + def.sprite;
		tier = def.tier;
		DLY = def.dly;
		ACC = def.acc;
		RCH = 1;
		defaultAction = AC_FIRE;
		usesTargeting = true;
		if ("magic".equals(def.kind)){
			hitSound = Assets.Sounds.HIT_MAGIC;
		} else {
			hitSound = Assets.Sounds.HIT_SLASH;
		}
		hitSoundPitch = 0.9f + (def.sprite % 7) * 0.03f;
		if (maxCharges <= 0){
			maxCharges = initialCharges();
			curCharges = maxCharges;
		}
	}

	public String weaponKey(){ return key; }

	public boolean isMagic(){ return def != null && "magic".equals(def.kind); }

	public int initialCharges(){ return def == null ? 2 : Math.max(2, 1 + def.tier); }

	private void ensureCharges(){
		if (!isMagic()) return;
		int m = Math.min(initialCharges() + level(), 10);
		if (m != maxCharges){
			maxCharges = m;
			if (curCharges > maxCharges) curCharges = maxCharges;
		}
	}

	/** Called by ArcaneCharger every turn. */
	public void recharge(){
		if (!isMagic() || curCharges >= maxCharges){
			if (curCharges >= maxCharges) partialCharge = 0f;
			return;
		}
		int missing = maxCharges - curCharges;
		float turns = 8f + 20f * (float)Math.pow(0.875f, missing);
		partialCharge += 1f / turns;
		while (partialCharge >= 1f && curCharges < maxCharges){
			partialCharge--;
			curCharges++;
		}
		if (curCharges >= maxCharges) partialCharge = 0f;
		updateQuickslot();
	}

	@Override
	public boolean collect(Bag container){
		if (super.collect(container)){
			if (isMagic() && container.owner instanceof Hero){
				ensureCharges();
				Buff.affect((Hero)container.owner, ArcaneCharger.class);
			}
			return true;
		}
		return false;
	}

	@Override
	public String status(){
		if (isMagic()){
			ensureCharges();
			return curCharges + "/" + maxCharges;
		}
		return super.status();
	}

	@Override
	public int damageRoll(Char owner){
		//A melee swing uses the same ranged/magic damage base, at a much lower ratio.
		if (owner instanceof Hero){
			return Math.max(1, Math.round(castDamageRoll((Hero)owner) * MELEE_DAMAGE_FACTOR));
		}
		return Math.max(1, Math.round(super.damageRoll(owner) * MELEE_DAMAGE_FACTOR));
	}

	private int castDamageRoll(Hero owner){
		//Ranged/magic strikes do not inherit MeleeWeapon's excess-strength bonus,
		//and magic weapons are tuned down slightly relative to physical weapons.
		int dmg = Hero.heroDamageIntRange(min(), max());
		dmg = augment.damageFactor(dmg);
		if (prefix != null) dmg = Math.round(dmg * prefix.damage);
		if (isMagic()) dmg = Math.round(dmg * MAGIC_DAMAGE_FACTOR);
		return Math.max(1, dmg);
	}

	private int castInfoDamage(int base){
		int dmg = augment.damageFactor(base);
		if (isMagic()) dmg = Math.round(dmg * MAGIC_DAMAGE_FACTOR);
		return Math.max(1, dmg);
	}

	@Override
	public int min(int lvl){ return tier + lvl; }

	@Override
	public int max(int lvl){ return def.spdMax + lvl*(tier+1); }

	@Override
	public int STRReq(int lvl){
		return Mahoraga.strengthRequirement(this, Weapon.STRReq(tier, lvl));
	}

	@Override
	public String name(){
		String n = Messages.get("items.weapon.cast." + key + ".name");
		return prefix == null ? n : prefix.name() + " " + n;
	}

	@Override
	public String desc(){ return Messages.get("items.weapon.cast." + key + ".desc"); }

	@Override
	public String statsInfo(){
		String stats = Messages.get("items.weapon.cast." + key + ".stats");
		if (!isMagic()) stats += "\n\n" + Messages.get(this, "close_range_note");
		return stats + "\n\n" + Messages.get(this, "melee_note");
	}

	@Override
	public String info(){
		String info = super.info();
		boolean known = levelKnown;
		int minInfo = castInfoDamage(min());
		int maxInfo = castInfoDamage(max());
		int minOld = augment.damageFactor(min());
		int maxOld = augment.damageFactor(max());
		if (prefix != null){
			minInfo = Math.round(minInfo * prefix.damage);
			maxInfo = Math.round(maxInfo * prefix.damage);
			minOld = Math.round(minOld * prefix.damage);
			maxOld = Math.round(maxOld * prefix.damage);
		}
		String oldStats = known
				? Messages.get(MeleeWeapon.class, "stats_known", tier, minOld, maxOld, STRReq())
				: Messages.get(MeleeWeapon.class, "stats_unknown", tier, min(0), max(0), STRReq(0));
		String newStats = known
				? Messages.get(this, isMagic() ? "stats_known_magic" : "stats_known_ranged", tier, minInfo, maxInfo, STRReq())
				: Messages.get(this, isMagic() ? "stats_unknown_magic" : "stats_unknown_ranged", tier, castInfoDamage(min(0)), castInfoDamage(max(0)), STRReq(0));
		if (info.contains(oldStats)) info = info.replace(oldStats, newStats);
		//Cast damage does not use the melee excess-strength bonus.
		if (Dungeon.hero != null && Dungeon.hero.STR() > STRReq()){
			info = info.replace(" " + Messages.get(Weapon.class, "excess_str",
					Dungeon.hero.STR() - STRReq()), "");
		}
		return info;
	}

	@Override
	public int targetingPos(Hero user, int dst){
		//Like the Spirit Bow, auto-aim uses the first collision cell along the shot path.
		return new Ballistica(user.pos, dst, Ballistica.PROJECTILE).collisionPos;
	}

	@Override
	public String abilityInfo(){ return ""; }

	private boolean equipped(){
		return Dungeon.hero != null && isEquipped(Dungeon.hero);
	}

	@Override
	public String defaultAction(){ return equipped() ? AC_FIRE : AC_EQUIP; }

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_ABILITY);
		if (isEquipped(hero)) actions.add(AC_FIRE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero){
		if (AC_FIRE.equals(action)){
			return Messages.upperCase(Messages.get(this, "magic".equals(def.kind) ? "cast" : "fire"));
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action){
		if (AC_FIRE.equals(action)){
			if (!isEquipped(hero)){
				GLog.w(Messages.get(this, "must_equip"));
				return;
			}
			boolean freeCast = isMagic() && Mahoraga.isAttackFullyAdapted(hero, this);
			ensureCharges();
			if (isMagic() && !freeCast && curCharges <= 0){
				GLog.w(Messages.get(this, "fizzles"));
				return;
			}
			if (isMagic() && hero.buff(ArcaneCharger.class) == null){
				Buff.affect(hero, ArcaneCharger.class);
			}
			curUser = hero;
			curItem = this;
			GameScene.selectCell(fireListener);
			return;
		}
		super.execute(hero, action);
	}

	private int shotCount(){
		switch (key){
			case "bee_gun":
				return 3;
			case "wasp_gun":
				return 2 + Random.Int(3);
			case "daybloom_staff":
				return 4;
			case "mystic_bloom":
				return 3;
			case "shadowflame_hex_doll":
				return 3;
			case "bat_scepter":
				return 2 + Random.Int(2);
			case "poison_staff":
				return 3 + Random.Int(2);
			case "venom_staff":
				return 4 + Random.Int(4);
			case "nightglow":
				return 4;
			case "killing_deck":
				return 6;
			case "sky_fracture":
				return 3;
			case "tome_of_infinite_wisdom":
				return 4;
			case "razorpine":
				return 2 + Random.Int(3);
			case "bubble_gun":
				return 3;
			case "betsy_s_wrath":
				return 3;
			case "phantasm":
				return 4;
			case "eventide":
				return 4;
			case "phantom_phoenix":
				return 2;
			case "stellar_tune":
				return 2;
			case "sapphire_staff":
				return 2;
			case "piranha_gun":
				return 3;
			case "xenopopper":
				return 4 + Random.Int(2);
			case "shotgun":
				return 4 + Random.Int(2);
			case "quad_barrel_shotgun":
				return 8;
			case "boomstick":
				return 3 + Random.Int(2);
			case "tactical_shotgun":
				return 6;
			case "chlorophyte_shotbow":
				return 2 + Random.Int(2);
			case "clockwork_assault_rifle":
				return 3;
			case "laser_machinegun":
				return 2;
			case "flamethrower":
			case "elf_melter":
				return 5;
			default:
				return 1;
		}
	}

	private int bounceCount(){
		switch (key){
			case "water_bolt":
				return 4;
			case "flower_of_fire":
				return 5;
			case "cursed_flames":
				return 4;
			case "crystal_storm":
				return 20;
			case "crystal_serpent":
				return 3;
			case "flower_of_frost":
				return 7;
			case "magical_harp":
				return 20;
			case "candy_corn_rifle":
				return 4;
			case "staff_of_earth":
				return 5;
			case "pulse_bow":
				return 5;
			case "amber_staff":
				return 2;
			default:
				return 3;
		}
	}

	private int pierceCount(){
		switch (key){
			case "book_of_skulls":
			case "nightglow":
			case "spectre_staff":
			case "wasp_gun":
			case "bee_gun":
			case "magical_harp":
			case "staff_of_earth":
				return 2;
			case "flamelash":
			case "wand_of_frosting":
				return 1;
			case "rainbow_rod":
				return 2;
			case "shadowflame_hex_doll":
				return 2;
			case "razorblade_typhoon":
				return 99;
			case "wand_of_sparking":
				return 1;
			case "weather_pain":
				return 15;
			default:
				return 0;
		}
	}

	private void firePrismBeam(Hero user, int cell, int damage){
		Ballistica path = new Ballistica(user.pos, cell, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		PointF start = user.sprite.center();
		PointF end = DungeonTilemap.tileCenterToWorld(path.collisionPos);
		float dx = end.x - start.x, dy = end.y - start.y;
		float lenSq = dx*dx + dy*dy;
		final HashSet<Char> centerTargets = new HashSet<>();
		final HashSet<Char> sweptTargets = new HashSet<>();
		if (lenSq > 0.01f){
			float len = (float)Math.sqrt(lenSq);
			for (Char ch : Actor.chars()){
				if (ch == user || ch == null || !ch.isAlive() || ch.sprite == null || ch.alignment == user.alignment) continue;
				if (!Dungeon.level.heroFOV[ch.pos]) continue;
				PointF c = ch.sprite.center();
				float ex = c.x - start.x, ey = c.y - start.y;
				float t = (ex * dx + ey * dy) / lenSq;
				if (t < 0f || t > 1f) continue;
				float perp = Math.abs(ex * dy - ey * dx) / len;
				float halfWidth = TerrariaPrismBeam.SPREAD * t + 8f;
				if (perp > halfWidth) continue;
				if (new Ballistica(user.pos, ch.pos, Ballistica.STOP_SOLID).collisionPos != ch.pos) continue;
				if (perp <= 14f) centerTargets.add(ch); else sweptTargets.add(ch);
			}
		}
		final Hero attacker = user;
		final TerrariaCastWeapon weapon = this;
		final int fullDamage = damage;
		final int sweptDamage = Math.max(1, Math.round(damage * 0.35f));
		TerrariaPrismBeam beam = new TerrariaPrismBeam(start, end, () -> {
			for (Char ch : centerTargets){
				if (ch.isAlive()) TerrariaProjectiles.scheduleHit(weapon, attacker, ch, fullDamage);
			}
			for (Char ch : sweptTargets){
				if (ch.isAlive()) TerrariaProjectiles.scheduleHit(weapon, attacker, ch, sweptDamage);
			}
		});
		//Group is a Gizmo, not a Visual, so add it to the character layer
		if (user.sprite.parent != null) user.sprite.parent.add(beam);
	}

	private boolean arrowProjectile(){
		return ("bow".equals(def.arch) || "repeater".equals(def.arch))
				&& !"hellwing_bow".equals(key) && !"stake_launcher".equals(key);
	}

	private void applyProjectileRotation(TerrariaShot shot){
		//Terraria arrow sprites are actually drawn pointing down, while rockets, nails and
		//the machinegun laser are drawn pointing up.
		if (arrowProjectile()){
			shot.setRotationOffset((float)-Math.PI / 2f);
		} else if ("laser_machinegun".equals(key) || "celebration_mk2".equals(key)
				|| "snowman_cannon".equals(key) || "nail_gun".equals(key)
				|| "magic_dagger".equals(key)){
			shot.setRotationOffset((float)Math.PI / 2f);
		} else if ("unholy_trident".equals(key) || "sky_fracture".equals(key)){
			shot.setRotationOffset((float)Math.PI / 4f);
		} else if ("razorpine".equals(key)){
			shot.setRotationOffset((float)Math.PI / 2f);
		}
	}

	private void fireRain(Hero user, Char enemy, int cell, int damage, int count, boolean explode, float maxSize){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		for (int i = 0; i < count; i++){
			TerrariaShot shot = new TerrariaShot(asset, this, user, enemy, damage,
					TerrariaShot.Mode.FALL, false, explode, 0);
			applyProjectileRotation(shot);
			float x = target.x + (i - (count - 1) / 2f) * 18f + Random.Float(-4f, 4f);
			float y = target.y + Random.Float(-3f, 3f);
			shot.setFallTarget(x, y);
			shot.setMaxLife(10f);
			shot.setMaxSize(maxSize);
			shot.setSpeed(260f);
			GameScene.effect(shot);
		}
	}

	private void fireLunarFlare(Hero user, Char enemy, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		for (int i = 0; i < 3; i++){
			TerrariaShot shot = new TerrariaShot(asset, this, user, enemy, damage,
					TerrariaShot.Mode.STRAIGHT, false, true, 0);
			shot.setTrackTarget(enemy != null);
			//Terraria's flares start at scattered points in the sky and converge on the cursor.
			float sx = target.x + Random.Float(-90f, 90f);
			float sy = target.y - Random.Float(190f, 280f);
			shot.setStartPoint(sx, sy);
			shot.setTargetPoint(target.x + Random.Float(-16f, 16f),
					target.y + Random.Float(-16f, 16f));
			shot.setIgnoreWalls(true);
			shot.setStartDelay(i * 0.18f + Random.Float(0f, 0.10f));
			shot.setMaxLife(10f);
			shot.setMaxSize(28f);
			shot.setSpeed(360f);
			GameScene.effect(shot);
		}
	}

	private void fireParallel(Hero user, int cell, int damage, int count){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF start = user.sprite.center();
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		float dx = target.x - start.x, dy = target.y - start.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		float perpX = len > 0.01f ? -dy / len : 0f;
		float perpY = len > 0.01f ? dx / len : 1f;
		for (int i = 0; i < count; i++){
			float offset = (i - (count - 1) / 2f) * 8f;
			TerrariaShot shot = new TerrariaShot(asset, this, user, null, damage,
					TerrariaShot.Mode.STRAIGHT, true, def.explodes, 0);
			shot.setStartPoint(start.x + perpX * offset, start.y + perpY * offset);
			shot.setTargetPoint(target.x + perpX * offset, target.y + perpY * offset);
			shot.setMaxLife(10f);
			shot.setSpeed(360f);
			applyProjectileRotation(shot);
			GameScene.effect(shot);
		}
	}

	private void spawnExtra(Hero user, Char enemy, int cell, int damage, String asset,
							TerrariaShot.Mode mode, boolean explodes, float speed, float maxSize, float rotation){
		if (asset == null) return;
		TerrariaShot shot = new TerrariaShot(asset, this, user, enemy, damage, mode, true, explodes, 0);
		if (enemy == null){
			PointF target = DungeonTilemap.tileCenterToWorld(cell);
			shot.setTargetPoint(target.x, target.y);
		}
		shot.setMaxLife(10f);
		shot.setTargetRange(100f);
		shot.setSpeed(speed);
		if (maxSize > 0f) shot.setMaxSize(maxSize);
		if (rotation != 0f) shot.setRotationOffset(rotation);
		GameScene.effect(shot);
	}

	private void fireBeam(Hero user, int cell, int damage, int color, boolean throughWalls, int maxTargets){
		fireBeam(user, cell, damage, color, throughWalls, maxTargets, true);
	}

	private void fireBeam(Hero user, int cell, int damage, int color, boolean throughWalls, int maxTargets, boolean drawVisual){
		int flags = Ballistica.STOP_TARGET;
		if (!throughWalls) flags |= Ballistica.STOP_SOLID;
		Ballistica path = new Ballistica(user.pos, cell, flags);
		PointF start = user.sprite.center();
		PointF end = DungeonTilemap.tileCenterToWorld(path.collisionPos);
		if (drawVisual){
			GameScene.effect(new TerrariaBeam(start, end, color));
		}
		HashSet<Char> targets = new HashSet<>();
		for (int c : path.path){
			Char ch = Actor.findChar(c);
			if (ch == null || ch == user || !ch.isAlive() || ch.alignment == user.alignment) continue;
			targets.add(ch);
			if (maxTargets > 0 && targets.size() >= maxTargets) break;
		}
		for (Char ch : targets){
			TerrariaProjectiles.scheduleHit(this, user, ch, damage);
		}
	}

	private void fireCrystalVile(Hero user, int cell, int damage){
		Ballistica path = new Ballistica(user.pos, cell, Ballistica.STOP_TARGET);
		PointF start = user.sprite.center();
		PointF end = DungeonTilemap.tileCenterToWorld(path.collisionPos);
		fireBeam(user, cell, damage, 0xFF8BE9FF, true, 0, false);
		TerrariaVileSpike spike = new TerrariaVileSpike(start, end,
				TerrariaCastProjectileSprites.image("crystal_vile_shard"),
				"sprites/terraria_cast_projectiles/p_493_Crystal_Vile_Shard_Head_png.png");
		if (user.sprite.parent != null) user.sprite.parent.add(spike);
	}

	private ArrayList<Char> visibleEnemies(Hero user, int maxDist, int limit){
		ArrayList<Char> result = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch == user || ch == null || !ch.isAlive() || ch.sprite == null || ch.alignment == user.alignment) continue;
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			if (Dungeon.level.distance(user.pos, ch.pos) > maxDist) continue;
			if (new Ballistica(user.pos, ch.pos, Ballistica.STOP_SOLID).collisionPos != ch.pos) continue;
			result.add(ch);
			if (limit > 0 && result.size() >= limit) break;
		}
		return result;
	}

	private void fireMedusa(Hero user, int cell, int damage){
		ArrayList<Char> targets = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch == null || ch == user || !ch.isAlive() || ch.sprite == null || ch.alignment == user.alignment) continue;
			if (Dungeon.level.distance(user.pos, ch.pos) > 20) continue;
			targets.add(ch);
		}
		targets.sort((a, b) -> Integer.compare(Dungeon.level.distance(user.pos, a.pos),
				Dungeon.level.distance(user.pos, b.pos)));
		if (targets.isEmpty()){
			Char ch = Actor.findChar(cell);
			if (ch != null && ch != user && ch.alignment != user.alignment && ch.isAlive()){
				targets.add(ch);
			}
		}
		for (int i = 0; i < Math.min(3, targets.size()); i++){
			Char ch = targets.get(i);
			fireBeam(user, ch.pos, damage, 0xFFFFE14A, false, 1);
		}
	}

	private void fireArcSurge(Hero user, int cell, int damage){
		fireBeam(user, cell, damage, 0xFFFF5252, false, 0);
		for (Char ch : visibleEnemies(user, 20, 3)){
			fireBeam(user, ch.pos, damage, 0xFFFF5252, false, 1);
		}
	}

	private void fireToxicFlask(Hero user, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		TerrariaShot shot = new TerrariaShot(asset, this, user, null, damage,
				TerrariaShot.Mode.ARC, true, true, 0);
		shot.setTargetPoint(target.x, target.y);
		shot.setMaxLife(5f);
		shot.setMaxSize(12f);
		shot.setSpeed(180f);
		shot.setArcGravity(220f);
		GameScene.effect(shot);
	}

	private void fireAerialBane(Hero user, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		for (int i = 0; i < 6; i++){
			TerrariaShot shot = new TerrariaShot(asset, this, user, null, damage,
					TerrariaShot.Mode.ARC, true, true, 0);
			shot.setTargetPoint(target.x + Random.Float(-28f, 28f),
					target.y + Random.Float(-22f, 22f));
			shot.setMaxLife(5f);
			shot.setMaxSize(16f);
			shot.setSpeed(260f);
			shot.setArcGravity(180f);
			applyProjectileRotation(shot);
			GameScene.effect(shot);
		}
	}

	private void fireNebulaBlaze(Hero user, Char enemy, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		boolean ex = Random.Float() < 0.2f;
		TerrariaShot shot = new TerrariaShot(asset, this, user, enemy,
				ex ? damage * 3 : damage, TerrariaShot.Mode.HOMING, true, false, 0);
		if (enemy == null){
			PointF target = DungeonTilemap.tileCenterToWorld(cell);
			shot.setTargetPoint(target.x, target.y);
		}
		if (ex) shot.tint(0xFF4F8BFF);
		shot.setMaxLife(10f);
		shot.setTargetRange(100f);
		shot.setSpeed(ex ? 520f : 320f);
		shot.setMaxSize(ex ? 20f : 12f);
		GameScene.effect(shot);
	}

	private void fireChargedBlaster(Hero user, Char enemy, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		if (chargedBlasterStage < 6){
			TerrariaShot shot = new TerrariaShot(asset, this, user, enemy, damage,
					TerrariaShot.Mode.STRAIGHT, true, false, 0);
			if (enemy == null){
				PointF target = DungeonTilemap.tileCenterToWorld(cell);
				shot.setTargetPoint(target.x, target.y);
			}
			shot.setMaxLife(10f);
			shot.setTargetRange(100f);
			shot.setSpeed(300f);
			shot.setMaxSize(20f);
			GameScene.effect(shot);
			chargedBlasterStage++;
		} else if (chargedBlasterStage < 9){
			TerrariaShot shot = new TerrariaShot(asset, this, user, enemy, Math.round(damage * 2.5f),
					TerrariaShot.Mode.HOMING, true, false, 0);
			if (enemy == null){
				PointF target = DungeonTilemap.tileCenterToWorld(cell);
				shot.setTargetPoint(target.x, target.y);
			}
			shot.setPierce(99);
			shot.setMaxLife(10f);
			shot.setTargetRange(100f);
			shot.setSpeed(300f);
			shot.setMaxSize(30f);
			GameScene.effect(shot);
			chargedBlasterStage++;
		} else {
			fireBeam(user, cell, Math.round(damage * 1.5f), 0xFF58D8FF, false, 0);
			chargedBlasterStage = 0;
		}
	}

	private void fireNebulaArcanum(Hero user, Char enemy, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		GameScene.effect(new TerrariaNebulaOrb(asset, this, user, enemy, damage, target));
	}

	private void fireMagnetSphere(Hero user, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		GameScene.effect(new TerrariaMagnetSphere(asset, this, user, damage, target));
	}

	private void fireCelebrationMk2(Hero user, Char enemy, int cell, int damage){
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		int type = Random.Int(7);
		int count = type == 4 ? 2 : (type == 5 ? 3 : 1);
		int[] colors = {0xFFFF3B3B, 0xFFFF8C00, 0xFFFFD700, 0xFF32CD32,
				0xFF4169E1, 0xFF8A2BE2, 0xFFFF69B4};
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		for (int i = 0; i < count; i++){
			TerrariaShot.Mode mode = type == 1 ? TerrariaShot.Mode.ARC
					: (type == 3 ? TerrariaShot.Mode.HOMING : TerrariaShot.Mode.STRAIGHT);
			TerrariaShot shot = new TerrariaShot(asset, this, user, mode == TerrariaShot.Mode.HOMING ? enemy : null,
					damage, mode, true, true, 0);
			shot.tint(colors[type]);
			float ox = Random.Float(-20f, 20f), oy = Random.Float(-20f, 20f);
			if (mode == TerrariaShot.Mode.ARC || enemy == null){
				shot.setTargetPoint(target.x + ox, target.y + oy);
			}
			shot.setMaxLife(10f);
			shot.setTargetRange(100f);
			shot.setMaxSize(16f);
			shot.setSpeed(mode == TerrariaShot.Mode.ARC ? 220f : 360f);
			shot.setRotationOffset((float)Math.PI / 2f);
			if (mode == TerrariaShot.Mode.ARC) shot.setArcGravity(180f);
			if (type == 0) shot.setPierce(99);
			GameScene.effect(shot);
		}
	}

	private void fireAura(Hero user, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		Ballistica path = new Ballistica(user.pos, cell, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		PointF center = DungeonTilemap.tileCenterToWorld(path.collisionPos);
		GameScene.effect(new TerrariaAura(asset, this, user, damage, center));
	}

	private void fireRainbowGun(Hero user, int cell, int damage){
		Ballistica path = new Ballistica(user.pos, cell, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		PointF start = user.sprite.center();
		PointF end = DungeonTilemap.tileCenterToWorld(path.collisionPos);
		TerrariaRainbow rainbow = new TerrariaRainbow(start, end, this, user, damage);
		//Group is a Gizmo, not a Visual, so it goes in the character layer.
		if (user.sprite.parent != null) user.sprite.parent.add(rainbow);
	}

	private void fireClinger(Hero user, int cell, int damage){
		int top = cell;
		int width = Dungeon.level.width();
		for (int i = 0; i < 15; i++){
			int next = top - width;
			if (!Dungeon.level.insideMap(next) || Dungeon.level.solid[next]) break;
			top = next;
		}
		PointF start = DungeonTilemap.tileCenterToWorld(cell);
		PointF end = DungeonTilemap.tileCenterToWorld(top);
		GameScene.effect(new TerrariaPersistentLine(start, end, 0xFF58FF79, false, 8f, this, user, damage));
	}

	private void fireCloud(Hero user, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		Ballistica path = new Ballistica(user.pos, cell, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		PointF target = DungeonTilemap.tileCenterToWorld(path.collisionPos);
		GameScene.effect(new TerrariaRainCloud(asset, this, user, damage, target));
	}

	private void fireBetsyWrath(Hero user, int cell, int damage){
		String asset = TerrariaCastProjectileSprites.image(key);
		if (asset == null) return;
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		for (int i = 0; i < 3; i++){
			TerrariaShot shot = new TerrariaShot(asset, this, user, null, damage,
					TerrariaShot.Mode.ARC, true, true, 0);
			shot.setTargetPoint(target.x + Random.Float(-22f, 22f),
					target.y + Random.Float(-18f, 18f));
			shot.setMaxLife(5f);
			shot.setMaxSize(32f);
			shot.setSpeed(260f);
			shot.setArcGravity(180f);
			shot.setRotationOffset((float)Math.PI / 2f);
			GameScene.effect(shot);
		}
	}

	private void firePaintball(Hero user, int cell, int damage){
		PointF target = DungeonTilemap.tileCenterToWorld(cell);
		int baseColor = Random.Int(6);
		for (int i = 0; i < 3; i++){
			//A three-shot burst; the original cycles through multicolored paintballs.
			String asset = "sprites/terraria_cast_projectiles/paintball_" + ((baseColor + i * 2) % 6) + ".png";
			TerrariaShot shot = new TerrariaShot(asset, this, user, null, damage,
					TerrariaShot.Mode.ARC, true, false, 0);
			shot.setTargetPoint(target.x + Random.Float(-22f, 22f),
					target.y + Random.Float(-18f, 18f));
			shot.setMaxLife(2f);
			shot.setSpeed(220f);
			shot.setArcGravity(160f);
			GameScene.effect(shot);
		}
	}

	private void fireAquaStream(Hero user, int cell, int damage){
		Ballistica path = new Ballistica(user.pos, cell, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
		PointF start = user.sprite.center();
		PointF end = DungeonTilemap.tileCenterToWorld(path.collisionPos);
		GameScene.effect(new TerrariaWaterStream(start, end));
		for (int c : path.path){
			Char ch = Actor.findChar(c);
			if (ch != null && ch != user && ch.alignment != user.alignment && ch.isAlive()){
				TerrariaProjectiles.scheduleHit(this, user, ch, damage);
			}
		}
	}

	private void playUseSound(){
		if (def.sound != null && !def.sound.isEmpty()){
			Sample.INSTANCE.play(def.sound, 1f, Random.Float(0.95f, 1.05f));
		}
	}

	private void fireAt(Hero user, Char enemy, int cell){
		if (user == null || user.sprite == null) return;
		if (enemy != null && !enemy.isAlive()) enemy = null;
		if (enemy == null && cell == user.pos) return;
		if (isMagic()){
			boolean freeCast = Mahoraga.isAttackFullyAdapted(user, this);
			ensureCharges();
			if (!freeCast && curCharges <= 0){
				GLog.w(Messages.get(this, "fizzles"));
				return;
			}
			if (!freeCast) curCharges--;
			updateQuickslot();
		}
		playUseSound();
		user.sprite.zap(cell);

		//Too-heavy weapons reduce accuracy as well as attack speed. Ranged
		//weapons are also less accurate at point-blank range; cast attacks
		//have no melee hit-roll, so an inaccurate shot can go wide entirely.
		int targetCell = enemy != null ? enemy.pos : cell;
		boolean closeRanged = !isMagic() && Dungeon.level != null
				&& Dungeon.level.distance(user.pos, targetCell) <= CLOSE_RANGE;
		float accuracy = accuracyFactor(user, enemy);
		if (closeRanged) accuracy *= CLOSE_RANGE_ACCURACY;
		if (!Mahoraga.hitFullyAdapted(user)
				&& (closeRanged || STRReq() > user.STR())
				&& Random.Float() > Math.min(1f, accuracy)){
			if (Mahoraga.isActive(user)){
				Mahoraga mahoraga = user.buff(Mahoraga.class);
				if (mahoraga == null) mahoraga = Buff.affect(user, Mahoraga.class);
				if (mahoraga != null) mahoraga.adaptHit();
			}
			GLog.w(Messages.get(this, closeRanged ? "too_close_miss" : "too_heavy_miss"));
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}

		int damage = applyPrefixCrit(castDamageRoll(user));
		if ("aqua_scepter".equals(key)){
			fireAquaStream(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("last_prism".equals(key)){
			firePrismBeam(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("lunar_flare".equals(key)){
			fireLunarFlare(user, enemy, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("daedalus_stormbow".equals(key)){
			fireRain(user, enemy, cell, damage, 2 + Random.Int(3), false, 16f);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("blizzard_staff".equals(key)){
			fireRain(user, enemy, cell, damage, 4, false, 18f);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("meteor_staff".equals(key)){
			fireRain(user, enemy, cell, damage, 3, true, 24f);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("tsunami".equals(key)){
			fireParallel(user, cell, damage, 5);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("blood_rain_bow".equals(key)){
			fireRain(user, enemy, cell, damage, 1 + Random.Int(3), false, 16f);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("paintball_gun".equals(key)){
			firePaintball(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("golden_shower".equals(key)){
			fireBeam(user, cell, damage, 0xFFFFD34D, false, 5);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("heat_ray".equals(key)){
			fireBeam(user, cell, damage, 0xFFFFF176, false, 1);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("shadowbeam_staff".equals(key)){
			fireBeam(user, cell, damage, 0xFF9B4DFF, false, 0);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("life_drain".equals(key)){
			fireBeam(user, cell, damage, 0xFFFF3B5C, false, 0);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("vilethorn".equals(key)){
			fireBeam(user, cell, damage, 0xFF7CFF6B, true, 0);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("crystal_vile_shard".equals(key)){
			fireCrystalVile(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("nettle_burst".equals(key)){
			fireBeam(user, cell, damage, 0xFF5DF2A7, true, 0);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("nimbus_rod".equals(key) || "crimson_rod".equals(key)){
			fireCloud(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("betsy_s_wrath".equals(key)){
			fireBetsyWrath(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("medusa_head".equals(key)){
			fireMedusa(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("arc_surge".equals(key)){
			fireArcSurge(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("toxic_flask".equals(key)){
			fireToxicFlask(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("rainbow_gun".equals(key)){
			fireRainbowGun(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("clinger_staff".equals(key)){
			fireClinger(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("resonance_scepter".equals(key)){
			fireAura(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("magnet_sphere".equals(key)){
			fireMagnetSphere(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("celebration_mk2".equals(key)){
			fireCelebrationMk2(user, enemy, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("nebula_arcanum".equals(key)){
			fireNebulaArcanum(user, enemy, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("aerial_bane".equals(key)){
			fireAerialBane(user, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("nebula_blaze".equals(key)){
			fireNebulaBlaze(user, enemy, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		if ("charged_blaster_cannon".equals(key)){
			fireChargedBlaster(user, enemy, cell, damage);
			Invisibility.dispel();
			user.spendAndNext(delayFactor(user));
			return;
		}
		String asset = TerrariaCastProjectileSprites.image(key);
		TerrariaShot.Mode mode = TerrariaShot.Mode.STRAIGHT;
		int bounces = 0;
		if ("homing".equals(def.mode)){
			mode = TerrariaShot.Mode.HOMING;
		} else if ("bounce".equals(def.mode)){
			mode = TerrariaShot.Mode.BOUNCE;
			bounces = bounceCount();
		}

		if (asset != null){
			int count = shotCount();
			for (int i = 0; i < count; i++){
				//For spread volleys, do not bind a target pointer: each pellet must collide
				//with an enemy on its own. This makes the number of damage hits equal to the
				//number of pellets that actually land.
				boolean spreadVolley = count > 1;
				TerrariaShot shot = new TerrariaShot(asset, this, user, spreadVolley ? null : enemy,
						damage, mode, true, def.explodes, bounces);
				applyProjectileRotation(shot);
				shot.setPierce(pierceCount());
				if ("rainbow_rod".equals(key)){
					shot.setMaxSize(22f);
				} else if ("sky_fracture".equals(key)){
					shot.setMaxSize(32f);
				} else if ("unholy_trident".equals(key)){
					shot.setMaxSize(48f);
				} else if ("magic_dagger".equals(key)){
					shot.setMaxSize(24f);
				} else if ("bat_scepter".equals(key)){
					shot.setMaxSize(32f);
				} else if ("spectre_staff".equals(key)){
					shot.setMaxSize(24f);
				} else if ("shadowflame_hex_doll".equals(key)){
					shot.setMaxSize(32f);
					shot.setWave(18f, 9f);
				} else if ("razorblade_typhoon".equals(key)){
					shot.setMaxSize(32f);
				} else if ("weather_pain".equals(key)){
					shot.setMaxSize(48f);
				} else if ("razorpine".equals(key)){
					shot.setMaxSize(32f);
				} else if ("stellar_tune".equals(key)){
					shot.setMaxSize(32f);
					shot.setWave(18f, 9f);
					shot.setIgnoreWalls(true);
				} else if ("inferno_fork".equals(key)){
					shot.setMaxSize(32f);
				} else if ("pulse_bow".equals(key)){
					shot.setMaxSize(16f);
				} else if ("gray_zapinator".equals(key)){
					shot.setMaxSize(48f);
				} else if ("orange_zapinator".equals(key)){
					shot.setMaxSize(64f);
				}
				if (enemy == null || spreadVolley){
					com.watabou.utils.PointF target = enemy != null && enemy.sprite != null
							? enemy.sprite.center() : DungeonTilemap.tileCenterToWorld(cell);
					shot.setTargetPoint(target.x, target.y);
				}
				if ("boomstick".equals(key) || "shotgun".equals(key)
						|| "quad_barrel_shotgun".equals(key) || "tactical_shotgun".equals(key)){
					shot.setAngleSpread(Random.Float(-SHOTGUN_ANGLE_SPREAD, SHOTGUN_ANGLE_SPREAD));
				} else if (count > 1){
					//keep a swarm from stacking into a single visual projectile
					shot.setTargetOffset(Random.Float(-12f, 12f), Random.Float(-12f, 12f));
				}
				//ranged/magic weapons have no artificial target range limit
				shot.setMaxLife("weather_pain".equals(key) ? 9.5f
						: ("razorblade_typhoon".equals(key) ? 8f : 10f));
				shot.setTargetRange(100f);
				shot.setSpeed(360f);
				GameScene.effect(shot);
			}
		} else if (enemy != null) {
			TerrariaProjectiles.scheduleHit(this, user, enemy, damage);
		}

		if ("phantom_phoenix".equals(key)){
			phoenixCounter++;
			if (phoenixCounter % 3 == 0){
				spawnExtra(user, enemy, cell, damage * 2,
						"sprites/terraria_cast_projectiles/p_706_Phantom_Phoenix_projectile_animated_gif.png",
						TerrariaShot.Mode.STRAIGHT, true, 360f, 16f, 0f);
			}
		}
		if ("vortex_beater".equals(key)){
			vortexCounter++;
			if (vortexCounter % 3 == 0){
				spawnExtra(user, enemy, cell, damage + 20,
						"sprites/terraria_cast_projectiles/p_616_Vortex_Rocket_png.png",
						TerrariaShot.Mode.HOMING, true, 260f, 16f, (float)Math.PI / 2f);
			}
		}
		if ("eventide".equals(key)){
			spawnExtra(user, enemy, cell, damage * 2,
					"sprites/terraria_cast_projectiles/p_639_Twilight_Lance_png.png",
					TerrariaShot.Mode.STRAIGHT, false, 360f, 16f, 0f);
		}
		if ("phantasm".equals(key) && enemy != null){
			int extraDamage = Math.max(1, Math.round(damage * 0.3f));
			for (int i = 0; i < 3; i++){
				spawnExtra(user, enemy, cell, extraDamage,
						"sprites/terraria_cast_projectiles/p_631_Phantasm_Arrow_png.png",
						TerrariaShot.Mode.HOMING, false, 300f, 16f, (float)-Math.PI / 2f);
			}
		}

		Invisibility.dispel();
		user.spendAndNext(delayFactor(user));
	}

	private final CellSelector.Listener fireListener = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer cell){
			if (cell == null) return;
			Hero user = (Hero)curUser;
			//Aim at the selected cell directly. The projectile itself stops at walls/enemies,
			//so diagonal shots can still leave a wall corner instead of being pre-rejected by
			//Ballistica's orthogonal stepping.
			Char enemy = Actor.findChar(cell);
			if (enemy == user){
				GLog.w(Messages.get(TerrariaCastWeapon.this, "no_target"));
				return;
			}
			if (enemy != null && enemy.alignment == user.alignment) enemy = null;
			fireAt(user, enemy, cell);
		}

		@Override
		public String prompt(){
			return Messages.get(TerrariaCastWeapon.this, "prompt");
		}
	};

	@Override
	public void projectileHit(Char attacker, Char target, int damage){
		if (target == null || !target.isAlive()) return;
		TerrariaEffects.hit(target, isMagic());
		if (target.sprite != null){
			target.sprite.flash();
			if (attacker != null && attacker.sprite != null){
				target.sprite.bloodBurstA(attacker.sprite.center(), damage);
			}
			if (hitSound != null) Sample.INSTANCE.play(hitSound, 1f, hitSoundPitch);
		}
		target.damage(damage, isMagic() ? new TerrariaMagicDamage(key, attacker) : new TerrariaPhysicalDamage(key, attacker));
		applyPrefixKnockback(attacker, target);
		if (target.isAlive() && !def.debuff.isEmpty() && Random.Float() < def.debuffChance){
			applyDebuff(target);
		}
	}

	private void applyDebuff(Char defender){
		String d = def.debuff.toLowerCase(java.util.Locale.ROOT);
		float dur = def.debuffDur;
		switch (d){
			case "on fire!": case "burning": case "cursed inferno":
			case "shadowflame": case "daybroken": case "hellfire":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Burning.class).reignite(defender, dur); break;
			case "poisoned": case "venom": case "acid venom":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Poison.class).set(dur); break;
			case "frostburn": case "frostbite": case "chilled": case "frozen":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Chill.class, dur); break;
			case "confused":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Daze.class, dur); break;
			case "bleeding": case "blood butchered": case "hemorrhage":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Bleeding.class).set(dur); break;
			case "ichor": case "broken armor": case "betsy's curse":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Vulnerable.class, dur); break;
			case "slow": case "webbed": case "oozed": case "slime": case "spored": case "stinky":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Slow.class, dur); break;
			case "weak":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(defender, Weakness.class, dur); break;
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(KEY, key);
		bundle.put("cast_cur", curCharges);
		bundle.put("cast_max", maxCharges);
		bundle.put("cast_partial", partialCharge);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		key = bundle.getString(KEY);
		def = TerrariaCastCatalog.byKey(key);
		applyDef();
		if (bundle.contains("cast_max")){
			maxCharges = bundle.getInt("cast_max");
			curCharges = bundle.getInt("cast_cur");
			partialCharge = bundle.getFloat("cast_partial");
		} else {
			maxCharges = initialCharges();
			curCharges = maxCharges;
		}
	}

	public static class ArcaneCharger extends Buff {
		@Override
		public boolean act(){
			if (target instanceof Hero && target.buff(MagicImmune.class) == null){
				Hero hero = (Hero)target;
				for (Item item : hero.belongings){
					if (item instanceof TerrariaCastWeapon && ((TerrariaCastWeapon)item).isMagic()){
						((TerrariaCastWeapon)item).recharge();
					}
				}
			}
			spend(TICK);
			return true;
		}
	}
}