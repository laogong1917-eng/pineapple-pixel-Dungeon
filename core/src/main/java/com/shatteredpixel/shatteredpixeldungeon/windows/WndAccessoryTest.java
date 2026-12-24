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
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;

/** Test-only picker: displays all Terraria accessories in pages and gives the selected one. */
public class WndAccessoryTest extends Window {

	private static final int WIDTH_P = 150;
	private static final int WIDTH_L = 180;
	private static final int MARGIN = 3;
	private static final int SLOT = 24;
	private static final int GAP = 1;
	private static final int COLS = 5;
	private static final int ROWS = 5;
	private static final int PAGE_SIZE = COLS * ROWS;
	private static final int GRID_HEIGHT = ROWS * (SLOT + GAP) - GAP;

	private final int width;
	private final int pages;
	private final float gridY;
	private int page = 0;

	private final Group grid = new Group();
	private final RedButton prev;
	private final RedButton next;
	private final RenderedTextBlock pageLabel;
	private final InventorySlot[] slots;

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

		gridY = pos;
		add(grid);
		pos = gridY + GRID_HEIGHT + 2;

		prev = new RedButton("<", 7){
			@Override
			protected void onClick(){
				super.onClick();
				if (page > 0){
					page--;
					refreshPage();
				}
			}
		};
		prev.setRect(MARGIN, pos, 28, 16);
		add(prev);

		next = new RedButton(">", 7){
			@Override
			protected void onClick(){
				super.onClick();
				if (page + 1 < pages){
					page++;
					refreshPage();
				}
			}
		};
		next.setRect(width - MARGIN - 28, pos, 28, 16);
		add(next);

		pageLabel = PixelScene.renderTextBlock(6);
		add(pageLabel);
		pos += 18;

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

		pages = (TerrariaAccessoryCatalog.ALL.length + PAGE_SIZE - 1) / PAGE_SIZE;

		// Build all slots once and toggle visibility per page. Removing hovered buttons would leave
		// a live hover callback with no parent, which can crash the tooltip code.
		slots = new InventorySlot[TerrariaAccessoryCatalog.ALL.length];
		for (int i = 0; i < slots.length; i++){
			final TerrariaAccessory accessory = new TerrariaAccessory(TerrariaAccessoryCatalog.ALL[i]);
			accessory.identify();
			InventorySlot slot = new InventorySlot(accessory){
				@Override
				protected void onClick(){
					super.onClick();
					choose(accessory);
				}
			};
			int withinPage = i % PAGE_SIZE;
			slot.setRect(MARGIN + (withinPage % COLS) * (SLOT + GAP),
					gridY + (withinPage / COLS) * (SLOT + GAP), SLOT, SLOT);
			slot.visible = false;
			grid.add(slot);
			slots[i] = slot;
		}

		refreshPage();

		resize(width, (int)Math.ceil(pos));
	}

	private void refreshPage(){
		int start = page * PAGE_SIZE;
		for (int i = 0; i < slots.length; i++){
			slots[i].visible = i >= start && i < start + PAGE_SIZE;
		}

		prev.enable(page > 0);
		next.enable(page + 1 < pages);
		pageLabel.text((page + 1) + " / " + pages);
		pageLabel.setPos((width - pageLabel.width()) / 2f, gridY + GRID_HEIGHT + 5);
		PixelScene.align(pageLabel);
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
