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

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.WeaponPrefix;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaCastWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * Terraria-style reforging: rerolls the prefix of a melee weapon.
 */
public class ScrollOfReforging extends InventoryScroll {

	{
		image = ItemSpriteSheet.SCROLL_REFORGING;
		icon = ItemSpriteSheet.Icons.SCROLL_TRANSMUTE;
		anonymous = true;
	}

	@Override
	protected boolean usableOnItem(Item item){
		return item instanceof MeleeWeapon;
	}

	@Override
	protected void onItemSelected(Item item){
		MeleeWeapon w = (MeleeWeapon) item;
		w.prefix = WeaponPrefix.random(!(w instanceof TerrariaCastWeapon));
		GLog.p(Messages.get(this, "reforged", w.name()));
		updateQuickslot();
	}
}