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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Shared base for the Terraria weapon pack.
 *
 * These weapons are fully native Shattered Pixel Dungeon weapons: they use the
 * regular melee weapon tier/damage/strength rules and the Duelist weapon ability
 * system, and only add Terraria-flavoured on-hit effects and abilities.
 */
public abstract class TerrariaWeapon extends MeleeWeapon {

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		return super.proc(attacker, defender, damage);
	}

	/** Terraria item use sound, played when the hero swings this weapon. */
	public void playUseSound(){
		Sample.INSTANCE.play(Assets.Sounds.TERRARIA_ITEM_1, 1f, Random.Float(0.95f, 1.05f));
	}

	/**
	 * Chance for a Terraria weapon's innate on-hit effect.
	 * Upgrades improve the chance a little, but it is always capped.
	 */
	protected float procChance(float base){
		return Math.min(0.6f, base + 0.015f * buffedLvl());
	}

	/**
	 * Validates a targeted ability and returns the char standing on the target cell,
	 * or null (with a message) if the target is invalid.
	 */
	protected static Char validTarget(Hero hero, Integer target, MeleeWeapon wep){
		if (target == null){
			return null;
		}
		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]){
			GLog.w(Messages.get(wep, "ability_no_target"));
			return null;
		}
		return enemy;
	}

	/**
	 * Checks that the hero can actually hit the given char with this weapon,
	 * printing the regular "out of range" message if not.
	 */
	protected static boolean inMeleeRange(Hero hero, Char enemy, MeleeWeapon wep){
		hero.belongings.abilityWeapon = wep;
		boolean canReach = hero.canAttack(enemy);
		hero.belongings.abilityWeapon = null;
		if (!canReach){
			GLog.w(Messages.get(wep, "ability_target_range"));
		}
		return canReach;
	}

	/**
	 * Builds a beam that continues past its target so that piercing attacks can
	 * also hit enemies behind the first one. The beam still stops at walls and
	 * map edges.
	 */
	protected static Ballistica extendBeam(int from, int to, int extraTiles){
		Ballistica base = new Ballistica(from, to, Ballistica.STOP_SOLID);
		if (base.path.size() < 2){
			return base;
		}
		int last = base.path.get(base.path.size()-1);
		int step = last - base.path.get(base.path.size()-2);
		int far = last;
		for (int i = 0; i < extraTiles; i++){
			if (!Dungeon.level.insideMap(far + step)){
				break;
			}
			far += step;
		}
		if (far == last){
			return base;
		}
		return new Ballistica(from, far, Ballistica.STOP_SOLID);
	}

	/**
	 * Checks that a cell can be reached by a beam-like ability: it must be within
	 * maxDist, not solid, and have a clear line of sight.
	 */
	protected static boolean inBeamRange(Hero hero, int target, MeleeWeapon wep, int maxDist){
		if (Dungeon.level.distance(hero.pos, target) > maxDist
				|| Dungeon.level.solid[target]
				|| new Ballistica(hero.pos, target, Ballistica.STOP_SOLID).collisionPos != target){
			GLog.w(Messages.get(wep, "ability_target_range"));
			return false;
		}
		return true;
	}
}