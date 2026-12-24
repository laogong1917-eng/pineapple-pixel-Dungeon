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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.TransmutationTable;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;

import java.util.ArrayList;

/**
 * ProjectE-inspired transmutation table UI: an input slot, an output slot,
 * an EMC bar, a grid of unlocked items, and the hero's backpack grid.
 */
public class WndTransmutationTable extends Window {

	private static final int WIDTH = 176;
	private static final int HEIGHT = 232;
	private static final long DISPLAY_EMC = 1_000_000L;
	private static final int LEARNED_GRID_Y = 88;
	private static final int LEARNED_GRID_H = 56;
	private static final int INVENTORY_GRID_Y = 158;
	private static final int INVENTORY_GRID_H = 70;

	private final TransmutationTable table;
	private RenderedTextBlock emcText;
	private RenderedTextBlock selectedText;
	private ColorBlock emcBar;
	private IconButton burnButton;
	private IconButton outputButton;
	private ScrollingGridPane learnedGrid;
	private ScrollingGridPane inventoryGrid;
	private RedButton forgetButton;
	private boolean forgetMode = false;
	private Item selected;

	public WndTransmutationTable( TransmutationTable table ){
		super();
		this.table = table;
		resize(WIDTH, HEIGHT);

		IconTitle title = new IconTitle(new ItemSprite(table), Messages.get(TransmutationTable.class, "title"));
		title.setRect(0, 0, WIDTH, 20);
		add(title);

		emcText = PixelScene.renderTextBlock(6);
		emcText.maxWidth(WIDTH - 8);
		add(emcText);

		ColorBlock emcBarBg = new ColorBlock(WIDTH - 8, 4, 0xFF2B1D3E);
		emcBarBg.x = 4; emcBarBg.y = 34;
		add(emcBarBg);

		emcBar = new ColorBlock(WIDTH - 8, 4, 0xFF9C6BFF);
		emcBar.x = 4; emcBar.y = 34;
		add(emcBar);

		ColorBlock burnBg = new ColorBlock(22, 22, 0xFF2B1D3E);
		burnBg.x = 4; burnBg.y = 40;
		add(burnBg);

		ColorBlock outputBg = new ColorBlock(22, 22, 0xFF2B1D3E);
		outputBg.x = WIDTH - 26; outputBg.y = 40;
		add(outputBg);

		burnButton = new IconButton(Icons.get(Icons.ENTER)) {
			@Override
			protected void onClick(){
				chooseItem();
			}
		};
		burnButton.setRect(6, 42, 18, 18);
		add(burnButton);

		outputButton = new IconButton(Icons.get(Icons.ARROW)) {
			@Override
			protected void onClick(){
				takeSelected();
			}
		};
		outputButton.setRect(WIDTH - 24, 42, 18, 18);
		add(outputButton);

		RenderedTextBlock burnLabel = PixelScene.renderTextBlock(Messages.get(TransmutationTable.class, "burn_label"), 6);
		burnLabel.maxWidth(30);
		burnLabel.setPos(2, 63);
		add(burnLabel);

		RenderedTextBlock outputLabel = PixelScene.renderTextBlock(Messages.get(TransmutationTable.class, "output_label"), 6);
		outputLabel.maxWidth(30);
		outputLabel.setPos(WIDTH - 28, 63);
		add(outputLabel);

		selectedText = PixelScene.renderTextBlock(6);
		selectedText.maxWidth(WIDTH - 68);
		add(selectedText);

		forgetButton = new RedButton(Messages.get(TransmutationTable.class, "forget_off"), 6) {
			@Override
			protected void onClick(){
				forgetMode = !forgetMode;
				updateForgetButton();
			}
		};
		forgetButton.setRect(4, 74, WIDTH - 8, 12);
		add(forgetButton);

		learnedGrid = new ScrollingGridPane();
		add(learnedGrid);
		learnedGrid.setRect(2, LEARNED_GRID_Y, WIDTH - 4, LEARNED_GRID_H);

		RenderedTextBlock inventoryHeader = PixelScene.renderTextBlock(Messages.get(TransmutationTable.class, "inventory_header"), 6);
		inventoryHeader.maxWidth(WIDTH - 8);
		inventoryHeader.setPos(4, 146);
		add(inventoryHeader);

		inventoryGrid = new ScrollingGridPane();
		add(inventoryGrid);
		inventoryGrid.setRect(2, INVENTORY_GRID_Y, WIDTH - 4, INVENTORY_GRID_H);

		refresh();
	}

