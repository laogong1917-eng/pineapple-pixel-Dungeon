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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampKeeper;
import com.shatteredpixel.shatteredpixeldungeon.camp.CampUpgrades;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * 营地仓库：点击仓库里的物品可以取出，底部按钮可以把随身物品存进去。
 */
public class WndStash extends Window {

	private static final int WIDTH_P = 150;
	private static final int WIDTH_L = 180;

	private static final int MARGIN = 3;
	private static final int GRID_HEIGHT = 88;

	private final CampKeeper keeper;
	private final int width;

	private ScrollingGridPane grid;
	private RenderedTextBlock count;
	private float gridY;

	public WndStash(CampKeeper keeper) {
		super();
		this.keeper = keeper;
		this.width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		float pos = MARGIN;

		RenderedTextBlock title = PixelScene.renderTextBlock("营地仓库", 9);
		title.hardlight(TITLE_COLOR);
		title.setPos(MARGIN, pos);
		title.maxWidth(width - MARGIN * 2);
		add(title);
		pos = title.bottom() + 1;

		count = PixelScene.renderTextBlock(6);
		count.setPos(MARGIN, pos);
		count.maxWidth(width - MARGIN * 2);
		add(count);
		pos = count.bottom() + MARGIN;

		grid = new ScrollingGridPane();
		gridY = pos;
		add(grid);
		grid.setRect(MARGIN, pos, width - MARGIN * 2, GRID_HEIGHT);
		pos += GRID_HEIGHT + 2;

		RedButton deposit = new RedButton("存入随身物资", 7) {
			@Override
			protected void onClick() {
				super.onClick();
				openDeposit();
			}
		};
		deposit.setRect(MARGIN, pos, width - MARGIN * 2, 16);
		add(deposit);
		pos += 16 + 2;

		RedButton goldIn = new RedButton("存入全部金币", 7) {
			@Override
			protected void onClick() {
				super.onClick();
				if (Dungeon.gold <= 0) {
					GLog.w("身上没有金币。");
					return;
				}
				keeper.stashGold += Dungeon.gold;
				Dungeon.gold = 0;
				GLog.h("金币已存入仓库。");
				refresh();
			}
		};
		goldIn.setRect(MARGIN, pos, width - MARGIN * 2, 16);
		add(goldIn);
		pos += 16 + 2;

		RedButton goldOut = new RedButton("取出全部金币", 7) {
			@Override
			protected void onClick() {
				super.onClick();
				if (keeper.stashGold <= 0) {
					GLog.w("仓库里没有金币。");
					return;
				}
				Dungeon.gold += keeper.stashGold;
				keeper.stashGold = 0;
				GLog.h("金币已取出。");
				refresh();
			}
		};
		goldOut.setRect(MARGIN, pos, width - MARGIN * 2, 16);
		add(goldOut);
		pos += 16 + 2;

		RenderedTextBlock hint = PixelScene.renderTextBlock("点击仓库里的物资即可取出", 6);
		hint.setPos(MARGIN, pos);
		hint.maxWidth(width - MARGIN * 2);
		add(hint);
		pos = hint.bottom() + MARGIN;

		resize(width, (int) Math.ceil(pos));

		refresh();
	}

	private void refresh() {
		grid.clear();

		if (keeper.stash.isEmpty()) {
			count.text("仓库金币：" + keeper.stashGold + " · 仓库空空如也。");
			grid.addHeader("出去搜刮点东西吧。");
		} else {
			count.text("仓库金币：" + keeper.stashGold + " · 物资 " + keeper.stash.size() + " / " + CampUpgrades.stashCapacity());
			for (final Item item : keeper.stash) {
				ScrollingGridPane.GridItem slot = new ScrollingGridPane.GridItem(new ItemSprite(item)) {
					@Override
					public boolean onClick(float x, float y) {
						if (inside(x, y)) {
							showItem(item);
							return true;
						}
						return false;
					}
				};
				grid.addItem(slot);
			}
		}
		grid.setRect(MARGIN, gridY, width - MARGIN * 2, GRID_HEIGHT);
	}

	private void showItem(final Item item) {
		Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
		String extra = item.quantity() > 1 ? "\n\n数量：" + item.quantity() : "";
		GameScene.show(new WndOptions(item.title(), item.desc() + extra, "取出", "取消") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					withdraw(item);
				}
			}
		});
	}

	private void withdraw(Item item) {
		if (!keeper.stash.remove(item)) {
			return;
		}
		if (!item.collect()) {
			Dungeon.level.drop(item, Dungeon.hero.pos);
		}
		refresh();
	}

	private void openDeposit() {
		GameScene.show(new WndBag(Dungeon.hero.belongings.backpack, new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return "选择要存入仓库的物资";
			}

			@Override
			public boolean itemSelectable(Item item) {
				return item != null && !item.keptThoughLostInvent;
			}

			@Override
			public void onSelect(Item item) {
				if (item != null && item.quantity() > 0) {
					store(item);
				}
			}
		}));
	}

	private void store(Item item) {
		Item stored = item.detachAll(Dungeon.hero.belongings.backpack);
		if (stored == null || stored.quantity() <= 0) {
			refresh();
			return;
		}

		boolean merged = false;
		for (Item s : keeper.stash) {
			if (s.stackable && s.isSimilar(stored)) {
				s.merge(stored);
				merged = true;
				break;
			}
		}
		if (!merged) {
			if (keeper.stash.size() >= CampUpgrades.stashCapacity()) {
				stored.collect();
				GLog.w("仓库满了，去营地升级板扩建仓库。");
			} else {
				keeper.stash.add(stored);
			}
		}
		refresh();
	}
}
