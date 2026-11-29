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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * 一个从地牢文字里拆下来的汉字。
 *
 * 它不会进入背包：拾取时会自动塞进英雄身上的「物品合成器」。
 */
public class HanziItem extends Item {

	public static final String AC_DROP = "DROP";

	public char glyph = '字';

	public HanziItem() {
		super();
		image = ItemSpriteSheet.STONE_HOLDER;
		stackable = false;
		dropsDownHeap = true;
	}

	public HanziItem(char glyph) {
		this();
		this.glyph = glyph;
	}

	@Override
	public String name() {
		if (glyph == HanziDB.WILDCARD) return "万用字";
		return "汉字·" + glyph;
	}

	@Override
	public String desc() {
		if (glyph == HanziDB.WILDCARD) {
			return "一枚万用字。合成时它可以顶替任意一个汉字，缺什么字都能用它补上。";
		}
		return "从地牢的物品名称中拆下来的一个字：『" + glyph + "』。\n\n"
				+ "拾取后会存入物品合成器，可以在那里用它拼出装备、卷轴、药剂，也能拼出增益或诅咒，甚至直接强化自身。";
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_DROP);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_DROP.equals(action)) return "丢下";
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		curUser = hero;
		if (AC_DROP.equals(action)) {
			hero.spendAndNext(TIME_TO_DROP);
			Dungeon.level.drop(this, hero.pos).sprite.drop();
		}
	}

	@Override
	public boolean collect(Bag container) {
		if (Dungeon.hero != null) {
			ItemSynthesizer synth = Dungeon.hero.belongings.getItem(ItemSynthesizer.class);
			if (synth != null) {
				synth.addGlyph(glyph);
				Sample.INSTANCE.play(Assets.Sounds.ITEM);
				if (glyph == HanziDB.WILDCARD) {
					GLog.i("万用字已存入物品合成器（共 %d 字）", synth.totalGlyphs());
				} else {
					GLog.i("『%s』已存入物品合成器（共 %d 个字）", glyph, synth.totalGlyphs());
				}
				return true;
			}
		}
		return super.collect(container);
	}

	@Override
	public int value() {
		return 0;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	//汉字之间互不相同，绝不能在地面上被合并成一件物品，否则会丢掉字
	@Override
	public boolean isSimilar(Item item) {
		return false;
	}

	private static final String GLYPH = "glyph";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GLYPH, Integer.toString(glyph));
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(GLYPH)) {
			String s = bundle.getString(GLYPH);
			if (s != null && !s.isEmpty()) glyph = (char) Integer.parseInt(s);
		}
	}
}
