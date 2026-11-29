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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 物品合成器界面：玩家直接输入汉字，游戏按输入的文字消耗字库并合成。
 *
 * 输入规则：
 *  - 输入物品全名（中文名）→ 合成该物品
 *  - 输入 Buff 名（如 加速 / 隐身）→ 获得该 Buff
 *  - 输入属性词（力量 / 生命 / 治疗 / 金币）→ 强化属性，次数不限
 *  - 只输入一部分时，会列出名称包含它的候选
 */
public class WndSynthesizer extends Window {

	private static final int WIDTH = 124;
	private static final int TTL_HEIGHT = 16;
	private static final int BTN_HEIGHT = 16;
	private static final int MARGIN = 2;
	private static final int HEIGHT = 168;
	private static final int MIN_LIST = 44;

	private final ItemSynthesizer synth;

	private RenderedTextBlock status;
	private ScrollPane pane;
	private final ArrayList<Row> rows = new ArrayList<>();
	private final ArrayList<HanziDB.ItemEntry> keywordMatches = new ArrayList<>();

	private String statusText = "";
	private int statusColor = 0xAAAAAA;

	private boolean rebuildPending = false;
	private String query = "";
	private int listTop = 40;

	public WndSynthesizer(ItemSynthesizer synth) {
		super();

		this.synth = synth;
		HanziDB.ensureLoaded();

		RenderedTextBlock title = PixelScene.renderTextBlock("物品合成器", 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2, (TTL_HEIGHT - title.height()) / 2);
		PixelScene.align(title);
		add(title);

		RedButton input = new RedButton("输入汉字合成", 8) {
			@Override
			protected void onClick() {
				super.onClick();
				openInput();
			}
		};
		input.setRect(MARGIN, TTL_HEIGHT, 78, BTN_HEIGHT);
		add(input);

		RedButton names = new RedButton("名称表", 7) {
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().addToFront(new WndHanziNames(synth));
			}
		};
		names.setRect(MARGIN + 80, TTL_HEIGHT, WIDTH - 2 * MARGIN - 80, BTN_HEIGHT);
		add(names);

		status = PixelScene.renderTextBlock(6);
		status.maxWidth(WIDTH - 2 * MARGIN);
		status.setPos(MARGIN, TTL_HEIGHT + BTN_HEIGHT + 2);
		add(status);

