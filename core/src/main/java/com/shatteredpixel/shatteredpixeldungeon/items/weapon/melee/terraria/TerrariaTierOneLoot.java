
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Reward pool for the guaranteed first-floor Terraria chest. */
public final class TerrariaTierOneLoot {

	private TerrariaTierOneLoot(){}

	public static Item randomEquipment(){
		ArrayList<Item> pool = new ArrayList<>();
		for (TerrariaCatalog.Def d : TerrariaCatalog.ALL){
			if (d.tier == 1) pool.add(new TerrariaMeleeWeapon(d));
		}
		for (TerrariaCastCatalog.Def d : TerrariaCastCatalog.ALL){
			if (d.tier == 1) pool.add(new TerrariaCastWeapon(d));
		}
		if (pool.isEmpty()) return null;
		Item item = pool.get(Random.Int(pool.size()));
		item.random();
		return item;
	}
}
