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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.watabou.utils.Callback;

/**
 * Terraria's other iconic starter weapon. Short, fast and famously bad at
 * hitting anything that isn't directly in front of the hero.
 */
public class CopperShortsword extends TerrariaWeapon {

	{
		image = ItemSpriteSheet.TERRARIA_COPPER_SHORTSWORD;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.35f;

		tier = 2;
		DLY = 0.75f; //very fast
		ACC = 1.1f;  //and surprisingly accurate
	}

	@Override
	public int max(int lvl) {
		return Math.round(3.5f*(tier+1)) + lvl*(tier+1); //11 base, down from 15
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Char enemy = validTarget(hero, target, this);
		if (enemy == null || !inMeleeRange(hero, enemy, this)){
			return;
		}

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);

				//three lightning-fast jabs, each much weaker than a regular swing
				for (int i = 0; i < 3 && enemy.isAlive(); i++){
					hero.attack(enemy, 0.5f, 0, Char.INFINITE_ACCURACY);
				}

				if (!enemy.isAlive()){
					onAbilityKill(hero, enemy);
				}

				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public String abilityInfo() {
		int lo = augment.damageFactor(Math.round(min()*0.5f));
		int hi = augment.damageFactor(Math.round(max()*0.5f));
		if (levelKnown){
			return Messages.get(this, "ability_desc", lo, hi);
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*0.5f), Math.round(max(0)*0.5f));
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		int lo = augment.damageFactor(Math.round(min(level)*0.5f));
		int hi = augment.damageFactor(Math.round(max(level)*0.5f));
		return lo + "-" + hi;
	}
}
