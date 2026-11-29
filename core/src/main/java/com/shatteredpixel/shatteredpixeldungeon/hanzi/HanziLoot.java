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

package com.shatteredpixel.shatteredpixeldungeon.hanzi;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;

/**
 * 「汉字地牢」挑战的战利品规则：
 * 地面上的普通战利品全部换成随机汉字，怪物死亡也改为掉落一个随机汉字。
 */
public class HanziLoot {

	private static final String PRE = "com.shatteredpixel.shatteredpixeldungeon.";

	public static boolean active() {
		return Dungeon.isChallenged(Challenges.HANZI_SYNTH);
	}

	/** 判断一件物品是否应该被替换成汉字。钥匙、金币、护符和任务物品保留。 */
	public static boolean convertible(Item item) {
		if (item == null || !active()) return false;
		if (item instanceof HanziItem || item instanceof ItemSynthesizer) return false;
		if (item instanceof Gold) return false;
		if (item instanceof Key) return false;
		if (item instanceof Amulet) return false;

		String cls = item.getClass().getName();
		if (cls.startsWith(PRE + "items.quest.")) return false;
		if (cls.startsWith(PRE + "items.keys.")) return false;

		return true;
	}

	//万用字出现概率
	private static final float WILDCARD_CHANCE = 0.05f;

	public static Item randomLoot() {
		if (Random.Float() < WILDCARD_CHANCE) {
			return new HanziItem(HanziDB.WILDCARD);
		}
		return new HanziItem(HanziDB.randomChar());
	}

	/** 把关卡生成时已经撒在地上的战利品全部换成汉字。 */
	public static void convertLevelLoot(Level level) {
		if (level == null || level.heaps == null) return;

		for (Heap heap : level.heaps.valueList()) {
			Item[] items = heap.items.toArray(new Item[0]);
			for (Item item : items) {
				if (convertible(item)) {
					heap.replace(item, randomLoot());
				}
			}
		}
	}
}
