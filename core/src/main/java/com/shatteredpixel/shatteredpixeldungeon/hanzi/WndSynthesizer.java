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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * 物品合成器界面：物品 / Buff / 属性 三个页签。
 */
public class WndSynthesizer extends Window {

	private static final int WIDTH = 124;
	private static final int TTL_HEIGHT = 16;
	private static final int TAB_HEIGHT = 16;
	private static final int MARGIN = 2;
	private static final int LIST_TOP = 56;
	private static final int HEIGHT = 160;
	private static final int LIST_HEIGHT = HEIGHT - LIST_TOP;

	private enum Tab {ITEMS, BUFFS, STATS}

	private final ItemSynthesizer synth;
	private Tab tab = Tab.ITEMS;

	private boolean onlyAffordable = true;
	private boolean rebuildPending = false;

	private final ArrayList<Row> rows = new ArrayList<>();
	private ScrollPane pane;
	private RenderedTextBlock info;
	private final RedButton[] tabButtons = new RedButton[3];

	public WndSynthesizer(ItemSynthesizer synth) {
		super();

		this.synth = synth;
		HanziDB.ensureLoaded();

		RenderedTextBlock title = PixelScene.renderTextBlock("物品合成器", 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2);
		PixelScene.align(title);
		add(title);

		String[] labels = {"物品", "Buff", "属性"};
		Tab[] kinds = {Tab.ITEMS, Tab.BUFFS, Tab.STATS};
		int tw = (WIDTH - 2 * MARGIN) / 3;

		for (int i = 0; i < 3; i++) {
			final Tab kind = kinds[i];
			RedButton btn = new RedButton(labels[i], 7) {
				@Override
				protected void onClick() {
					super.onClick();
					if (tab != kind) {
						tab = kind;
						rebuild();
					}
				}
			};
			btn.setRect(MARGIN + i * (tw + 1), TTL_HEIGHT, tw, TAB_HEIGHT);
			add(btn);
			tabButtons[i] = btn;
		}

		info = PixelScene.renderTextBlock(6);
		info.setPos(MARGIN, TTL_HEIGHT + TAB_HEIGHT + 2);
		add(info);

		CheckBox only = new CheckBox("只看可合成") {
			@Override
			public void checked(boolean value) {
				super.checked(value);
				if (onlyAffordable != value) {
					onlyAffordable = value;
					rebuild();
				}
			}
		};
		only.checked(true);
		only.setRect(MARGIN, TTL_HEIGHT + TAB_HEIGHT + 9, WIDTH - 2 * MARGIN, 13);
		add(only);

		rebuild();
		resize(WIDTH, HEIGHT);
	}

	//合成后不能在行自己的点击回调里销毁列表，推迟到下一帧再重建
	@Override
	public void update() {
		super.update();
		if (rebuildPending) {
			rebuildPending = false;
			rebuild();
		}
	}

	// ------------------------------------------------------------ 列表

	private void rebuild() {
		for (int i = 0; i < tabButtons.length; i++) {
			tabButtons[i].textColor(i == tab.ordinal() ? 0xFFFFFF : 0x888888);
		}
		info.text("字库 " + synth.totalGlyphs() + " 字 · " + synth.distinctGlyphs() + " 种");

		if (pane != null) {
			remove(pane);
			pane.destroy();
			pane = null;
		}
		rows.clear();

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
		pane.setRect(0, LIST_TOP, WIDTH, LIST_HEIGHT);
		add(pane);

		float pos = 1;

		switch (tab) {
			case ITEMS: {
				int shown = 0;
				int limit = onlyAffordable ? 400 : 150;
				for (final HanziDB.ItemEntry entry : HanziDB.items()) {
					boolean ok = synth.hasCost(entry.cost);
					if (onlyAffordable && !ok) continue;
					if (shown++ >= limit) break;
					pos = addRow(content, pos, entry.name, entry.cost, ok, new Runnable() {
						@Override
						public void run() {
							craftItem(entry);
						}
					});
				}
				if (shown == 0) pos = addHint(content, pos, "字库还凑不齐任何物品。\n先去地牢里找字吧。");
				break;
			}
			case BUFFS: {
				int shown = 0;
				for (final HanziDB.BuffEntry entry : HanziDB.buffs()) {
					boolean ok = synth.hasCost(entry.cost);
					if (onlyAffordable && !ok) continue;
					shown++;
					pos = addRow(content, pos, entry.name + "（" + (int) entry.duration + " 回合）",
							entry.cost, ok, new Runnable() {
								@Override
								public void run() {
									craftBuff(entry);
								}
							});
				}
				if (shown == 0) pos = addHint(content, pos, "字库还凑不齐任何 Buff。");
				break;
			}
			case STATS:
			default: {
				for (final HanziDB.StatEntry entry : HanziDB.stats()) {
					boolean ok = synth.hasCost(entry.cost);
					if (onlyAffordable && !ok) continue;
					pos = addRow(content, pos, entry.name + "：" + entry.desc,
							entry.cost, ok, new Runnable() {
								@Override
								public void run() {
									craftStat(entry);
								}
							});
				}
				break;
			}
		}

		content.setSize(WIDTH, pos);
	}

