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
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * The legendary blade of Terraria itself. It fires beams of pure light.
 */
public class TerraBlade extends TerrariaWeapon {

	private static final int BEAM_RANGE = 6;

	{
		image = ItemSpriteSheet.TERRARIA_TERRA_BLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.05f;

		tier = 5;
		RCH = 2; //long legendary blade
	}

	@Override
	public int max(int lvl) {
		return 5*(tier+1) + lvl*(tier+1); //30 base, the usual tier 5 amount
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (defender.isAlive() && Random.Float() < procChance(0.3f) && attacker.sprite != null
				&& Dungeon.level.heroFOV[defender.pos]){
			//the beam continues past the target and can hit enemies behind it
			Ballistica path = extendBeam(attacker.pos, defender.pos, 2);
			int start = path.path.indexOf(defender.pos);
			if (start > 0 && start < path.path.size()-1){
				int end = path.path.size()-1;

				for (int i = start+1; i <= end; i++){
					int cell = path.path.get(i);
					if (Dungeon.level.solid[cell]){
						break;
					}
					Char ch = Actor.findChar(cell);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY){
						ch.damage(Math.round(damage*0.45f), this);
					}
					CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 2);
				}

				GameScene.effect(new Beam.LightRay(attacker.sprite.center(),
						DungeonTilemap.raisedTileCenterToWorld(path.path.get(end))));
				Sample.INSTANCE.play(Assets.Sounds.RAY, 0.4f, 1.6f);
			}
		}

		return damage;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null || !inBeamRange(hero, target, this, BEAM_RANGE)){
			return;
		}

		//pierces any enemies between the hero and the target, and beyond it
		Ballistica beam = extendBeam(hero.pos, target, BEAM_RANGE);
		int maxDist = Math.min(beam.dist, BEAM_RANGE);
		int endCell = beam.path.get(maxDist);

		beforeAbilityUsed(hero, null);
		hero.sprite.zap(target);

		GameScene.effect(new Beam.LightRay(hero.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(endCell)));
		Sample.INSTANCE.play(Assets.Sounds.RAY);

		for (int i = 1; i <= maxDist; i++){
			int cell = beam.path.get(i);
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && !hero.isCharmedBy(ch)){
				ch.damage(Math.round(damageRoll(hero)*0.75f), this);
				if (!ch.isAlive()){
					onAbilityKill(hero, ch);
				}
			}
			CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 2);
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
