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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 物品合成器：存放所有捡到的汉字，并消耗这些字来合成物品、Buff 或永久强化属性。
 */
public class ItemSynthesizer extends Item {

	public static final String AC_OPEN = "OPEN";

	private final LinkedHashMap<Character, Integer> glyphs = new LinkedHashMap<>();

	{
		image = ItemSpriteSheet.ARTIFACT_HOLDER;
		unique = true;
		keptThoughLostInvent = true;
		defaultAction = AC_OPEN;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		if (HanziLoot.active()) actions.add(AC_OPEN);
		actions.add(AC_DROP);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_OPEN.equals(action)) return "打开";
		if (AC_DROP.equals(action)) return "丢下";
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		if (AC_OPEN.equals(action)) {
			GameScene.show(new WndSynthesizer(this));
		} else {
			super.execute(hero, action);
		}
	}

	@Override
	public String name() {
		return "物品合成器";
	}

	@Override
	public String desc() {
		return "一台由地牢文字驱动的古怪装置。\n\n"
				+ "每捡到一个汉字，它都会自动把字收进自己的字库里。打开它，直接输入你想要的文字："
				+ "物品名会换来物品，Buff 名会换来 Buff，输入「力量」「生命」「治疗」「金币」还能永久强化自己，次数不限。\n\n"
				+ "输入需要消耗与文字一一对应的汉字，字不够就什么也变不出来。";
	}

	// ------------------------------------------------------------ 字库操作

	public void addGlyph(char glyph) {
		Integer n = glyphs.get(glyph);
		glyphs.put(glyph, n == null ? 1 : n + 1);
	}

	public int count(char glyph) {
		Integer n = glyphs.get(glyph);
		return n == null ? 0 : n;
	}

	public int totalGlyphs() {
		int total = 0;
		for (Integer n : glyphs.values()) total += n;
		return total;
	}

	public int distinctGlyphs() {
		return glyphs.size();
	}

	public Map<Character, Integer> glyphMap() {
		return glyphs;
	}

	public boolean hasCost(char[] cost) {
		return HanziDB.canAfford(glyphs, cost);
	}

	public void consume(char[] cost) {
		for (char c : cost) {
			Integer n = glyphs.get(c);
			if (n == null) continue;
			if (n <= 1) glyphs.remove(c);
			else glyphs.put(c, n - 1);
		}
	}

	/** 扣字：有真字就用真字，没有就用万用字顶替。 */
	public void consumeCost(char[] cost) {
		int wildcardNeeded = 0;
		for (char c : cost) {
			if (c == HanziDB.WILDCARD) continue;
			int owned = count(c);
			if (owned > 0) {
				if (owned == 1) glyphs.remove(c);
				else glyphs.put(c, owned - 1);
			} else {
				wildcardNeeded++;
			}
		}
		for (int i = 0; i < wildcardNeeded; i++) {
			int wild = count(HanziDB.WILDCARD);
			if (wild <= 0) break;
			if (wild == 1) glyphs.remove(HanziDB.WILDCARD);
			else glyphs.put(HanziDB.WILDCARD, wild - 1);
		}
	}

	/** 用于界面显示：把字库里的字拼成一行文本，例如 "力×2 量×1"。 */
	public String glyphSummary(int maxEntries) {
		StringBuilder sb = new StringBuilder();
		int i = 0;
		for (Map.Entry<Character, Integer> e : glyphs.entrySet()) {
			if (i >= maxEntries) {
				sb.append(" …");
				break;
			}
			if (i > 0) sb.append(' ');
			sb.append(e.getKey()).append('×').append(e.getValue());
			i++;
		}
		return sb.toString();
	}

	// ------------------------------------------------------------ 存档

	private static final String GLYPHS = "glyphs";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);

		StringBuilder sb = new StringBuilder();
		for (Map.Entry<Character, Integer> e : glyphs.entrySet()) {
			if (sb.length() > 0) sb.append('|');
			sb.append((int) e.getKey().charValue()).append(',').append(e.getValue());
		}
		if (sb.length() > 0) bundle.put(GLYPHS, sb.toString());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);

		glyphs.clear();
		if (bundle.contains(GLYPHS)) {
			String data = bundle.getString(GLYPHS);
			if (data != null && !data.isEmpty()) {
				for (String part : data.split("\\|")) {
					int comma = part.indexOf(',');
					if (comma <= 0) continue;
					try {
						char c = (char) Integer.parseInt(part.substring(0, comma));
						int n = Integer.parseInt(part.substring(comma + 1));
						if (n > 0) glyphs.put(c, n);
					} catch (NumberFormatException ignored) {
					}
				}
			}
		}
	}
}