	private float addRow(Component content, float top, String name, char[] cost,
	                     boolean affordable, Runnable action) {
		Row row = new Row(name, cost, affordable, action);
		row.setRect(0, top, WIDTH, row.prefHeight());
		content.add(row);
		rows.add(row);
		return top + row.height() + 1;
	}

	private float addHint(Component content, float top, String text) {
		RenderedTextBlock hint = PixelScene.renderTextBlock(text, 6);
		hint.maxWidth(WIDTH - 2 * MARGIN);
		hint.hardlight(0xAAAAAA);
		hint.setPos(MARGIN, top);
		PixelScene.align(hint);
		content.add(hint);
		return top + hint.height() + 2;
	}

	// ------------------------------------------------------------ 合成

	private void craftItem(HanziDB.ItemEntry entry) {
		Item item = HanziDB.craftItem(entry);
		if (item == null) {
			GLog.w("这些字拼不出有用的东西。");
			return;
		}

		synth.consume(entry.cost);

		if (!item.collect()) {
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		}

		GLog.p("合成出：%s（消耗 %d 个字）", entry.name, entry.cost.length);
		rebuildPending = true;
	}

	private void craftBuff(HanziDB.BuffEntry entry) {
		if (!HanziDB.applyBuff(entry)) {
			GLog.w("这个 Buff 现在附不上身。");
			return;
		}

		synth.consume(entry.cost);
		GLog.p("获得 Buff：%s（消耗 %d 个字）", entry.name, entry.cost.length);
		rebuildPending = true;
	}

	private void craftStat(HanziDB.StatEntry entry) {
		if (!HanziDB.applyStat(entry)) {
			GLog.w("强化失败了。");
			return;
		}

		synth.consume(entry.cost);
		GLog.p("属性强化：%s（消耗 %d 个字）", entry.name, entry.cost.length);
		rebuildPending = true;
	}

	// ------------------------------------------------------------ 行

	private class Row extends Component {

		private final RenderedTextBlock title;
		private final RenderedTextBlock costTxt;
		private final boolean affordable;
		private final Runnable action;

		Row(String name, char[] cost, boolean affordable, Runnable action) {
			super();
			this.affordable = affordable;
			this.action = action;

			title = PixelScene.renderTextBlock(name, 7);
			title.maxWidth(WIDTH - 2 * MARGIN);
			title.hardlight(affordable ? 0xFFFFFF : 0x777777);
			add(title);

			costTxt = PixelScene.renderTextBlock("需要 " + HanziDB.costText(cost), 6);
			costTxt.maxWidth(WIDTH - 2 * MARGIN);
			costTxt.hardlight(affordable ? 0x77FF77 : 0xFF7777);
			add(costTxt);
		}

		float prefHeight() {
			return title.height() + costTxt.height() + 3;
		}

		@Override
		protected void layout() {
			super.layout();
			title.setPos(MARGIN, y);
			costTxt.setPos(MARGIN, y + title.height() + 1);
			PixelScene.align(title);
			PixelScene.align(costTxt);
		}

		boolean click(float x, float y) {
			if (!inside(x, y)) return false;

			if (!affordable) {
				GLog.w("字库还凑不齐。");
				return true;
			}

			action.run();
			return true;
		}
	}
}
