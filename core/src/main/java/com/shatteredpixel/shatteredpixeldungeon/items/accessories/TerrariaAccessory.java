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

package com.shatteredpixel.shatteredpixeldungeon.items.accessories;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

import java.util.Locale;

/**
 * A passive Terraria-style accessory. Unlike magical-catalyst trinkets,
 * these are ordinary Terraria accessory items and can be transmuted.
 */
public class TerrariaAccessory extends Item {

	public enum Effect {
		SPEED, MAX_HP, DAMAGE, DAMAGE_TAKEN, ACCURACY, EVASION, ATTACK_SPEED, KNOCKBACK_IMMUNE, DEBUFF_RESIST,
		ON_DAMAGE_SPEED, ON_DAMAGE_CONFUSE, REGEN, LOW_HP_DR, FLIGHT, FLIGHT_TIME,
		ON_DAMAGE_BEES, BEE_BOOST, ON_DAMAGE_INVULN, DEBUFF_IMMUNE, FIRE_IMMUNE,
		JUMP, DASH, MIRROR,
		POTION_BOOST, SPELL_DAMAGE, WAND_RECHARGE, VIEW_RANGE,
		BONE_HELM, BONE_GLOVE, SPORE_SAC, CRIT_CHANCE,
		FALL_IMMUNE, FALL_RESIST,
		FIRE_GAUNTLET, MELEE_KNOCKBACK,
		SUMMON_DAMAGE, SUMMON_COUNT, SUMMON_KNOCKBACK
	}

	/** Temporary movement-speed boost from Panic Necklace-like effects. */
	public static class PanicSpeed extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		public float bonus = 0f;

		@Override
		public int icon(){
			return BuffIndicator.HASTE;
		}

		@Override
		public String name(){
			return Messages.get("items.terrariaaccessory.panic_speed_name");
		}

		@Override
		public String desc(){
			return Messages.get("items.terrariaaccessory.panic_speed_desc");
		}

