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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A blade grown in the jungle, still dripping with venom.
 */
public class BladeOfGrass extends TerrariaWeapon {

	{
		image = ItemSpriteSheet.TERRARIA_BLADE_OF_GRASS;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 2;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (defender.isAlive() && Random.Float() < procChance(0.35f)){
			Buff.affect(defender, Poison.class).set(3f + buffedLvl()/2f);
			if (defender.sprite != null){
				defender.sprite.centerEmitter().burst(PoisonParticle.SPLASH, 5);
			}
		}

		return damage;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Char enemy = validTarget(hero, target, this);
		if (enemy == null || !inMeleeRange(hero, enemy, this)){
			return;
		}

		//every enemy around the main target gets caught in the vines too
		ArrayList<Char> targets = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9){
			int cell = enemy.pos + i;
			if (!Dungeon.level.insideMap(cell)){
				continue;
			}
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY
					&& !hero.isCharmedBy(ch) && !targets.contains(ch)){
				targets.add(ch);
			}
		}

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);

				CellEmitter.center(enemy.pos).burst(LeafParticle.GENERAL, 12);

				for (Char ch : targets){
					hero.attack(ch, ch == enemy ? 0.75f : 0.45f, 0, Char.INFINITE_ACCURACY);
					if (ch.isAlive()){
						Buff.affect(ch, Poison.class).set(5f + buffedLvl()/2f);
						if (ch.sprite != null){
							ch.sprite.centerEmitter().burst(PoisonParticle.SPLASH, 4);
						}
					} else {
						onAbilityKill(hero, ch);
					}
				}

				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public String abilityInfo() {
		if (levelKnown){
			return Messages.get(this, "ability_desc", Math.round(min()*0.75f), Math.round(max()*0.75f),
					Math.round(min()*0.45f), Math.round(max()*0.45f), 5 + buffedLvl()/2);
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*0.75f), Math.round(max(0)*0.75f),
					Math.round(min(0)*0.45f), Math.round(max(0)*0.45f), 5);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Math.round(min(level)*0.75f) + "-" + Math.round(max(level)*0.75f);
	}
}
