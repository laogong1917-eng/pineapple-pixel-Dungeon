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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.camp.Expedition;
import com.shatteredpixel.shatteredpixeldungeon.camp.Zone;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.audio.Sample;

/**
 * 出击地点选择。点开一个地点会先看到描述，再确认出发。
 */
public class WndWorldMap extends Window {

	private static final int WIDTH_P = 150;
	private static final int WIDTH_L = 180;

	private static final int MARGIN = 3;

	public WndWorldMap() {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		float pos = MARGIN;

		RenderedTextBlock title = PixelScene.renderTextBlock("选择搜刮地点", 9);
		title.hardlight(TITLE_COLOR);
		title.setPos(MARGIN, pos);
		title.maxWidth(width - MARGIN * 2);
		add(title);
		pos = title.bottom() + 2;

		RenderedTextBlock hint = PixelScene.renderTextBlock(
				"带上装备出发。找到楼梯撤离，随身物资就能带回营地；倒下则会丢失随身物资。", 6);
		hint.setPos(MARGIN, pos);
		hint.maxWidth(width - MARGIN * 2);
		add(hint);
		pos = hint.bottom() + MARGIN;

		for (final Zone zone : Zone.values()) {
			RedButton btn = new RedButton(
					zone.title() + "   " + zone.dangerStars() + "\n"
							+ zone.desc() + "\n"
							+ "可能物资：" + zone.lootHint(), 6) {
				@Override
				protected void onClick() {
					super.onClick();
					confirm(zone);
				}
			};
			btn.multiline = true;
			btn.setRect(MARGIN, pos, width - MARGIN * 2, 34);
			add(btn);
			pos += 36;
		}

		RedButton cancel = new RedButton("留在营地", 7) {
			@Override
			protected void onClick() {
				super.onClick();
				hide();
			}
		};
		cancel.setRect(MARGIN, pos, width - MARGIN * 2, 16);
		add(cancel);
		pos += 16 + MARGIN;

		resize(width, (int) Math.ceil(pos));
	}

	private void confirm(final Zone zone) {
		Sample.INSTANCE.play(Assets.Sounds.CLICK);
		GameScene.show(new WndOptions(
				"前往「" + zone.title() + "」",
				zone.desc() + "\n\n危险度：" + zone.dangerStars()
						+ "\n可能物资：" + zone.lootHint()
						+ "\n\n撤离方式：找到楼梯离开，随身物资会全部带回营地。",
				"出发", "再看看") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					WndWorldMap.this.hide();
					Expedition.start(zone);
				}
			}
		});
	}
}
