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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessory;
import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessoryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/** Starter chest which grants one random classic Terraria accessory. */
public class TerrariaAccessoryChest extends Item {

	public static final String AC_OPEN = "OPEN";

	{
		image = ItemSpriteSheet.CHEST;
		defaultAction = AC_OPEN;
		unique = true;
		keptThoughLostInvent = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_OPEN);
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ){
		if (AC_OPEN.equals(action)) return Messages.get(this, "ac_open");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!AC_OPEN.equals(action)) return;

		TerrariaAccessory reward = TerrariaAccessoryCatalog.randomAccessory();
		if (reward == null) return;

		detach(hero.belongings.backpack);
		reward.identify();
		if (!reward.collect() && Dungeon.level != null){
			Dungeon.level.drop(reward, hero.pos).sprite.drop();
		}
		GLog.p(Messages.get(this, "opened", reward.name()));
		updateQuickslot();
		hero.spendAndNext(1f);
	}
}