		//先确定窗口尺寸/摄像机位置，ScrollPane 的 layout 依赖它
		resize(WIDTH, HEIGHT);
		rebuild();
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		//窗口被拖动/键盘弹出后，滚动区的摄像机需要重新对齐
		if (pane != null) pane.setRect(0, listTop, WIDTH, HEIGHT - listTop);
	}

	//重建列表要推迟到下一帧，避免在行/按钮的点击回调里销毁自己
	@Override
	public void update() {
		super.update();
		if (rebuildPending) {
			rebuildPending = false;
			rebuild();
		}
	}

	// ------------------------------------------------------------ 输入

	private void openInput() {
		//用 addToFront 而不是 GameScene.show：后者会先关掉合成器窗口，
		//玩家输完字回来就看不到结果提示了
		ShatteredPixelDungeon.scene().addToFront(new WndTextInput("输入要合成的文字",
				"输入物品全名、Buff 名或属性词（力量 / 生命 / 治疗 / 金币），会消耗对应的汉字。\n只输入一部分时会列出候选。",
				"", 24, false, "合成", "取消") {
			@Override
			public void onSelect(boolean positive, String text) {
				if (positive) {
					resolve(text);
				}
			}
		});
	}

	private void resolve(String text) {
		String q = HanziDB.normalize(text);
		query = q;

		if (q.isEmpty()) {
			setStatus("没有输入任何汉字。", 0xFF7777);
			return;
		}

		//消耗的就是玩家输入的这些字（输入别名时按别名扣字）
		char[] typedCost = HanziDB.hanChars(q);

		HanziDB.StatEntry stat = HanziDB.statByText(q);
		if (stat != null) {
			applyStat(stat, typedCost);
			return;
		}

		HanziDB.ItemEntry item = HanziDB.itemByExactName(q);
		if (item != null) {
			craftItem(item, typedCost);
			return;
		}

		HanziDB.BuffEntry buff = HanziDB.buffByExactName(q);
		if (buff != null) {
			craftBuff(buff, typedCost);
			return;
		}

		//模糊合成：名字开头最多两个字的「关键词」
		keywordMatches.clear();
		List<HanziDB.ItemEntry> byKeyword = HanziDB.itemsByKeyword(q);
		if (byKeyword.size() == 1) {
			HanziDB.ItemEntry target = byKeyword.get(0);
			craftItem(target, HanziDB.hanChars(target.keyword));
			return;
		} else if (byKeyword.size() > 1) {
			keywordMatches.addAll(byKeyword);
			setStatus("关键词「" + q + "」对应 " + byKeyword.size() + " 个物品，选一个：", 0xFFCC44);
			return;
		}

		List<HanziDB.ItemEntry> itemCandidates = HanziDB.itemCandidates(q, 8);
		List<HanziDB.BuffEntry> buffCandidates = HanziDB.buffCandidates(q, 8);

		if (itemCandidates.isEmpty() && buffCandidates.isEmpty()) {
			setStatus("没有叫「" + q + "」的物品、Buff、属性或关键词。", 0xFF7777);
		} else {
			setStatus("没有完全匹配「" + q + "」，点下面的候选来合成：", 0xFFCC44);
		}
	}

	private void setStatus(String text, int color) {
		statusText = text;
		statusColor = color;
		rebuildPending = true;
	}

	// ------------------------------------------------------------ 合成

	private void craftItem(HanziDB.ItemEntry entry, char[] cost) {
		String missing = HanziDB.missingText(synth.glyphMap(), cost);
		if (missing != null) {
			setStatus("字库不足，缺：" + missing, 0xFF7777);
			return;
		}

		Item item = HanziDB.craftItem(entry);
		if (item == null) {
			setStatus("这些字拼不出有用的东西。", 0xFF7777);
			return;
		}

		synth.consumeCost(cost);
		if (!item.collect()) {
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		}

		GLog.p("合成出：%s（消耗 %d 个字）", entry.name, cost.length);
		setStatus("合成成功：" + entry.name + "（消耗 " + cost.length + " 个字）", 0x77FF77);
		query = "";
		keywordMatches.clear();
	}

	private void craftBuff(HanziDB.BuffEntry entry, char[] cost) {
		String missing = HanziDB.missingText(synth.glyphMap(), cost);
		if (missing != null) {
			setStatus("字库不足，缺：" + missing, 0xFF7777);
			return;
		}

		if (!HanziDB.applyBuff(entry)) {
			setStatus("这个 Buff 现在附不上身。", 0xFF7777);
			return;
		}

		synth.consumeCost(cost);
		GLog.p("获得 Buff：%s（消耗 %d 个字）", entry.name, cost.length);
		setStatus("获得 Buff：" + entry.name + "（消耗 " + cost.length + " 个字）", 0x77FF77);
		query = "";
		keywordMatches.clear();
	}

	private void applyStat(HanziDB.StatEntry entry, char[] cost) {
		String missing = HanziDB.missingText(synth.glyphMap(), cost);
		if (missing != null) {
			setStatus("字库不足，缺：" + missing, 0xFF7777);
			return;
		}

		if (!HanziDB.applyStat(entry)) {
			setStatus("强化失败了。", 0xFF7777);
			return;
		}

		synth.consumeCost(cost);
		GLog.p("属性强化：%s（消耗 %d 个字）", entry.name, cost.length);
		setStatus("属性强化：" + entry.name + "（消耗 " + cost.length + " 个字，次数不限）", 0x77FF77);
		query = "";
		keywordMatches.clear();
	}

	// ------------------------------------------------------------ 列表

	private void rebuild() {
		status.text(statusText.isEmpty()
				? "字库 " + synth.totalGlyphs() + " 字 · " + synth.distinctGlyphs() + " 种"
					+ (synth.count(HanziDB.WILDCARD) > 0 ? " · ＊×" + synth.count(HanziDB.WILDCARD) : "")
					+ "。输入名字或关键词即可合成。"
				: statusText);
		status.hardlight(statusColor);
		PixelScene.align(status);

		listTop = (int) status.bottom() + 2;
		if (listTop > HEIGHT - MIN_LIST) listTop = HEIGHT - MIN_LIST;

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
		//必须先 add 再 setRect：ScrollPane.layout() 需要自己已经有 camera
		add(pane);

		float pos = 1;

		//没写全名时：把候选放在最上面
		List<HanziDB.ItemEntry> itemCandidates;
		if (!keywordMatches.isEmpty()) {
			itemCandidates = new ArrayList<>(keywordMatches);
		} else {
			itemCandidates = query.isEmpty()
					? new ArrayList<HanziDB.ItemEntry>()
					: HanziDB.itemCandidates(query, 8);
		}
		List<HanziDB.BuffEntry> buffCandidates = query.isEmpty()
				? new ArrayList<HanziDB.BuffEntry>()
				: HanziDB.buffCandidates(query, 8);

		final boolean byKeyword = !keywordMatches.isEmpty();
		for (final HanziDB.ItemEntry entry : itemCandidates) {
			final char[] cost = byKeyword ? HanziDB.hanChars(entry.keyword) : entry.cost;
			pos = addRow(content, pos, entry.name, cost, true,
					byKeyword ? "关键词" : "物品", new Runnable() {
						@Override
						public void run() {
							craftItem(entry, cost);
						}
					});
		}
		for (final HanziDB.BuffEntry entry : buffCandidates) {
			pos = addRow(content, pos, entry.name, entry.cost, true, "Buff", new Runnable() {
				@Override
				public void run() {
					craftBuff(entry, entry.cost);
				}
			});
		}

		if (pos > 1) {
			pos += 3;
			pos = addHint(content, pos, "—— 字库 ——");
		}

		//字库内容
		String bank = bankText();
		RenderedTextBlock bankTxt = PixelScene.renderTextBlock(bank, 7);
		bankTxt.maxWidth(WIDTH - 2 * MARGIN);
		bankTxt.hardlight(0xCCCCCC);
		bankTxt.setPos(MARGIN, pos);
		PixelScene.align(bankTxt);
		content.add(bankTxt);
		pos = bankTxt.bottom() + 2;

		content.setSize(WIDTH, pos);
		pane.setRect(0, listTop, WIDTH, HEIGHT - listTop);
	}

	private String bankText() {
		if (synth.distinctGlyphs() == 0) {
			return "字库还是空的。\n去地牢里杀怪、捡地上的字吧。";
		}
		return synth.glyphSummary(200);
	}

	private float addRow(Component content, float top, String name, char[] cost,
	                     boolean affordable, String kind, Runnable action) {
		Row row = new Row(name, cost, affordable, kind, action);
		row.setRect(0, top, WIDTH, row.prefHeight());
		content.add(row);
		rows.add(row);
		return top + row.height() + 1;
	}

	private float addHint(Component content, float top, String text) {
		RenderedTextBlock hint = PixelScene.renderTextBlock(text, 6);
		hint.maxWidth(WIDTH - 2 * MARGIN);
		hint.hardlight(0x888888);
		hint.setPos(MARGIN, top);
		PixelScene.align(hint);
		content.add(hint);
		return top + hint.height() + 2;
	}

	// ------------------------------------------------------------ 行

	private class Row extends Component {

		private final RenderedTextBlock title;
		private final RenderedTextBlock costTxt;
		private final boolean affordable;
		private final Runnable action;

		Row(String name, char[] cost, boolean affordable, String kind, Runnable action) {
			super();
			this.affordable = affordable;
			this.action = action;

			title = PixelScene.renderTextBlock(name + "（" + kind + "）", 7);
			title.maxWidth(WIDTH - 2 * MARGIN);
			title.hardlight(affordable ? 0xFFFFFF : 0x777777);
			add(title);

			String miss = HanziDB.missingText(synth.glyphMap(), cost);
			String costLine = miss == null
					? "需要 " + HanziDB.costText(cost)
					: "需要 " + HanziDB.costText(cost) + "  ·  缺 " + miss;

			costTxt = PixelScene.renderTextBlock(costLine, 6);
			costTxt.maxWidth(WIDTH - 2 * MARGIN);
			costTxt.hardlight(miss == null ? 0x77FF77 : 0xFF7777);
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
			action.run();
			return true;
		}
	}
}
