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

/**
 * 名称参考表：列出所有可以输入的属性词、Buff 名与物品名。
 */
public class WndHanziNames extends Window {

	private static final int WIDTH = 124;
	private static final int TTL_HEIGHT = 16;
	private static final int MARGIN = 2;
	private static final int HEIGHT = 170;

	private ScrollPane pane;

	public WndHanziNames() {
		super();

		HanziDB.ensureLoaded();

		RenderedTextBlock title = PixelScene.renderTextBlock("可输入的名称", 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2);
		PixelScene.align(title);
		add(title);

		//先确定窗口尺寸/摄像机位置，ScrollPane 的 layout 依赖它
		resize(WIDTH, HEIGHT);

		Component content = new Component();

		pane = new ScrollPane(content);
		//必须先 add 再 setRect：ScrollPane.layout() 需要自己已经有 camera
		add(pane);

		StringBuilder sb = new StringBuilder();

		sb.append("【属性】\n");
		for (HanziDB.StatEntry e : HanziDB.stats()) {
			sb.append(e.name).append(' ');
		}
		sb.append("\n\n【Buff】\n");
		for (HanziDB.BuffEntry e : HanziDB.buffs()) {
			sb.append(e.name).append(' ');
		}
		sb.append("\n\n【物品】\n");
		for (HanziDB.ItemEntry e : HanziDB.items()) {
			sb.append(e.name).append(' ');
		}
		sb.append("\n\n输入其中任意一个名字即可合成；只输入一部分会列出候选。");

		RenderedTextBlock list = PixelScene.renderTextBlock(sb.toString(), 7);
		list.maxWidth(WIDTH - 2 * MARGIN);
		list.hardlight(0xCCCCCC);
		list.setPos(MARGIN, 1);
		PixelScene.align(list);
		content.add(list);

		content.setSize(WIDTH, list.bottom() + 2);
		pane.setRect(0, TTL_HEIGHT, WIDTH, HEIGHT - TTL_HEIGHT);
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setRect(0, TTL_HEIGHT, WIDTH, HEIGHT - TTL_HEIGHT);
	}
}
