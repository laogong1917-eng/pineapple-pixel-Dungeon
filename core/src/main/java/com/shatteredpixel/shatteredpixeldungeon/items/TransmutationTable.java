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
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessory;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTransmutationTable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;

/**
 * A ProjectE-style transmutation table.
 *
 * Items placed on the table are converted into EMC, and their types are learned.
 * Learned items can be recreated by spending the table's stored EMC.
 */
public class TransmutationTable extends Item {

	public static final String AC_OPEN = "OPEN";

	private static final String EMC = "emc";
	private static final String LEARNED = "learned";

	private long emc = 0;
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

	public long emc(){
		return emc;
	}

	public ArrayList<Item> learnedItems(){
		ArrayList<Item> result = new ArrayList<>();
		for (Item item : learned){
			if (isTransmutable(item)) result.add(item);
		}
		return result;
	}

	/** All items the hero owns, including equipped items and items nested in bags. */
	public static ArrayList<Item> allItems( Hero hero, boolean includeNestedBags ){
		ArrayList<Item> items = new ArrayList<>();
		if (hero == null || hero.belongings == null) return items;
		for (Item item : hero.belongings){
			items.add(item);
			if (includeNestedBags && item instanceof Bag){
				collectBagItems((Bag)item, items);
			}
		}
		return items;
	}

	private static void collectBagItems( Bag bag, ArrayList<Item> items ){
		for (Item item : new ArrayList<>(bag.items)){
			items.add(item);
			if (item instanceof Bag) collectBagItems((Bag)item, items);
		}
	}

	public int costOf( Item prototype ){
		return emcValue(prototype);
	}

	/** Removes one learned entry from the table. EMC is not refunded. */
	public boolean forget( Item prototype ){
		if (prototype == null) return false;
		String key = learnedKey(prototype);
		for (int i = 0; i < learned.size(); i++){
			if (key.equals(learnedKey(learned.get(i)))){
				learned.remove(i);
				updateQuickslot();
				return true;
			}
		}
		return false;
	}

	/**
	 * EMC of one item. Rarer categories and higher tiers/upgrade levels are worth more.
	 */
	public static boolean isTransmutable( Item item ){
		return item != null && !(item instanceof TransmutationTable) && !(item instanceof Trinket)
				&& !(item instanceof TerrariaAccessoryChest);
	}

	//Prevents a recipe cycle (for example a recipe whose ingredient has the same class as its output)
	private static final HashSet<Class<?>> recipeStack = new HashSet<>();

	/**
	 * If an item has a crafting recipe, its EMC is the total EMC of its ingredients,
	 * divided by the number of items the recipe produces. This lets crafted items
	 * inherit the value of their materials instead of using the rough category value.
	 */
	private static int recipeEmc( Item item ){
		if (item == null) return 0;
		Class<?> type = item.getClass();
		if (recipeStack.contains(type)) return 0;
		recipeStack.add(type);
		try {
			//All fixed recipes (SimpleRecipe) can be evaluated directly.
			for (Recipe recipe : Recipe.allRecipes()){
				if (!(recipe instanceof Recipe.SimpleRecipe)) continue;
				Recipe.SimpleRecipe simple = (Recipe.SimpleRecipe)recipe;
				ArrayList<Item> ingredients = simple.getIngredients();
				Item output = simple.sampleOutput(ingredients);
				if (output == null || output.getClass() != type) continue;
				int total = ingredientEmc(ingredients);
				if (total > 0) return Math.max(1, total / Math.max(1, output.quantity()));
			}

			//Seed-to-potion: the standard potion mapping is deterministic per seed type.
			for (Map.Entry<Class<? extends Plant.Seed>, Class<? extends Potion>> e : Potion.SeedToPotion.types.entrySet()){
				if (e.getValue() == type){
					Item seed = Reflection.newInstance(e.getKey());
					int value = emcValue(seed);
					if (value > 0) return value * 3;
				}
			}

			//Exotic potion: one base potion.
			for (Map.Entry<Class<? extends Potion>, Class<? extends ExoticPotion>> e : ExoticPotion.regToExo.entrySet()){
				if (e.getValue() == type){
					Item potion = Reflection.newInstance(e.getKey());
					int value = emcValue(potion);
					if (value > 0) return value;
				}
			}

			//Exotic scroll: one base scroll.
			for (Map.Entry<Class<? extends Scroll>, Class<? extends ExoticScroll>> e : ExoticScroll.regToExo.entrySet()){
				if (e.getValue() == type){
					Item scroll = Reflection.newInstance(e.getKey());
					int value = emcValue(scroll);
					if (value > 0) return value;
				}
			}

			//One scroll creates two runestones.
			for (Map.Entry<Class<? extends Scroll>, Class<? extends Runestone>> e : Scroll.ScrollToStone.stones.entrySet()){
				if (e.getValue() == type){
					Item scroll = Reflection.newInstance(e.getKey());
					int value = emcValue(scroll);
					if (value > 0) return Math.max(1, value / 2);
				}
			}

			//Enhanced bomb: a base bomb plus its enhancement ingredient.
			for (Map.Entry<Class<? extends Item>, Class<? extends Bomb>> e : Bomb.EnhanceBomb.validIngredients.entrySet()){
				if (e.getValue() == type){
					int value = emcValue(new Bomb()) + emcValue(Reflection.newInstance(e.getKey()));
					if (value > 0) return value;
				}
			}
		} finally {
			recipeStack.remove(type);
		}
		return 0;
	}