	private void refresh(){
		emcText.text(Messages.get(TransmutationTable.class, "emc", table.emc()));
		emcText.setPos(4, 22);
		emcBar.size(Math.max(0, (WIDTH - 8) * Math.min(1f, table.emc() / (float)DISPLAY_EMC)), 4);

		if (selected == null){
			outputButton.icon(Icons.get(Icons.ARROW));
			outputButton.enable(false);
			selectedText.text(Messages.get(TransmutationTable.class, "selected_none"));
			selectedText.setPos(32, 42);
		} else {
			outputButton.icon(new ItemSprite(selected));
			outputButton.enable(true);
			String selectedName = selected.name();
			if (selected.status() != null) selectedName += "  (" + selected.status() + ")";
			selectedText.text(Messages.get(TransmutationTable.class, "selected_item",
					selectedName, table.costOf(selected)));
			selectedText.setPos(32, 40);
		}

		learnedGrid.clear();
		ArrayList<Item> learned = table.learnedItems();
		if (learned.isEmpty()){
			learnedGrid.addHeader(Messages.get(TransmutationTable.class, "no_learned"));
		} else {
			learnedGrid.addHeader(Messages.get(TransmutationTable.class, "learned_header", learned.size()));
			for (Item prototype : learned){
				learnedGrid.addItem(new LearnedItem(prototype));
			}
		}
		learnedGrid.setRect(2, LEARNED_GRID_Y, WIDTH - 4, LEARNED_GRID_H);

		inventoryGrid.clear();
		for (Item item : TransmutationTable.allItems(Dungeon.hero, true)){
			if (TransmutationTable.emcValue(item) <= 0) continue;
			inventoryGrid.addItem(new InventoryItem(item));
		}
		inventoryGrid.setRect(2, INVENTORY_GRID_Y, WIDTH - 4, INVENTORY_GRID_H);
		updateForgetButton();
	}

	private void updateForgetButton(){
		forgetButton.text(Messages.get(TransmutationTable.class, forgetMode ? "forget_on" : "forget_off"));
	}

	private void chooseItem(){
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt(){
				return Messages.get(TransmutationTable.class, "select_item");
			}

			@Override
			public Class<? extends Bag> preferredBag(){
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable(Item item){
				return !(item instanceof TransmutationTable) && TransmutationTable.emcValue(item) > 0;
			}

			@Override
			public void onSelect(Item item){
				if (item == null) return;
				if (table.absorb(item, Dungeon.hero)){
					GameScene.show(new WndTransmutationTable(table));
				} else {
					GLog.w(Messages.get(TransmutationTable.class, "cannot_convert"));
				}
			}
		});
	}

	private void takeSelected(){
		if (selected == null) return;
		if (table.take(selected)){
			refresh();
		} else {
			GLog.w(Messages.get(TransmutationTable.class, "not_enough"));
		}
	}

	private class LearnedItem extends ScrollingGridPane.GridItem {
		private final Item prototype;

		LearnedItem( Item prototype ){
			super(new ItemSprite(prototype));
			this.prototype = prototype;
		}

		@Override
		public boolean onClick(float x, float y){
			if (!inside(x, y)) return false;
			if (forgetMode){
				if (table.forget(prototype)){
					if (selected == prototype) selected = null;
					GLog.i(Messages.get(TransmutationTable.class, "forgotten", prototype.name()));
					refresh();
				}
				return true;
			}
			selected = prototype;
			refresh();
			return true;
		}
	}

	private class InventoryItem extends ScrollingGridPane.GridItem {
		private final Item item;

		InventoryItem( Item item ){
			super(new ItemSprite(item));
			this.item = item;
		}

		@Override
		public boolean onClick(float x, float y){
			if (!inside(x, y)) return false;
			if (table.absorb(item, Dungeon.hero)){
				refresh();
			} else {
				GLog.w(Messages.get(TransmutationTable.class, "cannot_convert"));
			}
			return true;
		}
	}
}
