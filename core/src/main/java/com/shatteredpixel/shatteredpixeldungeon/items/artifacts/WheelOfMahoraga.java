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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mahoraga;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/** The Dharma wheel artifact allows the hero to use Mahoraga adaptation while equipped. */
public class WheelOfMahoraga extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_MAHORAGA;
		unique = true;
		levelCap = 10;
	}

	@Override
	public void activate( Char ch ) {
		super.activate( ch );
		if (ch instanceof Hero) {
			Buff.affect( ch, Mahoraga.class );
			BuffIndicator.refreshHero();
		}
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		boolean result = super.doUnequip( hero, collect, single );
		if (result) BuffIndicator.refreshHero();
		return result;
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Focus();
	}

	public static boolean ownedBy( Hero hero ) {
		if (hero == null || hero.belongings == null) return false;
		for (Item item : hero.belongings) {
			if (item instanceof WheelOfMahoraga) return true;
		}
		return false;
	}

	public class Focus extends ArtifactBuff {
		// Presence of this passive buff is what enables Mahoraga adaptation for the hero.
	}
}
