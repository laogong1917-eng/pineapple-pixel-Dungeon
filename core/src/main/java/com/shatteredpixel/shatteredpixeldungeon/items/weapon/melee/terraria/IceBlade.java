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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A shard of ancient ice, wrapped around a frozen blade.
 */
public class IceBlade extends TerrariaWeapon {

	{
		image = ItemSpriteSheet.TERRARIA_ICE_BLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.15f;

		tier = 2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (defender.isAlive() && Random.Float() < procChance(0.35f)){
			Buff.affect(defender, Chill.class, 6f);
			if (defender.sprite != null){
				defender.sprite.centerEmitter().burst(SnowParticle.FACTORY, 6);
			}
		}

		return damage;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		ArrayList<Char> targets = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9){
			int cell = hero.pos + i;
			if (!Dungeon.level.insideMap(cell)){
				continue;
			}
			Char ch = Actor.findChar(cell);
			if (ch != null && ch != hero && ch.alignment == Char.Alignment.ENEMY
					&& !hero.isCharmedBy(ch)){
				targets.add(ch);
			}
		}

		if (targets.isEmpty()){
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		hero.sprite.operate(hero.pos);
		beforeAbilityUsed(hero, null);

		Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.6f, 1.3f);
		for (int i : PathFinder.NEIGHBOURS9){
			int cell = hero.pos + i;
			if (Dungeon.level.insideMap(cell)){
				CellEmitter.get(cell).burst(SnowParticle.FACTORY, 5);
			}
		}

		for (Char ch : targets){
			ch.damage(Math.round(damageRoll(hero)*0.6f), this);
			if (ch.isAlive()){
				Buff.affect(ch, Chill.class, 5f);
			} else {
				onAbilityKill(hero, ch);
			}
		}

		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		if (levelKnown){
			return Messages.get(this, "ability_desc", Math.round(min()*0.6f), Math.round(max()*0.6f));
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*0.6f), Math.round(max(0)*0.6f));
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Math.round(min(level)*0.6f) + "-" + Math.round(max(level)*0.6f);
	}
}
