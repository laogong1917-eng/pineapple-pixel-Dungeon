/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * One generic, data-driven item class for the full Terraria melee weapon catalog.
 * The catalog (TerrariaCatalog) stores the per-weapon stats and archetype, this class
 * turns them into a normal Shattered Pixel Dungeon melee weapon.
 */
public class TerrariaMeleeWeapon extends TerrariaWeapon implements TerrariaProjectileUser {

	private static final String KEY = "terraria_key";

	private String key;
	private TerrariaCatalog.Def def;

	public TerrariaMeleeWeapon(){}

	public TerrariaMeleeWeapon(TerrariaCatalog.Def def){
		this.def = def;
		this.key = def.key;
		applyDef();
	}

	private void applyDef(){
		if (def == null){
			def = TerrariaCatalog.byKey(key);
		}
		if (def == null){
			def = TerrariaCatalog.ALL[0];
			key = def.key;
		}
		image = ItemSpriteSheet.TERRARIA_ITEM_START + def.sprite;
		tier = def.tier;
		DLY = def.dly;
		ACC = def.acc;
		RCH = def.rch;
		hitSound = "spear".equals(def.arch) ? Assets.Sounds.HIT_STAB : Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.85f + (def.sprite % 7) * 0.04f;
	}

	@Override
	public int min(int lvl){ return tier + lvl; }

	@Override
	public int max(int lvl){ return def.spdMax + lvl*(tier+1); }

	public String weaponKey(){ return key; }

	@Override
	public String name(){
		String n = Messages.get("items.weapon.terraria." + key + ".name");
		return prefix == null ? n : prefix.name() + " " + n;
	}

	@Override
	public String desc(){ return Messages.get("items.weapon.terraria." + key + ".desc"); }

	@Override
	public String statsInfo(){
		return Messages.get("items.weapon.terraria." + key + ".stats");
	}

