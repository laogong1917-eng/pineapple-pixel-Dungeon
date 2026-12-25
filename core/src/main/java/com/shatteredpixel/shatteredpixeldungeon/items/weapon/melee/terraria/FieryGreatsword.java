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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * A sword forged in the lava of the underworld. It breathes fire.
 */
public class FieryGreatsword extends TerrariaWeapon {

	private static final int CONE_RANGE = 4;
	private static final int CONE_ANGLE = 60;

	{
		image = ItemSpriteSheet.TERRARIA_FIERY_GREATSWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.85f;

		tier = 4;
		RCH = 2; //large greatsword
		DLY = 1.25f; //0.8x speed
	}

	@Override
	public int max(int lvl) {
		return 5*(tier+1) + lvl*(tier+1); //25 base, the usual tier 4 amount
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (defender.isAlive() && Random.Float() < procChance(0.35f)){
			Buff.affect(defender, Burning.class).reignite(defender);
			if (defender.sprite != null){
				defender.sprite.centerEmitter().burst(FlameParticle.FACTORY, 6);
			}
		}

		return damage;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null || !inBeamRange(hero, target, this, CONE_RANGE)){
			return;
		}

		int collisionFlags = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID;
		Ballistica bolt = new Ballistica(hero.pos, target, collisionFlags);
		ConeAOE cone = new ConeAOE(bolt, CONE_RANGE, CONE_ANGLE, collisionFlags);

		beforeAbilityUsed(hero, null);
		hero.sprite.zap(target);
		Sample.INSTANCE.play(Assets.Sounds.BURNING);

		for (int cell : cone.cells){
			if (cell == hero.pos){
				continue;
			}

			//only light a fire right next to the hero if there is something to burn
			if (!Dungeon.level.adjacent(hero.pos, cell)
					|| Dungeon.level.flamable[cell] || Dungeon.level.solid[cell]){
				GameScene.add(Blob.seed(cell, 2, Fire.class));
			}
			CellEmitter.get(cell).burst(FlameParticle.FACTORY, 3);

			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && !hero.isCharmedBy(ch)){
				ch.damage(Math.round(damageRoll(hero)*0.75f), this);
				if (ch.isAlive()){
					Buff.affect(ch, Burning.class).reignite(ch);
				} else {
					onAbilityKill(hero, ch);
				}
			}
		}

		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		int lo = augment.damageFactor(Math.round(min()*0.75f));
		int hi = augment.damageFactor(Math.round(max()*0.75f));
		if (levelKnown){
			return Messages.get(this, "ability_desc", lo, hi);
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*0.75f), Math.round(max(0)*0.75f));
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		int lo = augment.damageFactor(Math.round(min(level)*0.75f));
		int hi = augment.damageFactor(Math.round(max(level)*0.75f));
		return lo + "-" + hi;
	}
}
