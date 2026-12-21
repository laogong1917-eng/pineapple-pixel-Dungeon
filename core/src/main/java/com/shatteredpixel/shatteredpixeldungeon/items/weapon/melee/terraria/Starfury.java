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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * A blade that calls down the fury of the night sky.
 */
public class Starfury extends TerrariaWeapon {

	private static final int STAR_RANGE = 6;

	{
		image = ItemSpriteSheet.TERRARIA_STARFURY;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;

		tier = 3;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (defender.isAlive() && Random.Float() < procChance(0.2f)){
			starStrike(defender.pos);
			defender.damage(Hero.heroDamageIntRange(2 + buffedLvl(), 5 + 2*buffedLvl()), this);
			if (defender.isAlive()){
				Buff.affect(defender, Daze.class, 2f);
			}
		}

		return damage;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Char enemy = validTarget(hero, target, this);
		if (enemy == null || !inBeamRange(hero, enemy.pos, this, STAR_RANGE)){
			return;
		}

		int starDmg = Math.round(damageRoll(hero)*1.5f);

		beforeAbilityUsed(hero, enemy);
		hero.sprite.zap(enemy.pos);
		starStrike(enemy.pos);

		enemy.damage(starDmg, this);
		if (enemy.isAlive()){
			Buff.affect(enemy, Daze.class, 3f);
		} else {
			onAbilityKill(hero, enemy);
		}

		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	//a star falls from the sky onto the given cell
	private void starStrike(int cell){
		PointF p = DungeonTilemap.raisedTileCenterToWorld(cell);
		GameScene.effect(new Beam.SunRay(new PointF(p.x, p.y - 80), p));
		CellEmitter.get(cell).burst(SparkParticle.FACTORY, 12);
		Sample.INSTANCE.play(Assets.Sounds.ZAP, 0.7f, 1.35f);
	}

	@Override
	public String abilityInfo() {
		int lo = augment.damageFactor(Math.round(min()*1.5f));
		int hi = augment.damageFactor(Math.round(max()*1.5f));
		if (levelKnown){
			return Messages.get(this, "ability_desc", lo, hi);
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*1.5f), Math.round(max(0)*1.5f));
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		int lo = augment.damageFactor(Math.round(min(level)*1.5f));
		int hi = augment.damageFactor(Math.round(max(level)*1.5f));
		return lo + "-" + hi;
	}
}