		private static final String BONUS = "bonus";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put(BONUS, bonus);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			bonus = bundle.getFloat(BONUS);
		}
	}

	/**
	 * Persistent flight fuel for the hero. While active it keeps a Levitation buff alive
	 * and consumes one turn of fuel per hero turn. Turning it off keeps the remaining
	 * fuel; fuel recharges when the hero is standing on solid ground.
	 */
	public static class FlightFuel extends Buff {
		{
			type = buffType.POSITIVE;
			announced = false;
		}

		public int maxTurns = 0;
		public int turnsLeft = 0;
		public boolean active = false;

		public void activate(){
			if (turnsLeft <= 0) return;
			active = true;
			if (target != null && target.buff(Levitation.class) == null){
				Buff.affect(target, Levitation.class, 2f);
			}
		}

		public void deactivate(){
			active = false;
			if (target != null) Buff.detach(target, Levitation.class);
		}

		@Override
		public boolean act(){
			if (target != null && target.isAlive()){
				int max = TerrariaAccessory.flightTurns();
				if (max <= 0){
					deactivate();
					detach();
					return true;
				}
				if (active){
					turnsLeft--;
					if (turnsLeft <= 0){
						turnsLeft = 0;
						deactivate();
					} else if (target.buff(Levitation.class) == null){
						Buff.affect(target, Levitation.class, 2f);
					} else {
						Buff.prolong(target, Levitation.class, 2f);
					}
				} else if (turnsLeft < max && Dungeon.level != null
						&& !Dungeon.level.pit[target.pos]){
					//Terraria wings recharge their flight time when landing.
					turnsLeft = max;
				}
			}
			spend(TICK);
			return true;
		}

		@Override
		public void detach(){
			if (active) deactivate();
			super.detach();
		}

		private static final String MAX_TURNS = "max_turns";
		private static final String TURNS_LEFT = "turns_left";
		private static final String ACTIVE = "active";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			bundle.put(MAX_TURNS, maxTurns);
			bundle.put(TURNS_LEFT, turnsLeft);
			bundle.put(ACTIVE, active);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			maxTurns = bundle.getInt(MAX_TURNS);
			turnsLeft = bundle.getInt(TURNS_LEFT);
			active = bundle.getBoolean(ACTIVE);
		}
	}

	public static class Mod {
		public final Effect effect;
		public final float amount;

		public Mod( Effect effect, float amount ){
			this.effect = effect;
			this.amount = amount;
		}
	}

	public static class Def {
		public final String key;
		public final int image;
		public final int rarity;
		public final Mod[] mods;

		public Def( String key, int image, int rarity, Mod... mods ){
			this.key = key;
			this.image = image;
			this.rarity = rarity;
			this.mods = mods;
		}
	}

	private static final String KEY = "accessory";
	private Def def;

	public static final String AC_EQUIP = EquipableItem.AC_EQUIP;
	public static final String AC_UNEQUIP = EquipableItem.AC_UNEQUIP;

	private static final float PANIC_DURATION = 2f;
	private static final float PANIC_MAX_BONUS = 0.3f;
	private static final float JUMP_COOLDOWN = 5f;
	private static final float MIRROR_COOLDOWN = 20f;
	private static final float BONE_HELM_COOLDOWN = 3f;
	private static final float SPORE_SAC_COOLDOWN = 3f;

	public static class JumpCooldown extends FlavourBuff {
		{ announced = false; }
	}

	public static class MirrorCooldown extends FlavourBuff {
		{ announced = false; }
	}

	public static class BoneHelmCooldown extends FlavourBuff {
		{ announced = false; }
	}

	public static class SporeSacCooldown extends FlavourBuff {
		{ announced = false; }
	}

	{
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	public TerrariaAccessory(){}

	public TerrariaAccessory( Def def ){
		this.def = def;
		this.image = def.image;
	}

	@Override
	public boolean isSimilar( Item item ){
		return item instanceof TerrariaAccessory
				&& def != null
				&& ((TerrariaAccessory)item).def != null
				&& def.key.equals(((TerrariaAccessory)item).def.key);
	}

	public String accessoryKey(){
		return def == null ? super.name() : def.key;
	}

	@Override
	public String name(){
		if (def == null) return super.name();
		return Messages.get("items.terrariaaccessory." + def.key + ".name");
	}

	private String officialDesc(){
		return def == null
				? super.desc()
				: Messages.get("items.terrariaaccessory." + def.key + ".desc");
	}

	@Override
	public String desc(){
		String text = officialDesc();
		String stats = statsDesc(text);
		return stats.length() == 0 ? text : text + "\n" + stats;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(isEquipped(hero) ? AC_UNEQUIP : AC_EQUIP);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (AC_EQUIP.equals(action)) return Messages.get("items.terrariaaccessory.ac_equip");
		if (AC_UNEQUIP.equals(action)) return Messages.get("items.terrariaaccessory.ac_unequip");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		if (AC_EQUIP.equals(action)){
			super.execute(hero, action);
			if (equip(hero)){
				hero.spendAndNext(1f);
			} else {
				GLog.w(Messages.get("items.terrariaaccessory.no_slot"));
			}
			return;
		}
		if (AC_UNEQUIP.equals(action)){
			super.execute(hero, action);
			if (unequip(hero)){
				hero.spendAndNext(1f);
			} else {
				GLog.w(Messages.get("items.terrariaaccessory.backpack_full"));
			}
			return;
		}
		super.execute(hero, action);
	}

	@Override
	public boolean isEquipped( Hero hero ){
		if (hero == null || hero.belongings == null) return false;
		for (TerrariaAccessory accessory : hero.belongings.accessories){
			if (accessory == this) return true;
		}
		return false;
	}

	public boolean equip( Hero hero ){
		if (hero == null || hero.belongings == null || isEquipped(hero)) return false;
		Belongings belongings = hero.belongings;
		int slot = -1;
		for (int i = 0; i < Belongings.ACCESSORY_SLOTS; i++){
			if (belongings.accessories[i] == null){
				slot = i;
				break;
			}
		}
		if (slot < 0) return false;
		belongings.accessories[slot] = this;
		detachAll(belongings.backpack);
		hero.updateHT(false);
		refreshFlight(hero);
		refreshVision(hero);
		return true;
	}

	public boolean unequip( Hero hero ){
		if (hero == null || hero.belongings == null) return false;
		Belongings belongings = hero.belongings;
		for (int i = 0; i < Belongings.ACCESSORY_SLOTS; i++){
			if (belongings.accessories[i] == this){
				belongings.accessories[i] = null;
				if (!collect(belongings.backpack)){
					belongings.accessories[i] = this;
					return false;
				}
				hero.updateHT(false);
				refreshFlight(hero);
				refreshVision(hero);
				return true;
			}
		}
		return false;
	}

	private static void refreshVision( Hero hero ){
		if (hero != Dungeon.hero || Dungeon.level == null || !(Game.scene() instanceof GameScene)) return;
		Dungeon.observe();
		GameScene.updateFog();
	}

	@Override
	public int value(){
		return def == null ? 0 : 5000 * Math.max(1, def.rarity);
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean collect( Bag container ){
		boolean result = super.collect(container);
		if (result && Dungeon.hero != null) Dungeon.hero.updateHT(false);
		return result;
	}

	@Override
	protected void onDetach(){
		super.onDetach();
		if (Dungeon.hero != null) Dungeon.hero.updateHT(false);
	}

	public String statsDesc(){
		return statsDesc(officialDesc());
	}

	private String statsDesc( String official ){
		if (def == null || def.mods.length == 0) return "";
		StringBuilder sb = new StringBuilder();
		for (Mod mod : def.mods){
			if (mod.effect == Effect.FIRE_GAUNTLET || mod.effect == Effect.MELEE_KNOCKBACK) continue;
			if (mod.effect == Effect.SUMMON_DAMAGE && official != null && hasPercent(official, Math.round(mod.amount * 100f))) continue;
			String line;
			if (mod.effect == Effect.KNOCKBACK_IMMUNE || mod.effect == Effect.DEBUFF_IMMUNE || mod.effect == Effect.FIRE_IMMUNE
					|| mod.effect == Effect.JUMP || mod.effect == Effect.DASH || mod.effect == Effect.MIRROR
					|| mod.effect == Effect.BONE_HELM || mod.effect == Effect.BONE_GLOVE || mod.effect == Effect.SPORE_SAC
					|| mod.effect == Effect.FALL_IMMUNE || mod.effect == Effect.SUMMON_KNOCKBACK){
				line = Messages.get("items.terrariaaccessory.effect_" + mod.effect.name().toLowerCase(Locale.ROOT));
			} else {
				boolean countOnly = mod.effect == Effect.MAX_HP || mod.effect == Effect.FLIGHT || mod.effect == Effect.FLIGHT_TIME
						|| mod.effect == Effect.ON_DAMAGE_BEES || mod.effect == Effect.ON_DAMAGE_INVULN
						|| mod.effect == Effect.SUMMON_COUNT;
				int amount = countOnly ? Math.round(mod.amount) : Math.round(mod.amount * 100f);
				// The official text already states this percentage; don't print a second, potentially conflicting line.
				if (!countOnly && hasPercent(official, amount)) continue;
				line = Messages.get("items.terrariaaccessory.effect_" + mod.effect.name().toLowerCase(Locale.ROOT), amount);
			}
			if (sb.length() > 0) sb.append('\n');
			sb.append(line);
		}
		return sb.toString();
	}

	private static boolean hasPercent( String text, int amount ){
		if (text == null || text.isEmpty()) return false;
		String token = amount + "%";
		int idx = 0;
		while ((idx = text.indexOf(token, idx)) >= 0){
			if (idx == 0 || !Character.isDigit(text.charAt(idx - 1))) return true;
			idx += token.length();
		}
		return false;
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		if (def != null) bundle.put(KEY, def.key);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		def = TerrariaAccessoryCatalog.byKey(bundle.getString(KEY));
		if (def != null) image = def.image;
	}

	// ---------------------------------------------------------------------
	// Shared bonuses for the current hero. Accessories are passive while held.
	// ---------------------------------------------------------------------

	public static float sum( Effect effect ){
		if (Dungeon.hero == null || Dungeon.hero.belongings == null) return 0f;
		float total = 0f;
		for (TerrariaAccessory accessory : Dungeon.hero.belongings.accessories){
			if (accessory == null || accessory.def == null) continue;
			for (Mod mod : accessory.def.mods){
				if (mod.effect == effect) total += mod.amount;
			}
		}
		return total;
	}

	public static float damageMultiplier(){
		return 1f + sum(Effect.DAMAGE);
	}

	public static float damageTakenMultiplier(){
		float reduction = sum(Effect.DAMAGE_TAKEN);
		if (Dungeon.hero != null && Dungeon.hero.HP <= Dungeon.hero.HT / 2f){
			reduction += sum(Effect.LOW_HP_DR);
		}
		return Math.max(0.1f, 1f - reduction);
	}

	public static float regenMultiplier( Char target ){
		if (target == null || target != Dungeon.hero) return 1f;
		return 1f + sum(Effect.REGEN);
	}

	public static float triggerSpeedMultiplier( Char target ){
		if (target == null) return 1f;
		PanicSpeed buff = target.buff(PanicSpeed.class);
		return buff == null ? 1f : 1f + buff.bonus;
	}

	public static int flightTurns(){
		float base = sum(Effect.FLIGHT);
		if (base <= 0f) return 0;
		return Math.max(0, Math.round(base + sum(Effect.FLIGHT_TIME)));
	}

	private static void syncFlightFuel( FlightFuel fuel, int max ){
		if (max <= 0){
			fuel.deactivate();
			fuel.detach();
			return;
		}
		if (fuel.maxTurns == 0){
			fuel.maxTurns = max;
			fuel.turnsLeft = max;
			return;
		}
		if (fuel.maxTurns != max){
			int diff = max - fuel.maxTurns;
			fuel.maxTurns = max;
			fuel.turnsLeft = Math.max(0, Math.min(max, fuel.turnsLeft + diff));
		}
	}

	public static void refreshFlight( Char target ){
		if (target == null || target != Dungeon.hero) return;
		int max = flightTurns();
		FlightFuel fuel = target.buff(FlightFuel.class);
		if (max <= 0){
			if (fuel != null) syncFlightFuel(fuel, 0);
			return;
		}
		if (fuel != null) syncFlightFuel(fuel, max);
	}

	/** Turns levitation on/off for the current flight charge. */
	public static void toggleFlight( Char target ){
		if (target == null || target != Dungeon.hero) return;
		int max = flightTurns();
		if (max <= 0) return;
		FlightFuel fuel = Buff.affect(target, FlightFuel.class);
		syncFlightFuel(fuel, max);
		if (fuel.turnsLeft <= 0) return;
		if (fuel.active) fuel.deactivate();
		else fuel.activate();
	}


	public static boolean jumpAbility(){
		return sum(Effect.JUMP) > 0f;
	}

	public static boolean dashAbility(){
		return sum(Effect.DASH) > 0f;
	}

	public static boolean mirrorAbility(){
		return sum(Effect.MIRROR) > 0f;
	}

	public static float jumpCooldown(){
		return cooldown(JumpCooldown.class);
	}

	public static float mirrorCooldown(){
		return cooldown(MirrorCooldown.class);
	}

	private static float cooldown( Class<? extends Buff> type ){
		if (Dungeon.hero == null) return 0f;
		Buff buff = Dungeon.hero.buff(type);
		return buff == null ? 0f : buff.cooldown();
	}

	public static void startJump(){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive() || !Dungeon.hero.ready) return;
		if (!jumpAbility()) return;
		if (Dungeon.hero.rooted){
			GLog.w(Messages.get("items.terrariaaccessory.jump_rooted"));
			return;
		}
		float cd = jumpCooldown();
		if (cd > 0f){
			GLog.w(Messages.get("items.terrariaaccessory.jump_cooldown", Math.round(cd)));
			return;
		}
		GameScene.selectCell(jumpTargeter);
	}

	private static final CellSelector.Listener jumpTargeter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ){
			Hero hero = Dungeon.hero;
			if (cell == null || hero == null || !hero.isAlive()) return;
			if (cell == hero.pos) return;
			if (Dungeon.level.distance(hero.pos, cell) > 2){
				GLog.w(Messages.get("items.terrariaaccessory.jump_too_far"));
				return;
			}
			if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell] || Actor.findChar(cell) != null){
				GLog.w(Messages.get("items.terrariaaccessory.jump_blocked"));
				return;
			}
			Ballistica route = new Ballistica(hero.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
			if (route.collisionPos == null || route.collisionPos.intValue() != cell.intValue()){
				GLog.w(Messages.get("items.terrariaaccessory.jump_blocked"));
				return;
			}
			hero.busy();
			hero.sprite.jump(hero.pos, cell, new Callback() {
				@Override
				public void call(){
					hero.move(cell);
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
					GameScene.updateFog();
					Buff.affect(hero, JumpCooldown.class, JUMP_COOLDOWN);
					hero.spendAndNext(Actor.TICK);
				}
			});
		}

		@Override
		public String prompt(){
			return Messages.get("items.terrariaaccessory.jump_prompt");
		}
	};

	public static void startDash(){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive() || !Dungeon.hero.ready) return;
		if (!dashAbility()) return;
		GameScene.selectCell(dashTargeter);
	}

	private static final CellSelector.Listener dashTargeter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ){
			Hero hero = Dungeon.hero;
			if (cell == null || hero == null || !hero.isAlive()) return;
			Char target = Actor.findChar(cell);
			if (!(target instanceof Mob) || target == hero || target.alignment != Char.Alignment.ENEMY){
				GLog.w(Messages.get("items.terrariaaccessory.dash_no_target"));
				return;
			}
			if (Dungeon.level.distance(hero.pos, target.pos) <= 1){
				GLog.w(Messages.get("items.terrariaaccessory.dash_too_close"));
				return;
			}
			if (!Dungeon.level.heroFOV[target.pos]){
				GLog.w(Messages.get("items.terrariaaccessory.dash_no_target"));
				return;
			}
			Ballistica route = new Ballistica(hero.pos, target.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
			if (route.collisionPos != target.pos){
				GLog.w(Messages.get("items.terrariaaccessory.dash_blocked"));
				return;
			}
			dashTo(hero, target);
		}

		@Override
		public String prompt(){
			return Messages.get("items.terrariaaccessory.dash_prompt");
		}
	};

	private static void dashTo( Hero hero, Char target ){
		int oldPos = target.pos;
		int dmg = Math.max(1, Math.round(hero.damageRoll() * 0.6f));
		target.damage(dmg, hero);

		Ballistica path = new Ballistica(hero.pos, oldPos, Ballistica.MAGIC_BOLT);
		if (path.dist < 1) return;
		int step = oldPos - path.path.get(path.dist - 1);

		int knockDest = oldPos;
		if (target.isAlive() && !target.rooted && !target.properties().contains(Char.Property.IMMOVABLE)){
			for (int i = 1; i <= 2; i++){
				int np = oldPos + step * i;
				if (Dungeon.level.insideMap(np) && Dungeon.level.passable[np] && Actor.findChar(np) == null){
					knockDest = np;
				} else {
					break;
				}
			}
		}
		if (knockDest != oldPos){
			target.pos = knockDest;
			if (target.sprite != null) target.sprite.place(knockDest);
			Dungeon.level.occupyCell(target);
			Dungeon.observe();
			GameScene.updateFog();
		}

		int dest = oldPos;
		if (!canDashTo(dest)){
			dest = -1;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = oldPos + n;
				if (canDashTo(c)){
					dest = c;
					break;
				}
			}
		}

		if (dest >= 0 && dest != hero.pos){
			final int jumpDest = dest;
			hero.busy();
			hero.sprite.jump(hero.pos, jumpDest, 0.1f, 0.12f, new Callback() {
				@Override
				public void call(){
					hero.move(jumpDest);
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
					GameScene.updateFog();
					hero.spendAndNext(Actor.TICK);
				}
			});
		} else {
			hero.spendAndNext(Actor.TICK);
		}
	}

	private static boolean canDashTo( int cell ){
		return cell >= 0 && Dungeon.level.insideMap(cell)
				&& Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
				&& Actor.findChar(cell) == null;
	}

	public static void useMirror(){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive() || !Dungeon.hero.ready) return;
		if (!mirrorAbility()) return;
		Hero hero = Dungeon.hero;
		float cd = mirrorCooldown();
		if (cd > 0f){
			GLog.w(Messages.get("items.terrariaaccessory.mirror_cooldown", Math.round(cd)));
			return;
		}
		int entrance = Dungeon.level.entrance();
		if (entrance < 0) return;

		int dest = entrance;
		if (Actor.findChar(dest) != null){
			dest = -1;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = entrance + n;
				if (canDashTo(c)){
					dest = c;
					break;
				}
			}
		}
		if (dest < 0 || !ScrollOfTeleportation.teleportToLocation(hero, dest)) return;

		Buff.affect(hero, MirrorCooldown.class, MIRROR_COOLDOWN);
		hero.spendAndNext(1f);
	}


	public static void onHeroAttack( Char target, int damage ){
		if (target == null || !target.isAlive() || damage <= 0 || Dungeon.hero == null) return;
		if (sum(Effect.BONE_GLOVE) > 0f && Random.Float() < 0.25f){
			int extra = Math.max(1, Math.round(damage * 0.3f));
			target.damage(extra, Dungeon.hero);
		}

		if (Dungeon.hero.belongings.attackingWeapon() instanceof MeleeWeapon && target.isAlive()){
			if (sum(Effect.FIRE_GAUNTLET) > 0f){
				Buff.affect(target, Burning.class);
			}
			if (sum(Effect.MELEE_KNOCKBACK) > 0f && !target.properties().contains(Char.Property.IMMOVABLE) && !target.rooted){
				Ballistica trajectory = new Ballistica(target.pos, target.pos + (target.pos - Dungeon.hero.pos), Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(target, trajectory, 1, true, false, Dungeon.hero);
			}
		}
	}

	public static float potionBoostMultiplier(){
		return 1f + sum(Effect.POTION_BOOST);
	}

	public static float spellDamageMultiplier(){
		return 1f + sum(Effect.SPELL_DAMAGE);
	}

	public static float wandRechargeMultiplier(){
		return 1f + sum(Effect.WAND_RECHARGE);
	}

	public static float critChance(){
		return sum(Effect.CRIT_CHANCE);
	}

	public static float visionRangeMultiplier(){
		return 1f + sum(Effect.VIEW_RANGE);
	}

	public static float summonDamageMultiplier(){
		return 1f + sum(Effect.SUMMON_DAMAGE);
	}

	public static boolean summonKnockback(){
		return sum(Effect.SUMMON_KNOCKBACK) > 0f;
	}

	public static boolean fallImmune(){
		return sum(Effect.FALL_IMMUNE) > 0f || sum(Effect.FALL_RESIST) >= 1f;
	}

	public static float fallDamageMultiplier(){
		return Math.max(0f, 1f - sum(Effect.FALL_RESIST));
	}

	/** Called after the hero actually loses HP to a hit. */
	public static void onHeroDamaged( Char target, int damage ){
		if (target == null || target != Dungeon.hero || damage <= 0) return;

		// Panic Necklace-likes are one shared temporary buff; multiple sources never stack.
		if (sum(Effect.ON_DAMAGE_SPEED) > 0f){
			PanicSpeed buff = Buff.affect(target, PanicSpeed.class, PANIC_DURATION);
			buff.bonus = PANIC_MAX_BONUS;
		}

		float confuse = sum(Effect.ON_DAMAGE_CONFUSE);
		if (confuse > 0f && Random.Float() < confuse && Dungeon.level != null){
			for (Char ch : Actor.chars()){
				if (ch != target && ch.alignment == Char.Alignment.ENEMY
						&& Dungeon.level.distance(ch.pos, target.pos) <= 2){
					Buff.affect(ch, Amok.class, 2f);
				}
			}
		}

		if (sum(Effect.BONE_HELM) > 0f && target.buff(BoneHelmCooldown.class) == null){
			boolean hit = false;
			for (Char ch : Actor.chars()){
				if (ch != target && ch.alignment == Char.Alignment.ENEMY
						&& Dungeon.level.distance(ch.pos, target.pos) <= 2){
					ch.damage(Math.max(1, Math.round(target.damageRoll() * 0.4f)), target);
					if (ch.isAlive()) Buff.prolong(ch, Weakness.class, 2f);
					hit = true;
				}
			}
			if (hit) Buff.affect(target, BoneHelmCooldown.class, BONE_HELM_COOLDOWN);
		}

		if (sum(Effect.SPORE_SAC) > 0f && target.buff(SporeSacCooldown.class) == null){
			boolean hit = false;
			for (Char ch : Actor.chars()){
				if (ch != target && ch.alignment == Char.Alignment.ENEMY
						&& Dungeon.level.distance(ch.pos, target.pos) <= 2){
					ch.damage(Math.max(1, Math.round(target.damageRoll() * 0.2f)), target);
					if (ch.isAlive()){
						Poison poison = Buff.affect(ch, Poison.class);
						if (poison != null) poison.set(3f);
					}
					hit = true;
				}
			}
			if (hit) Buff.affect(target, SporeSacCooldown.class, SPORE_SAC_COOLDOWN);
		}

		float invuln = sum(Effect.ON_DAMAGE_INVULN);
		if (invuln > 0f){
			Buff.prolong(target, Invulnerability.class, invuln);
		}

		float baseBees = sum(Effect.ON_DAMAGE_BEES);
		if (baseBees > 0f){
			int bees = Math.round(baseBees + sum(Effect.SUMMON_COUNT));
			for (int i = 0; i < Math.min(8, bees); i++){
				spawnAllyBee(target);
			}
		}
	}

	private static void spawnAllyBee( Char source ){
		if (Dungeon.level == null) return;
		int pos = -1;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = source.pos + n;
			if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c] && Actor.findChar(c) == null){
				pos = c;
				break;
			}
		}
		if (pos < 0) return;

		Bee bee = new AccessoryBee();
		bee.spawn(Dungeon.scalingDepth());
		bee.alignment = Char.Alignment.ALLY;
		float boost = 1f + sum(Effect.BEE_BOOST);
		bee.HT = Math.max(1, Math.round(bee.HT * boost));
		bee.HP = bee.HT;
		bee.pos = pos;
		GameScene.add(bee);
	}

	/** Bees summoned by accessories attack once, scale with hero level, then vanish. */
	public static class AccessoryBee extends Bee {
		@Override
		public int damageRoll(){
			int lvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
			int min = 1 + lvl / 2;
			int max = 3 + lvl;
			float boost = 1f + sum(Effect.BEE_BOOST);
			return Math.max(1, Math.round(Random.NormalIntRange(min, max) * boost));
		}

		@Override
		public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ){
			boolean hit = super.attack(enemy, dmgMulti, dmgBonus, accMulti);
			if (isAlive()) die(this);
			return hit;
		}
	}

	public static boolean fireImmune(){
		return sum(Effect.FIRE_IMMUNE) > 0f;
	}

	public static boolean debuffImmune( Char target ){
		return target != null && target == Dungeon.hero && sum(Effect.DEBUFF_IMMUNE) > 0f;
	}

	public static float speedMultiplier(){
		return 1f + sum(Effect.SPEED);
	}

	public static int maxHpBonus(){
		return Math.max(0, Math.round(sum(Effect.MAX_HP)));
	}

	public static float accuracyMultiplier(){
		return 1f + sum(Effect.ACCURACY);
	}

	public static float evasionMultiplier(){
		return 1f + sum(Effect.EVASION);
	}

	public static float attackDelayMultiplier(){
		return 1f / (1f + Math.max(0f, sum(Effect.ATTACK_SPEED)));
	}

	public static boolean knockbackImmune(){
		return sum(Effect.KNOCKBACK_IMMUNE) > 0f;
	}

	public static float debuffDurationMultiplier( Char target ){
		if (target != Dungeon.hero) return 1f;
		return Math.max(0.25f, 1f - sum(Effect.DEBUFF_RESIST));
	}
}
