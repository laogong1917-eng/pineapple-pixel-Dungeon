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

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 某一分类下的名称列表：每行显示名称 + 当前字库还差哪些字。
 */
public class WndHanziCategory extends Window {

	private static final int WIDTH = 124;
	private static final int TTL_HEIGHT = 16;
	private static final int MARGIN = 2;
	private static final int HEIGHT = 170;

	/** 一条待显示的名称 */
	public static class Entry {
		public final String name;
		public final char[] cost;

		public Entry(String name, char[] cost) {
			this.name = name;
			this.cost = cost;
		}
	}

	private final ArrayList<Row> rows = new ArrayList<>();
	private ScrollPane pane;

	public WndHanziCategory(ItemSynthesizer synth, String title, List<Entry> entries) {
		super();

		resize(WIDTH, HEIGHT);

		RenderedTextBlock titleTxt = PixelScene.renderTextBlock(title, 9);
		titleTxt.maxWidth(WIDTH - 2 * MARGIN);
		titleTxt.hardlight(TITLE_COLOR);
		titleTxt.setPos((WIDTH - titleTxt.width()) / 2, (TTL_HEIGHT - titleTxt.height()) / 2);
		PixelScene.align(titleTxt);
		add(titleTxt);

		Component content = new Component();
		pane = new ScrollPane(content) {
			@Override
			public void onClick(float x, float y) {
				//只做展示，不做合成，避免误触
			}
		};
		add(pane);

		float pos = 1;
		for (Entry e : entries) {
			Row row = new Row(synth, e);
			row.setRect(0, pos, WIDTH, row.prefHeight());
			content.add(row);
			rows.add(row);
			pos = row.bottom() + 3;
		}

		content.setSize(WIDTH, pos);
		pane.setRect(0, TTL_HEIGHT, WIDTH, HEIGHT - TTL_HEIGHT);
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setRect(0, TTL_HEIGHT, WIDTH, HEIGHT - TTL_HEIGHT);
	}

	private class Row extends Component {

		private final RenderedTextBlock nameTxt;
		private final RenderedTextBlock needTxt;

		Row(ItemSynthesizer synth, Entry e) {
			super();

			nameTxt = PixelScene.renderTextBlock(e.name, 7);
			nameTxt.maxWidth(WIDTH - 2 * MARGIN);
			add(nameTxt);

			String missing = HanziDB.missingText(synth.glyphMap(), e.cost);
			String line;
			int color;
			if (missing == null) {
				line = "可合成";
				color = 0x66FF66;
			} else {
				line = "缺 " + missing;
				color = 0xFF7777;
			}

			needTxt = PixelScene.renderTextBlock(line, 6);
			needTxt.maxWidth(WIDTH - 2 * MARGIN);
			needTxt.hardlight(color);
			add(needTxt);
		}

		float prefHeight() {
			return nameTxt.height() + needTxt.height() + 5;
		}

		@Override
		protected void layout() {
			super.layout();
			nameTxt.setPos(MARGIN, y);
			needTxt.setPos(MARGIN, y + nameTxt.height() + 2);
			PixelScene.align(nameTxt);
			PixelScene.align(needTxt);
		}
	}
}
