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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTransmutationTable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;

import java.util.ArrayList;

/**
 * A ProjectE-style transmutation table.
 *
 * Items placed on the table are converted into EMC, and their types are learned.
 * Learned items can be recreated by spending the table's stored EMC.
 */
public class TransmutationTable extends Item {

	public static final String AC_OPEN = "OPEN";
	public static final int MAX_EMC = 1_000_000;

	private static final String EMC = "emc";
	private static final String LEARNED = "learned";

	private int emc = 0;
	private ArrayList<Item> learned = new ArrayList<>();

	{
		image = ItemSpriteSheet.TRANSMUTATION_TABLE;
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
		if (AC_OPEN.equals(action)){
			return Messages.get(this, "ac_open");
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (AC_OPEN.equals(action)){
			GameScene.show(new WndTransmutationTable(this));
		}
	}

	public static boolean ownedBy( Hero hero ){
		if (hero == null || hero.belongings == null) return false;
		for (Item item : hero.belongings){
			if (item instanceof TransmutationTable) return true;
		}
		return false;
	}

	public int emc(){
		return emc;
	}

	public ArrayList<Item> learnedItems(){
		return new ArrayList<>(learned);
	}

	public int costOf( Item prototype ){
		return prototype == null ? 0 : Math.max(0, prototype.value());
	}

	/**
	 * Converts the whole stack into EMC and learns one unit of the item.
	 * @return true if anything was converted
	 */
	public boolean absorb( Item item, Hero hero ){
		if (item == null || hero == null || item instanceof TransmutationTable) return false;
		int value = item.value();
		if (value <= 0) return false;
		if (emc >= MAX_EMC) return false;

		Item prototype = item.duplicate();
		if (prototype != null){
			prototype.quantity(1);
			prototype.identify();
			learn(prototype);
		}

		item.detachAll(hero.belongings.backpack);
		emc = Math.min(MAX_EMC, emc + value);
		updateQuickslot();
		GLog.p(Messages.get(this, "converted", item.name(), value));
		return true;
	}

	private void learn( Item prototype ){
		if (prototype == null || prototype.value() <= 0) return;
		String key = learnedKey(prototype);
		for (Item known : learned){
			if (key.equals(learnedKey(known))) return;
		}
		learned.add(prototype);
	}

	private String learnedKey( Item item ){
		return item.getClass().getName() + ":" + item.level();
	}

	/**
	 * Spends stored EMC to create one copy of a learned item.
	 */
	public boolean take( Item prototype ){
		if (prototype == null || Dungeon.hero == null) return false;
		int cost = costOf(prototype);
		if (cost <= 0 || emc < cost) return false;

		Item copy = prototype.duplicate();
		if (copy == null) return false;
		copy.quantity(1);
		copy.identify();

		if (!copy.collect()){
			if (Dungeon.level != null && Dungeon.hero.pos >= 0 && Dungeon.hero.pos < Dungeon.level.length()){
				Dungeon.level.drop(copy, Dungeon.hero.pos).sprite.drop();
			} else {
				return false;
			}
		}

		emc -= cost;
		updateQuickslot();
		GLog.p(Messages.get(this, "taken", copy.name(), cost));
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(EMC, emc);
		bundle.put(LEARNED, learned);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		emc = bundle.getInt(EMC);
		learned.clear();
		for (Bundlable b : bundle.getCollection(LEARNED)){
			if (b instanceof Item){
				Item item = (Item)b;
				item.quantity(1);
				learned.add(item);
			}
		}
	}
}
