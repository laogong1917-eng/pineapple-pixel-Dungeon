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
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.List;

/**
 * 某一分类下的名称列表：名称、关键词，以及当前字库还差哪些字。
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
		public final String keyword;

		public Entry(String name, char[] cost, String keyword) {
			this.name = name;
			this.cost = cost;
			this.keyword = keyword;
		}
	}

	private ScrollPane pane;

	public WndHanziCategory(ItemSynthesizer synth, String title, List<Entry> entries) {
		super();

		resize(WIDTH, HEIGHT);

		RenderedTextBlock titleTxt = PixelScene.renderTextBlock(title, 9);
		titleTxt.maxWidth(WIDTH - 2 * MARGIN);
		titleTxt.hardlight(TITLE_COLOR);
		titleTxt.setPos((WIDTH - titleTxt.width()) / 2, 2);
		PixelScene.align(titleTxt);
		add(titleTxt);

		ColorBlock divider = new ColorBlock(WIDTH - 2 * MARGIN, 1, 0x555555);
		divider.alpha(0.6f);
		divider.x = MARGIN;
		divider.y = TTL_HEIGHT - 3;
		add(divider);

		Component content = new Component();
		pane = new ScrollPane(content) {
			@Override
			public void onClick(float x, float y) {
				//只做展示，不做合成，避免误触
			}
		};
		add(pane);

		float pos = 2;
		for (Entry e : entries) {
			Row row = new Row(synth, e);
			row.setRect(0, pos, WIDTH, row.prefHeight());
			content.add(row);
			pos = row.bottom() + 2;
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

		private final ColorBlock bg;
		private final RenderedTextBlock nameTxt;
		private final RenderedTextBlock keywordTxt;
		private final RenderedTextBlock statusTxt;

		Row(ItemSynthesizer synth, Entry e) {
			super();

			bg = new ColorBlock(1, 1, 0x2E2E2E);
			bg.alpha(0.45f);
			add(bg);

			nameTxt = PixelScene.renderTextBlock(e.name, 7);
			nameTxt.maxWidth(WIDTH - 2 * MARGIN - 4);
			nameTxt.hardlight(0xFFFFFF);
			add(nameTxt);

			keywordTxt = PixelScene.renderTextBlock("关键词 " + e.keyword, 6);
			keywordTxt.maxWidth(WIDTH - 2 * MARGIN - 4);
			keywordTxt.hardlight(0xBBAA55);
			add(keywordTxt);

			String missing = HanziDB.missingText(synth.glyphMap(), e.cost);
			String line;
			int color;
			if (missing == null) {
				line = "可合成";
				color = 0x66DD66;
			} else {
				line = "缺 " + missing;
				color = 0xFF7777;
			}

			statusTxt = PixelScene.renderTextBlock(line, 6);
			statusTxt.maxWidth(WIDTH - 2 * MARGIN - 4);
			statusTxt.hardlight(color);
			add(statusTxt);
		}

		float prefHeight() {
			return nameTxt.height() + keywordTxt.height() + statusTxt.height() + 15;
		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;
			bg.size(width, height);

			float left = x + MARGIN + 3;
			nameTxt.setPos(left, y + 4);
			keywordTxt.setPos(left, nameTxt.bottom() + 2);
			statusTxt.setPos(left, keywordTxt.bottom() + 2);

			PixelScene.align(nameTxt);
			PixelScene.align(keywordTxt);
			PixelScene.align(statusTxt);
		}
	}
}
