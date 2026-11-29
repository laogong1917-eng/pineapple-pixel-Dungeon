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

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 名称表：先按分类浏览，点进去看该分类里每个名称还差哪些字。
 */
public class WndHanziNames extends Window {

	private static final int WIDTH = 124;
	private static final int TTL_HEIGHT = 16;
	private static final int MARGIN = 2;
	private static final int HEIGHT = 170;

	private final ItemSynthesizer synth;
	private final ArrayList<Row> rows = new ArrayList<>();
	private ScrollPane pane;

	public WndHanziNames(ItemSynthesizer synth) {
		super();

		this.synth = synth;
		HanziDB.ensureLoaded();

		resize(WIDTH, HEIGHT);

		RenderedTextBlock title = PixelScene.renderTextBlock("名称表", 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2);
		PixelScene.align(title);
		add(title);

		Component content = new Component();
		pane = new ScrollPane(content) {
			@Override
			public void onClick(float x, float y) {
				Row[] snapshot = rows.toArray(new Row[0]);
				for (Row row : snapshot) {
					if (row.click(x, y)) break;
				}
			}
		};
		add(pane);

		float pos = 1;

		//提示
		RenderedTextBlock hint = PixelScene.renderTextBlock("点分类查看每个名称还缺哪些字", 6);
		hint.maxWidth(WIDTH - 2 * MARGIN);
		hint.hardlight(0x999999);
		hint.setPos(MARGIN, pos);
		PixelScene.align(hint);
		content.add(hint);
		pos = hint.bottom() + 3;

		//属性
		pos = addGroup(content, pos, "属性", countStats(), "力量 / 生命 / 治疗 / 金币", new Runnable() {
			@Override
			public void run() {
				List<WndHanziCategory.Entry> list = new ArrayList<>();
				for (HanziDB.StatEntry e : HanziDB.stats()) {
					list.add(new WndHanziCategory.Entry(e.name, e.cost));
				}
				open("属性", list);
			}
		});

		//Buff
		pos = addGroup(content, pos, "Buff", HanziDB.buffs().size(), "持续类效果", new Runnable() {
			@Override
			public void run() {
				List<WndHanziCategory.Entry> list = new ArrayList<>();
				for (HanziDB.BuffEntry e : HanziDB.buffs()) {
					list.add(new WndHanziCategory.Entry(e.name, e.cost));
				}
				open("Buff", list);
			}
		});

		//物品分类
		for (Map.Entry<String, ArrayList<HanziDB.ItemEntry>> entry : HanziDB.itemsByCategory().entrySet()) {
			final String category = entry.getKey();
			final ArrayList<HanziDB.ItemEntry> items = entry.getValue();
			pos = addGroup(content, pos, category, items, null, new Runnable() {
				@Override
				public void run() {
					List<WndHanziCategory.Entry> list = new ArrayList<>();
					for (HanziDB.ItemEntry e : items) {
						list.add(new WndHanziCategory.Entry(e.name, e.cost));
					}
					open(category, list);
				}
			});
		}

		content.setSize(WIDTH, pos);
		pane.setRect(0, TTL_HEIGHT, WIDTH, HEIGHT - TTL_HEIGHT);
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setRect(0, TTL_HEIGHT, WIDTH, HEIGHT - TTL_HEIGHT);
	}

	private void open(String title, List<WndHanziCategory.Entry> entries) {
		ShatteredPixelDungeon.scene().addToFront(new WndHanziCategory(synth, title, entries));
	}

	private int countStats() {
		return HanziDB.stats().size();
	}

	private float addGroup(Component content, float top, String name, int total, String subtitle,
	                       Runnable onClick) {
		int affordable = 0;
		if (name.equals("属性")) {
			for (HanziDB.StatEntry e : HanziDB.stats()) {
				if (HanziDB.missingText(synth.glyphMap(), e.cost) == null) affordable++;
			}
		} else {
			for (HanziDB.BuffEntry e : HanziDB.buffs()) {
				if (HanziDB.missingText(synth.glyphMap(), e.cost) == null) affordable++;
			}
		}
		return addGroupRow(content, top, name, total, affordable, subtitle, onClick);
	}

	private float addGroup(Component content, float top, String name,
	                       List<HanziDB.ItemEntry> items, String subtitle, Runnable onClick) {
		int affordable = 0;
		for (HanziDB.ItemEntry e : items) {
			if (HanziDB.missingText(synth.glyphMap(), e.cost) == null) affordable++;
		}
		return addGroupRow(content, top, name, items.size(), affordable, subtitle, onClick);
	}

	private float addGroupRow(Component content, float top, String name, int total, int affordable,
	                          String subtitle, Runnable onClick) {
		String line = total + " 项";
		if (affordable > 0) {
			line += " · 可合成 " + affordable;
		}
		if (subtitle != null) {
			line += " · " + subtitle;
		}

		Row row = new Row(name, line, onClick);
		row.setRect(0, top, WIDTH, row.prefHeight());
		content.add(row);
		rows.add(row);
		return row.bottom() + 3;
	}

	private class Row extends Component {

		private final RenderedTextBlock title;
		private final RenderedTextBlock sub;
		private final Runnable onClick;

		Row(String name, String subText, Runnable onClick) {
			super();
			this.onClick = onClick;

			title = PixelScene.renderTextBlock(name, 8);
			title.maxWidth(WIDTH - 2 * MARGIN);
			add(title);

			sub = PixelScene.renderTextBlock(subText, 6);
			sub.maxWidth(WIDTH - 2 * MARGIN);
			sub.hardlight(0xAAAAAA);
			add(sub);
		}

		float prefHeight() {
			return title.height() + sub.height() + 4;
		}

		@Override
		protected void layout() {
			super.layout();
			title.setPos(MARGIN, y);
			sub.setPos(MARGIN, y + title.height() + 1);
			PixelScene.align(title);
			PixelScene.align(sub);
		}

		boolean click(float x, float y) {
			if (inside(x, y)) {
				onClick.run();
				return true;
			}
			return false;
		}
	}
}