	private static int ingredientEmc( ArrayList<Item> ingredients ){
		int total = 0;
		for (Item ingredient : ingredients){
			if (ingredient == null) continue;
			int value = emcValue(ingredient);
			if (value <= 0) return 0;
			total += value * ingredient.quantity();
		}
		return total;
	}

	public static int emcValue( Item item ){
		if (!isTransmutable(item)) return 0;

		int recipeValue = recipeEmc(item);
		if (recipeValue > 0) return recipeValue;

		String simple = item.getClass().getSimpleName();
		switch (simple){
			case "ScrollOfUpgrade":
			case "PotionOfStrength":
				return 50000;
			case "ScrollOfTransmutation":
			case "ScrollOfEnchantment":
			case "ScrollOfMetamorphosis":
			case "PotionOfMastery":
			case "PotionOfExperience":
			case "PotionOfDivineInspiration":
			case "ArcaneResin":
			case "LiquidMetal":
				return 10000;
		}

		int lvl = Math.max(0, item.level());
		int base;
		if (item instanceof Artifact){
			base = 25000 + lvl * 2500;
		} else if (item instanceof Trinket){
			base = 12000 + lvl * 1000;
		} else if (item instanceof Ring){
			base = 6000 + lvl * 1000;
		} else if (item instanceof Wand){
			base = 5000 + lvl * 1000;
		} else if (item instanceof MeleeWeapon){
			MeleeWeapon weapon = (MeleeWeapon)item;
			base = 2000 + weapon.tier * weapon.tier * 800 + lvl * lvl * 400;
			if (weapon.hasGoodEnchant()) base = Math.round(base * 1.5f);
		} else if (item instanceof MissileWeapon){
			MissileWeapon weapon = (MissileWeapon)item;
			base = 600 + weapon.tier * weapon.tier * 250 + lvl * lvl * 200;
		} else if (item instanceof Armor){
			Armor armor = (Armor)item;
			base = 2000 + armor.tier * armor.tier * 800 + lvl * lvl * 400;
			if (armor.hasGoodGlyph()) base = Math.round(base * 1.5f);
		} else if (item instanceof ExoticPotion){
			base = 2000;
		} else if (item instanceof Elixir){
			base = 3000;
		} else if (item instanceof Brew){
			base = 2000;
		} else if (item instanceof Potion){
			base = 500;
		} else if (item instanceof ExoticScroll){
			base = 2000;
		} else if (item instanceof Scroll){
			base = 500;
		} else if (item instanceof Food){
			base = 100;
		} else {
			int unit = Math.max(1, item.value() / Math.max(1, item.quantity()));
			base = Math.max(100, unit * 2);
		}

		if (item.unique) base *= 2;
		if (item.cursed && item.cursedKnown) base = Math.max(1, base / 2);
		return Math.max(1, base);
	}

	/**
	 * Converts the whole stack into EMC and learns one unit of the item.
	 * @return true if anything was converted
	 */
	public boolean absorb( Item item, Hero hero ){
		if (item == null || hero == null || item instanceof TransmutationTable) return false;
		int unit = emcValue(item);
		if (unit <= 0) return false;
		long value = (long)unit * Math.max(1, item.quantity());

		Item prototype = item.duplicate();
		if (prototype != null){
			prototype.quantity(1);
			prototype.identify();
		}

		if (item.isEquipped(hero)){
			if (item instanceof TerrariaAccessory){
				if (!((TerrariaAccessory)item).unequip(hero)) return false;
				item.detachAll(hero.belongings.backpack);
			} else if (!(item instanceof EquipableItem)) {
				return false;
			} else {
				// Cursed equipment cannot normally be removed, but can still be fed to the table.
				boolean wasCursed = item.cursed;
				item.cursed = false;
				boolean removed = ((EquipableItem)item).doUnequip(hero, false, false);
				item.cursed = wasCursed;
				if (!removed) return false;
			}
		} else {
			item.detachAll(hero.belongings.backpack);
		}

		if (prototype != null) learn(prototype);
		if (Long.MAX_VALUE - emc < value) emc = Long.MAX_VALUE;
		else emc += value;
		updateQuickslot();
		GLog.p(Messages.get(this, "converted", item.name(), value));
		return true;
	}

	private void learn( Item prototype ){
		if (prototype == null || emcValue(prototype) <= 0) return;
		String key = learnedKey(prototype);
		for (Item known : learned){
			if (key.equals(learnedKey(known))) return;
		}
		learned.add(prototype);
	}

	private String learnedKey( Item item ){
		// Charge state matters: a half-charged wand is a distinct learned entry.
		String key = item.getClass().getName() + ":" + item.level() + ":" + item.status();
		if (item instanceof TerrariaAccessory){
			key += ":" + ((TerrariaAccessory)item).accessoryKey();
		}
		return key;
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
		emc = bundle.getLong(EMC);
		learned.clear();
		for (Bundlable b : bundle.getCollection(LEARNED)){
			if (b instanceof Item){
				Item item = (Item)b;
				item.quantity(1);
				if (isTransmutable(item)) learned.add(item);
			}
		}
	}
}
