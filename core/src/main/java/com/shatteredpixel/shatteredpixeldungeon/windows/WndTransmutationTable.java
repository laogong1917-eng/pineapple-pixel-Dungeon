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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TransmutationTable;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class WndTransmutationTable extends Window {

	private static final int WIDTH = 120;
	private static final int HEIGHT = 180;

	private final TransmutationTable table;
	private RenderedTextBlock emcText;
	private ScrollingListPane list;

	public WndTransmutationTable( TransmutationTable table ){
		super();
		this.table = table;
		resize(WIDTH, HEIGHT);

		IconTitle title = new IconTitle(new ItemSprite(table), Messages.get(TransmutationTable.class, "title"));
		title.setRect(0, 0, WIDTH, 20);
		add(title);

		emcText = PixelScene.renderTextBlock(6);
		emcText.maxWidth(WIDTH - 4);
		add(emcText);

		RedButton convert = new RedButton(Messages.get(TransmutationTable.class, "insert"), 6) {
			@Override
			protected void onClick(){
				chooseItem();
			}
		};
		convert.setRect(0, 40, WIDTH, 16);
		add(convert);

		list = new ScrollingListPane();
		add(list);
		list.setRect(0, 60, WIDTH, HEIGHT - 64);

		refresh();
	}

	private void refresh(){
		emcText.text(Messages.get(TransmutationTable.class, "emc",
				table.emc(), TransmutationTable.MAX_EMC));
		emcText.setPos(2, 24);

		list.clear();
		ArrayList<Item> learned = table.learnedItems();
		if (learned.isEmpty()){
			list.addTitle(Messages.get(TransmutationTable.class, "no_learned"));
		} else {
			list.addTitle(Messages.get(TransmutationTable.class, "learned_header"));
			for (Item prototype : learned){
				list.addItem(new LearnedItem(prototype));
			}
		}
	}

	private void chooseItem(){
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt(){
				return Messages.get(TransmutationTable.class, "select_item");
			}

			@Override
			public boolean itemSelectable(Item item){
				return !(item instanceof TransmutationTable) && item.value() > 0;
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

	private class LearnedItem extends ScrollingListPane.ListItem {
		private final Item prototype;

		LearnedItem( Item prototype ){
			super(new ItemSprite(prototype), Messages.get(TransmutationTable.class, "learned_entry",
					prototype.name(), table.costOf(prototype)));
			this.prototype = prototype;
		}

		@Override
		public boolean onClick(float x, float y){
			if (x < this.x || x >= this.x + width() || y < this.y || y >= this.y + height()){
				return false;
			}
			if (table.take(prototype)){
				refresh();
			} else {
				GLog.w(Messages.get(TransmutationTable.class, "not_enough"));
			}
			return true;
		}
	}
}
