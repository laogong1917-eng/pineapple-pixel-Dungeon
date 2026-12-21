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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A blade of pure darkness from the edge of the world. It drinks the life of
 * whatever it cuts.
 */
public class NightsEdge extends TerrariaWeapon {

	{
		image = ItemSpriteSheet.TERRARIA_NIGHTS_EDGE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.8f;

		tier = 4;
		RCH = 2; //large sword
	}

	@Override
	public int max(int lvl) {
		return 5*(tier+1) + lvl*(tier+1); //25 base, the usual tier 4 amount
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (defender.isAlive() && Random.Float() < procChance(0.25f) && attacker.HP < attacker.HT){
			int heal = Math.min(Math.round(damage*0.4f), attacker.HT - attacker.HP);
			if (heal > 0){
				attacker.HP += heal;
				if (attacker.sprite != null){
					attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				}
			}
		}

		return damage;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		ArrayList<Char> targets = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = hero.pos + i;
			if (!Dungeon.level.insideMap(cell)){
				continue;
			}
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && !hero.isCharmedBy(ch)){
				targets.add(ch);
			}
		}

		if (targets.isEmpty()){
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		hero.sprite.attack(hero.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, null);
				AttackIndicator.target(targets.get(0));

				int healTotal = 0;
				for (Char ch : targets){
					if (hero.attack(ch, 0.8f, 0, Char.INFINITE_ACCURACY)){
						healTotal += 2 + buffedLvl();
						if (!ch.isAlive()){
							onAbilityKill(hero, ch);
						}
					}
				}

				healTotal = Math.min(healTotal, hero.HT - hero.HP);
				if (healTotal > 0){
					hero.HP += healTotal;
					hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healTotal), FloatingText.HEALING);
				}

				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public String abilityInfo() {
		int lo = augment.damageFactor(Math.round(min()*0.8f));
		int hi = augment.damageFactor(Math.round(max()*0.8f));
		int heal = levelKnown ? 2 + buffedLvl() : 2;
		if (levelKnown){
			return Messages.get(this, "ability_desc", lo, hi, heal);
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*0.8f), Math.round(max(0)*0.8f), heal);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		int lo = augment.damageFactor(Math.round(min(level)*0.8f));
		int hi = augment.damageFactor(Math.round(max(level)*0.8f));
		return lo + "-" + hi;
	}
}