	@Override
	public String targetingPrompt(){
		if ("yoyo".equals(def.arch)) return null;
		return Messages.get("items.weapon.terraria.archetype." + def.arch + ".prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target){
		switch (def.arch){
			case "broadsword":
				Sword.cleaveAbility(hero, target, 1, augment.damageFactor(5 + buffedLvl()), this);
				break;
			case "shortsword":
				doubleStab(hero, target);
				break;
			case "spear":
				thrust(hero, target);
				break;
			case "yoyo":
				spin(hero);
				break;
			case "flail":
				slam(hero, target);
				break;
			case "boomerang":
				throwWeapon(hero, target);
				break;
			default:
				Sword.cleaveAbility(hero, target, 1, augment.damageFactor(5 + buffedLvl()), this);
		}
	}

	private Char validEnemy(Hero hero, Integer target){
		if (target == null) return null;
		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(this, "ability_no_target"));
			return null;
		}
		hero.belongings.abilityWeapon = this;
		boolean canReach = hero.canAttack(enemy);
		hero.belongings.abilityWeapon = null;
		if (!canReach){
			GLog.w(Messages.get(this, "ability_target_range"));
			return null;
		}
		return enemy;
	}

	private void doubleStab(Hero hero, Integer target){
		Char enemy = validEnemy(hero, target);
		if (enemy == null) return;

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call(){
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				for (int i = 0; i < 2 && enemy.isAlive(); i++){
					hero.attack(enemy, 0.75f, 0, Char.INFINITE_ACCURACY);
				}
				if (!enemy.isAlive()) onAbilityKill(hero, enemy);
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	private void thrust(Hero hero, Integer target){
		Char enemy = validEnemy(hero, target);
		if (enemy == null) return;

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call(){
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				int oldPos = enemy.pos;
				if (hero.attack(enemy, 1.25f, 0, Char.INFINITE_ACCURACY)){
					if (enemy.isAlive() && enemy.pos == oldPos && !Pushing.pushingExistsForChar(enemy)){
						Ballistica trajectory = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
						trajectory = new Ballistica(trajectory.collisionPos,
								trajectory.path.get(trajectory.path.size()-1), Ballistica.PROJECTILE);
						WandOfBlastWave.throwChar(enemy, trajectory, 1, true, false, hero);
					} else if (!enemy.isAlive()){
						onAbilityKill(hero, enemy);
					}
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	private void spin(Hero hero){
		ArrayList<Char> targets = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9){
			int cell = hero.pos + i;
			if (!Dungeon.level.insideMap(cell)) continue;
			Char ch = Actor.findChar(cell);
			if (ch != null && ch != hero && ch.alignment == Char.Alignment.ENEMY && !hero.isCharmedBy(ch)){
				targets.add(ch);
			}
		}
		if (targets.isEmpty()){
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		hero.sprite.attack(hero.pos, new Callback() {
			@Override
			public void call(){
				beforeAbilityUsed(hero, null);
				for (Char ch : targets){
					if (hero.attack(ch, 0.75f, 0, Char.INFINITE_ACCURACY) && !ch.isAlive()){
						onAbilityKill(hero, ch);
					}
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	private void slam(Hero hero, Integer target){
		Char enemy = validEnemy(hero, target);
		if (enemy == null) return;

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call(){
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				if (hero.attack(enemy, 1.2f, 0, Char.INFINITE_ACCURACY)){
					if (enemy.isAlive()){
						Buff.affect(enemy, Daze.class, 3f);
					} else {
						onAbilityKill(hero, enemy);
					}
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	private void throwWeapon(Hero hero, Integer target){
		Char enemy = validEnemy(hero, target);
		if (enemy == null) return;
		if (Dungeon.level.distance(hero.pos, enemy.pos) > 5
				|| new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_SOLID).collisionPos != enemy.pos){
			GLog.w(Messages.get(this, "ability_target_range"));
			return;
		}

		beforeAbilityUsed(hero, enemy);
		AttackIndicator.target(enemy);
		playUseSound();
		hero.sprite.zap(enemy.pos);
		MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.LIGHT_MISSILE, hero.sprite, enemy.pos, null);
		TerrariaEffects.hit(enemy, false);
		enemy.damage(damageRoll(hero), this);
		if (!enemy.isAlive()){
			onAbilityKill(hero, enemy);
		}
		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo(){
		int lvl = levelKnown ? buffedLvl() : 0;
		int lo, hi;
		switch (def.arch){
			case "shortsword":
				lo = Math.round(min(lvl)*0.75f); hi = Math.round(max(lvl)*0.75f); break;
			case "spear":
				lo = Math.round(min(lvl)*1.25f); hi = Math.round(max(lvl)*1.25f); break;
			case "yoyo":
				lo = Math.round(min(lvl)*0.75f); hi = Math.round(max(lvl)*0.75f); break;
			case "flail":
				lo = Math.round(min(lvl)*1.2f); hi = Math.round(max(lvl)*1.2f); break;
			case "boomerang":
				lo = min(lvl); hi = max(lvl); break;
			default:
				lo = min(lvl) + 5 + lvl; hi = max(lvl) + 5 + lvl;
		}
		if (levelKnown){
			return Messages.get("items.weapon.terraria.archetype." + def.arch + ".ability_desc",
					augment.damageFactor(lo), augment.damageFactor(hi));
		} else {
			return Messages.get("items.weapon.terraria.archetype." + def.arch + ".typical_ability_desc",
					augment.damageFactor(lo), augment.damageFactor(hi));
		}
	}

	@Override
	public String upgradeAbilityStat(int level){
		int lo, hi;
		switch (def.arch){
			case "shortsword":
				lo = Math.round(min(level)*0.75f); hi = Math.round(max(level)*0.75f); break;
			case "spear":
				lo = Math.round(min(level)*1.25f); hi = Math.round(max(level)*1.25f); break;
			case "yoyo":
				lo = Math.round(min(level)*0.75f); hi = Math.round(max(level)*0.75f); break;
			case "flail":
				lo = Math.round(min(level)*1.2f); hi = Math.round(max(level)*1.2f); break;
			case "boomerang":
				lo = min(level); hi = max(level); break;
			default:
				lo = min(level) + 5 + level; hi = max(level) + 5 + level;
		}
		return augment.damageFactor(lo) + "-" + augment.damageFactor(hi);
	}

	private static final String[] SOUND_ITEM_1 = {Assets.Sounds.TERRARIA_ITEM_1};
	private static final String[] SOUND_ITEM_10 = {Assets.Sounds.TERRARIA_ITEM_10};
	private static final String[] SOUND_ITEM_15 = {Assets.Sounds.TERRARIA_ITEM_15};
	private static final String[] SOUND_ITEM_39 = {Assets.Sounds.TERRARIA_ITEM_39};
	private static final String[] SOUND_ITEM_71 = {Assets.Sounds.TERRARIA_ITEM_71};
	private static final String[] SOUND_ITEM_105 = {Assets.Sounds.TERRARIA_ITEM_105};
	private static final String[] SOUND_ITEM_174 = {Assets.Sounds.TERRARIA_ITEM_174};
	private static final String[] SOUND_GHASTLY = {Assets.Sounds.TERRARIA_GHASTLY_0, Assets.Sounds.TERRARIA_GHASTLY_1, Assets.Sounds.TERRARIA_GHASTLY_2};
	private static final String[] SOUND_MONK = {Assets.Sounds.TERRARIA_MONK_0, Assets.Sounds.TERRARIA_MONK_1, Assets.Sounds.TERRARIA_MONK_2, Assets.Sounds.TERRARIA_MONK_3};
	private static final String[] SOUND_SONIC = {Assets.Sounds.TERRARIA_SONIC_0, Assets.Sounds.TERRARIA_SONIC_1, Assets.Sounds.TERRARIA_SONIC_2};
	private static final String[] SOUND_SKY = {Assets.Sounds.TERRARIA_SKY_0, Assets.Sounds.TERRARIA_SKY_1, Assets.Sounds.TERRARIA_SKY_2, Assets.Sounds.TERRARIA_SKY_3};

	@Override
	public void playUseSound(){
		String[] sounds;
		switch (key){
			case "ghastly_glaive": sounds = SOUND_GHASTLY; break;
			case "ko_cannon": sounds = SOUND_ITEM_174; break;
			case "phaseblades":
			case "phasesabers": sounds = SOUND_ITEM_15; break;
			case "vampire_knives":
			case "scourge_of_the_corruptor": sounds = SOUND_ITEM_39; break;
			case "death_sickle": sounds = SOUND_ITEM_71; break;
			case "sleepy_octopod": sounds = SOUND_MONK; break;
			case "flying_dragon": sounds = SOUND_SONIC; break;
			case "golem_fist": sounds = SOUND_ITEM_10; break;
			case "sky_dragon_s_fury": sounds = SOUND_SKY; break;
			case "star_wrath": sounds = SOUND_ITEM_105; break;
			default: sounds = SOUND_ITEM_1; break;
		}
		Sample.INSTANCE.play(sounds[Random.Int(sounds.length)], 1f, Random.Float(0.95f, 1.05f));
	}

	/** How the weapon's projectile should behave; null means no projectile. */
	public String projectileKind(){
		switch (key){
			case "bee_keeper": return "bees";
			case "scourge_of_the_corruptor": return "eaters";
			case "vampire_knives": return "knives";
			case "flying_knife":
			case "shadowflame_knife": return "knife";
			case "meowmere": return "cats";
			case "star_wrath": return "stars";
			case "seedler": return "seedler";
			case "solar_eruption": return "whip";
			case "north_pole": return "snowflakes";
			case "flairon": return "bubbles";
			case "flower_pow": return "petals";
			case "the_horseman_s_blade": return "pumpkins";
			case "zenith": return "zenith";
			case "influx_waver": return "influx";
			case "christmas_tree_sword": return "christmas";
			case "sky_dragon_s_fury": return "sky";
			case "waffle_s_iron": return "volcano";
			case "death_sickle":
			case "ice_sickle": return "sickle";
			case "mandible_blade":
			case "stylish_scissors":
			case "paladin_s_hammer":
			case "possessed_hatchet": return "return";
			case "excalibur":
			case "bone_sword":
			case "blood_butcherer":
			case "muramasa":
			case "tentacle_spike":
			case "volcano":
			case "bladetongue": return null;
		}
		if ("yoyo".equals(def.arch)) return "yoyo";
		if ("boomerang".equals(def.arch)) return "boomerang";
		if ("flail".equals(def.arch)) return "flail";
		if ("spear".equals(def.arch)) return def.projectile ? "spear" : null;
		if (def.projectile) return "beam";
		return null;
	}

	/** Colour/particle style for magic-missile style projectiles. */
	public int missileType(){
		switch (key){
			case "death_sickle": case "shadowflame_knife": case "ghastly_glaive": return MagicMissile.SHADOW;
			case "ice_sickle": case "frostbrand": case "north_pole": case "beam_sword": return MagicMissile.FROST;
			case "volcano": case "waffle_s_iron": case "obsidian_swordfish": case "the_horseman_s_blade": return MagicMissile.FIRE;
			case "bladetongue": return MagicMissile.CORROSION;
			case "meowmere": return MagicMissile.RAINBOW;
			case "seedler": case "flower_pow": return MagicMissile.FOLIAGE;
			case "vampire_knives": return MagicMissile.SHAMAN_RED;
			case "scourge_of_the_corruptor": case "true_night_s_edge": case "muramasa": return MagicMissile.SHADOW;
		}
		String d = def.debuff.toLowerCase(java.util.Locale.ROOT);
		if (d.contains("frost") || d.contains("chill") || d.contains("frozen")) return MagicMissile.FROST;
		if (d.contains("fire") || d.contains("burn") || d.contains("cursed") || d.contains("shadowflame") || d.contains("hellfire")) return MagicMissile.FIRE;
		if (d.contains("poison") || d.contains("venom") || d.contains("acid")) return MagicMissile.POISON;
		if (d.contains("bleed") || d.contains("hemorrhage")) return MagicMissile.SHAMAN_RED;
		if (d.contains("slime") || d.contains("spored") || d.contains("webbed")) return MagicMissile.POISON;
		return MagicMissile.LIGHT_MISSILE;
	}

	/** Apply a projectile/aura hit to a target, including the weapon's on-hit effects. */
	public void projectileHit(Char attacker, Char target, int damage){
		if (target == null || !target.isAlive()) return;
		TerrariaEffects.hit(target, false);
		if (target.sprite != null){
			target.sprite.flash();
			if (attacker != null && attacker.sprite != null){
				target.sprite.bloodBurstA(attacker.sprite.center(), damage);
			}
			if (hitSound != null) Sample.INSTANCE.play(hitSound, 1f, hitSoundPitch);
		}
		target.damage(damage, this);
		applyPrefixKnockback(attacker, target);
		if (target.isAlive() && !def.debuff.isEmpty() && Random.Float() < def.debuffChance){
			applyDebuff(target);
		}
		if (def.lifesteal && attacker != null && attacker == Dungeon.hero && attacker.HP < attacker.HT){
			int heal = Math.min(Math.round(damage * 0.3f), attacker.HT - attacker.HP);
			if (heal > 0){
				attacker.HP += heal;
				if (attacker.sprite != null){
					attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				}
			}
		}
	}

	private void applyDebuff(Char defender){
		String d = def.debuff.toLowerCase(java.util.Locale.ROOT);
		float dur = def.debuffDur;
		switch (d){
			case "on fire!":
			case "burning":
			case "cursed inferno":
			case "shadowflame":
			case "daybroken":
			case "hellfire":
				Buff.affect(defender, Burning.class).reignite(defender, dur);
				break;
			case "poisoned":
			case "venom":
			case "acid venom":
				Buff.affect(defender, Poison.class).set(dur);
				break;
			case "frostburn":
			case "frostbite":
			case "chilled":
			case "frozen":
				Buff.affect(defender, Chill.class, dur);
				break;
			case "confused":
				Buff.affect(defender, Daze.class, dur);
				break;
			case "bleeding":
			case "blood butchered":
			case "hemorrhage":
				Buff.affect(defender, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding.class).set(dur);
				break;
			case "ichor":
			case "broken armor":
				Buff.affect(defender, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable.class, dur);
				break;
			case "slow":
			case "webbed":
			case "oozed":
			case "slime":
			case "spored":
			case "stinky":
				Buff.affect(defender, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow.class, dur);
				break;
			case "weak":
				Buff.affect(defender, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness.class, dur);
				break;
			default:
				//debuff exists in Terraria but has no direct SPD equivalent
				break;
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage){
		damage = super.proc(attacker, defender, damage);
		TerrariaEffects.hit(defender, false);

		//on-hit debuffs only make sense while the target is still alive,
		//but projectiles (e.g. Bee Keeper's bees) must still spawn on a killing blow
		if (defender.isAlive() && !def.debuff.isEmpty() && Random.Float() < def.debuffChance){
			applyDebuff(defender);
		}

		//Terraria weapon tooltip effects that map cleanly to SPD
		if (def.lifesteal && attacker == Dungeon.hero && attacker.HP < attacker.HT){
			int heal = Math.min(Math.round(damage*0.3f), attacker.HT - attacker.HP);
			if (heal > 0){
				attacker.HP += heal;
				attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
		}

		String projectile = projectileKind();
		if (projectile != null){
			TerrariaProjectiles.fire(this, attacker, defender, damage);
		}

		//Excalibur/True Excalibur have a wide aura that catches nearby enemies
		if ("excalibur".equals(key) || "true_excalibur".equals(key)){
			TerrariaProjectiles.aura(this, attacker, defender, damage);
		}

		return damage;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(KEY, key);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		key = bundle.getString(KEY);
		def = TerrariaCatalog.byKey(key);
		applyDef();
	}
}