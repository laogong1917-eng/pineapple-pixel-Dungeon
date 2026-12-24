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

import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessory;
import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessoryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** Test-only picker: displays every Terraria accessory and gives the selected one. */
public class WndAccessoryTest extends Window {

	private static final int WIDTH_P = 150;
	private static final int WIDTH_L = 180;
	private static final int MARGIN = 3;
	private static final int GRID_HEIGHT = 112;

	private final int width;

	public WndAccessoryTest(){
		super();
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		float pos = MARGIN;
		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos(MARGIN, pos);
		title.maxWidth(width - MARGIN * 2);
		add(title);
		pos = title.bottom() + 1;

		RenderedTextBlock hint = PixelScene.renderTextBlock(Messages.get(this, "hint"), 6);
		hint.setPos(MARGIN, pos);
		hint.maxWidth(width - MARGIN * 2);
		add(hint);
		pos = hint.bottom() + MARGIN;

		ScrollingGridPane grid = new ScrollingGridPane();
		add(grid);
		float gridY = pos;
		grid.setRect(MARGIN, gridY, width - MARGIN * 2, GRID_HEIGHT);
		pos = gridY + GRID_HEIGHT + 2;

		for (TerrariaAccessory.Def def : TerrariaAccessoryCatalog.ALL){
			final TerrariaAccessory item = new TerrariaAccessory(def);
			item.identify();
			ScrollingGridPane.GridItem slot = new ScrollingGridPane.GridItem(new ItemSprite(item)) {
				@Override
				public boolean onClick( float x, float y ){
					if (inside(x, y)){
						choose(item);
						return true;
					}
					return false;
				}
			};
			grid.addItem(slot);
		}

		// Re-layout after adding items; otherwise all icons overlap in the unscrolled content.
		grid.setRect(MARGIN, gridY, width - MARGIN * 2, GRID_HEIGHT);

		RedButton close = new RedButton(Messages.get(this, "close")){
			@Override
			protected void onClick(){
				super.onClick();
				hide();
			}
		};
		close.setRect(MARGIN, pos, width - MARGIN * 2, 16);
		add(close);
		pos += 18;

		resize(width, (int)Math.ceil(pos));
	}

	private void choose( final TerrariaAccessory item ){
		GameScene.show(new WndOptions(item.title(), item.desc(),
				Messages.get(this, "give"), Messages.get(this, "cancel")){
			@Override
			protected void onSelect( int index ){
				if (index == 0){
					if (item.collect()){
						GLog.p(Messages.get(WndAccessoryTest.class, "given", item.name()));
					} else {
						GLog.w(Messages.get(WndAccessoryTest.class, "full"));
					}
				}
			}
		});
	}
}
