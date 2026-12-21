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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TerrariaTestKit;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfReforging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * Opt-in test mode: launch with -Dspd.testmode=true (see 启动测试模式.bat).
 * It grants a weapon test kit and enough supplies to try every Terraria weapon.
 */
public class TestMode {

	public static boolean enabled(){
		return Boolean.getBoolean("spd.testmode")
				|| Dungeon.isChallenged(Challenges.TEST_MODE);
	}

	/** Ensures the hero has the test kit. Called whenever a level scene is created. */
	public static boolean ensureKit(){
		if (!enabled() || Dungeon.hero == null || Dungeon.hero.belongings == null){
			return false;
		}
		Hero hero = Dungeon.hero;
		for (Item item : hero.belongings.backpack.items){
			if (item instanceof TerrariaTestKit){
				return false;
			}
		}

		hero.STR = Math.max(hero.STR, 20);
		hero.HT = Math.max(hero.HT, 500);
		hero.HP = Math.max(hero.HP, 500);

		grant(new TerrariaTestKit());
		grantSupplies();
		GLog.p("测试模式：背包里有武器测试箱，点开即可取任意武器。");
		return true;
	}

	/** Reforge/upgrade scrolls and healing potions, for repeated weapon tests. */
	public static void grantSupplies(){
		if (!enabled()){
			return;
		}
		ScrollOfReforging reforging = new ScrollOfReforging();
		reforging.quantity(10);
		grant(reforging);

		ScrollOfUpgrade upgrade = new ScrollOfUpgrade();
		grant(upgrade);

		PotionOfHealing healing = new PotionOfHealing();
		healing.quantity(10);
		grant(healing);
	}

	private static void grant(Item item){
		if (!item.collect() && Dungeon.level != null && Dungeon.hero != null){
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		}
	}
}