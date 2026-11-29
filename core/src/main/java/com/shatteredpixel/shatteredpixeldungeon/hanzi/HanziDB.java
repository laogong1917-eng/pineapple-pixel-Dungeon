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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 汉字数据库。
 *
 * 所有汉字都直接从游戏自带的中文翻译（items_zh.properties / actors_zh.properties）里
 * 拆分出来，因此不需要额外的字库文件：池子里出现的每一个字，都来自地牢里某件物品或
 * 某个 Buff 的中文名。
 */
public class HanziDB {

	private static final String PRE = "com.shatteredpixel.shatteredpixeldungeon.";

	//属性词别名：输入这些也能触发对应属性，扣的是实际输入的字
	private static final String[] STAT_ALIASES = {"回血", "回复", "力气"};

	//万用字：合成时能顶替任意一个汉字
	public static final char WILDCARD = '＊';

	//关键汉字：属性词/别名，以及「升级」这类只出现在极少数名字里、
	//但玩家经常要用的字。它们额外获得 PRIORITY_BONUS 的掉落权重。
	private static final String PRIORITY_CHARS = "力量生命治疗金币升级回血回复力气";
	private static final int PRIORITY_BONUS = 120;
	//每个汉字的最低权重，避免只出现一次的字几乎永远掉不出来
	private static final int MIN_CHAR_WEIGHT = 3;

	// 汉字池（含权重：出现在越多名字里的字越常见，也就越容易掉落）
	private static final LinkedHashMap<Character, Integer> charWeights = new LinkedHashMap<>();
	private static char[] pool = new char[0];
	private static int[] poolCumulative = new int[0];
	private static int poolTotalWeight = 0;

	// key 形如 "items.weapon.melee.sword.name"，值为中文名
	private static final LinkedHashMap<String, String> zhNames = new LinkedHashMap<>();

	private static final ArrayList<ItemEntry> itemEntries = new ArrayList<>();
	private static final ArrayList<BuffEntry> buffEntries = new ArrayList<>();
	private static final ArrayList<StatEntry> statEntries = new ArrayList<>();

	private static boolean loaded = false;

	public static class ItemEntry {
		public final Class<? extends Item> cls;
		public final String name;
		public final char[] cost;
		//关键词：名字开头最多两个字，输入它也能合成（模糊合成），只消耗这两个字
		public final String keyword;
		public final String category;
		//只能靠完整名字输入合成，不出现在「名字包含即候选」的列表里
		public final boolean exactOnly;

		ItemEntry(Class<? extends Item> cls, String name, char[] cost) {
			this(cls, name, cost, "其它", false);
		}

		ItemEntry(Class<? extends Item> cls, String name, char[] cost, String category, boolean exactOnly) {
			this.cls = cls;
			this.name = name;
			this.cost = cost;
			this.category = category;
			this.exactOnly = exactOnly;
			this.keyword = new String(cost, 0, Math.min(2, cost.length));
		}
	}

	public static class BuffEntry {
		public final Class<? extends Buff> cls;
		public final String name;
		public final char[] cost;
		public final float duration;

		BuffEntry(Class<? extends Buff> cls, String name, char[] cost, float duration) {
			this.cls = cls;
			this.name = name;
			this.cost = cost;
			this.duration = duration;
		}
	}

	public enum StatType {
		STRENGTH, LIFE, HEAL, GOLD
	}

	public static class StatEntry {
		public final String name;
		public final String desc;
		public final char[] cost;
		public final StatType type;

		StatEntry(String name, String desc, char[] cost, StatType type) {
			this.name = name;
			this.desc = desc;
			this.cost = cost;
			this.type = type;
		}
	}

	// ---------------------------------------------------------------- 加载

	public static synchronized void ensureLoaded() {
		if (loaded) return;
		loaded = true;

		readNames("messages/items/items_zh.properties");
		readNames("messages/actors/actors_zh.properties");

		buildItems();
		buildBuffs();
		buildStats();
		//字池必须在目录建好之后再算：只保留真正用得上的字
		buildPool();
	}

	private static void readNames(String path) {
		try {
			FileHandle fh = Gdx.files.internal(path);
			if (fh == null || !fh.exists()) return;

			BufferedReader reader = new BufferedReader(fh.reader("UTF-8"));
			try {
				String line;
				while ((line = reader.readLine()) != null) {
					line = line.trim();
					if (line.isEmpty() || line.charAt(0) == '#' || line.charAt(0) == '!') continue;
					int eq = line.indexOf('=');
					if (eq <= 0) continue;

					String key = line.substring(0, eq).trim().toLowerCase(Locale.ENGLISH);
					if (!key.endsWith(".name")) continue;

					String value = line.substring(eq + 1).trim().replace("\\n", " ");
					if (!value.isEmpty()) zhNames.put(key, value);
				}
			} finally {
				reader.close();
			}
		} catch (IOException e) {
			Gdx.app.error("HanziDB", "无法读取中文名称表: " + path, e);
		}
	}

	private static void buildPool() {
		//字池只收录「用得上」的字：出现在可合成物品名、可合成 Buff 名、
		//属性词及其别名里的汉字。名字里拆出来但合成用不到的字一律不进池子。
		ArrayList<String> sources = new ArrayList<>();
		for (ItemEntry e : itemEntries) sources.add(e.name);
		for (BuffEntry e : buffEntries) sources.add(e.name);
		for (StatEntry e : statEntries) sources.add(e.name);
		for (String alias : STAT_ALIASES) sources.add(alias);

		LinkedHashMap<Character, Integer> weights = new LinkedHashMap<>();
		for (String name : sources) {
			for (char c : name.toCharArray()) {
				if (!isHan(c)) continue;
				Integer w = weights.get(c);
				weights.put(c, w == null ? 1 : w + 1);
			}
		}

		//保底：只出现在一个名字里的字也别低到几乎掉不出来
		for (Map.Entry<Character, Integer> e : weights.entrySet()) {
			if (e.getValue() < MIN_CHAR_WEIGHT) {
				e.setValue(MIN_CHAR_WEIGHT);
			}
		}

		//给「关键汉字」额外加权：力量/升级这类字只在少数几个名字里出现，
		//按出现次数加权的话几乎掉不到，这里给它们补一大截权重。
		for (Map.Entry<Character, Integer> e : weights.entrySet()) {
			if (PRIORITY_CHARS.indexOf(e.getKey()) >= 0) {
				e.setValue(e.getValue() + PRIORITY_BONUS);
			}
		}

		ArrayList<Character> chars = new ArrayList<>(weights.keySet());
		Collections.sort(chars);

		charWeights.clear();
		for (Character c : chars) charWeights.put(c, weights.get(c));

		pool = new char[chars.size()];
		poolCumulative = new int[chars.size()];
		int total = 0;
		for (int i = 0; i < chars.size(); i++) {
			pool[i] = chars.get(i);
			total += weights.get(chars.get(i));
			poolCumulative[i] = total;
		}
		poolTotalWeight = total;
	}

	/** 某个汉字在单次掉落里的概率，用于调试/校验。 */
	public static float chance(char c) {
		ensureLoaded();
		Integer w = charWeights.get(c);
		if (w == null || poolTotalWeight == 0) return 0f;
		return w / (float) poolTotalWeight;
	}

	private static void buildItems() {
		LinkedHashSet<Class<?>> seen = new LinkedHashSet<>();

		//图鉴（Catalog）里登记的就是游戏里所有正式物品，先把它们全收进来
		for (Catalog catalog : Catalog.values()) {
			for (Class<?> c : catalog.items()) {
				addItemClass(seen, c, catalogLabel(catalog));
			}
		}

		//再用生成表补一遍，避免有物品没登记进图鉴
		for (Generator.Category cat : Generator.Category.values()) {
			if (cat == null || cat == Generator.Category.GOLD) continue;
			if (cat.classes == null) continue;

			for (Class<?> c : cat.classes) {
				addItemClass(seen, c, "其它");
			}
		}

		Collections.sort(itemEntries, new Comparator<ItemEntry>() {
			@Override
			public int compare(ItemEntry a, ItemEntry b) {
				if (a.cost.length != b.cost.length) return a.cost.length - b.cost.length;
				return a.name.compareTo(b.name);
			}
		});
	}

	@SuppressWarnings("unchecked")
	private static boolean addItemClass(LinkedHashSet<Class<?>> seen, Class<?> c, String category) {
		if (c == null || !Item.class.isAssignableFrom(c)) return false;
		//金币不进合成目录（护符按需求允许合成）
		if (c == Gold.class) return false;
		if (!seen.add(c)) return false;
		if (!instantiable(c)) return false;

		String name = zhName(c);
		if (name == null) name = Messages.get(c, "name");
		if (name == null || name.trim().isEmpty()) return false;
		if (name.contains("%")) return false;

		char[] cost = hanChars(name);
		if (cost.length == 0) return false;

		boolean exactOnly = (c == Amulet.class);
		itemEntries.add(new ItemEntry((Class<? extends Item>) c, name.trim(), cost, category, exactOnly));
		return true;
	}

	/** 物品按图鉴分类分组，组内按合成所需字数排序。 */
	public static LinkedHashMap<String, ArrayList<ItemEntry>> itemsByCategory() {
		ensureLoaded();
		LinkedHashMap<String, ArrayList<ItemEntry>> map = new LinkedHashMap<>();
		for (Catalog catalog : Catalog.values()) {
			String label = catalogLabel(catalog);
			if (map.containsKey(label)) continue;
			ArrayList<ItemEntry> list = new ArrayList<>();
			for (ItemEntry e : itemEntries) {
				if (e.category.equals(label)) list.add(e);
			}
			if (!list.isEmpty()) map.put(label, list);
		}
		ArrayList<ItemEntry> others = new ArrayList<>();
		for (ItemEntry e : itemEntries) {
			if (e.category.equals("其它")) others.add(e);
		}
		if (!others.isEmpty()) map.put("其它", others);
		return map;
	}

	private static String catalogLabel(Catalog catalog) {
		switch (catalog) {
			case MELEE_WEAPONS:    return "近战武器";
			case ARMOR:            return "护甲";
			case ENCHANTMENTS:     return "附魔";
			case GLYPHS:           return "符文";
			case THROWN_WEAPONS:   return "投掷武器";
			case WANDS:            return "法杖";
			case RINGS:            return "戒指";
			case ARTIFACTS:        return "神器";
			case TRINKETS:         return "饰品";
			case MISC_EQUIPMENT:   return "其它装备";
			case POTIONS:          return "药剂";
			case SEEDS:            return "种子";
			case SCROLLS:          return "卷轴";
			case STONES:           return "符石";
			case FOOD:             return "食物";
			case EXOTIC_POTIONS:   return "异域药剂";
			case EXOTIC_SCROLLS:   return "异域卷轴";
			case BOMBS:            return "炸弹";
			case TIPPED_DARTS:     return "毒镖";
			case BREWS_ELIXIRS:    return "灵药";
			case SPELLS:           return "法术";
			case MISC_CONSUMABLES: return "其它消耗品";
			default:               return "其它";
		}
	}

	private static void buildBuffs() {
		for (String[] def : BUFF_WHITELIST) {
			String simpleName = def[0];
			float duration = Float.parseFloat(def[1]);

			Class<?> cls;
			try {
				cls = Class.forName(PRE + "actors.buffs." + simpleName);
			} catch (Throwable t) {
				continue;
			}
			if (!Buff.class.isAssignableFrom(cls) || !instantiable(cls)) continue;

			String name = zhName(cls);
			if (name == null) continue;

			char[] cost = hanChars(name);
			if (cost.length == 0) continue;

			@SuppressWarnings("unchecked")
			Class<? extends Buff> buffCls = (Class<? extends Buff>) cls;
			buffEntries.add(new BuffEntry(buffCls, name.trim(), cost, duration));
		}
	}

	private static void buildStats() {
		statEntries.add(new StatEntry("力量", "永久 +1 力量（并提高少量生命上限）",
				hanChars("力量"), StatType.STRENGTH));
		statEntries.add(new StatEntry("生命", "永久 +5 生命上限并回复 5 点生命",
				hanChars("生命"), StatType.LIFE));
		statEntries.add(new StatEntry("治疗", "立刻回满生命值",
				hanChars("治疗"), StatType.HEAL));
		statEntries.add(new StatEntry("金币", "获得 50 枚金币",
				hanChars("金币"), StatType.GOLD));
	}

	// 允许合成的 Buff：名字 -> {类名, 时长(秒)}
	private static final String[][] BUFF_WHITELIST = new String[][]{
			{"Haste", "20"}, {"GreaterHaste", "20"}, {"Invisibility", "20"},
			{"Levitation", "30"}, {"Regeneration", "30"}, {"Recharging", "30"},
			{"Adrenaline", "20"}, {"Berserk", "20"}, {"Blessed", "20"},
			{"Blur", "20"}, {"Foresight", "60"}, {"MindVision", "60"},
			{"Might", "30"}, {"Barkskin", "20"}, {"FireImbue", "30"},
			{"FrostImbue", "30"}, {"ToxicImbue", "30"}, {"Shield", "20"},
			{"WellFed", "100"}, {"Poison", "20"}, {"Burning", "10"},
			{"Bleeding", "20"}, {"Blindness", "15"}, {"Slow", "15"},
			{"Weakness", "20"}, {"Vertigo", "15"}, {"Drowsy", "15"},
			{"Vulnerable", "20"}, {"Ooze", "15"}, {"Corrosion", "15"},
			{"Paralysis", "5"}, {"Charm", "10"}, {"Sleep", "10"},
	};

	// ---------------------------------------------------------------- 查询

	public static boolean isHan(char c) {
		return (c >= 0x4E00 && c <= 0x9FFF)
				|| (c >= 0x3400 && c <= 0x4DBF)
				|| (c >= 0xF900 && c <= 0xFAFF);
	}

	public static char[] hanChars(String s) {
		if (s == null) return new char[0];
		StringBuilder sb = new StringBuilder();
		for (char c : s.toCharArray()) {
			if (isHan(c)) sb.append(c);
		}
		char[] out = new char[sb.length()];
		sb.getChars(0, sb.length(), out, 0);
		return out;
	}

	public static String zhName(Class<?> cls) {
		if (cls == null) return null;
		String key = cls.getName();
		if (key.startsWith(PRE)) key = key.substring(PRE.length());
		return zhNames.get(key.toLowerCase(Locale.ENGLISH) + ".name");
	}

	/** 按权重随机取一个汉字（常见字更容易掉落）。 */
	public static char randomChar() {
		ensureLoaded();
		if (pool.length == 0) return '字';
		int roll = Random.Int(poolTotalWeight);
		int index = 0;
		while (index < poolCumulative.length - 1 && roll >= poolCumulative[index]) index++;
		return pool[index];
	}

	public static int poolSize() {
		ensureLoaded();
		return pool.length;
	}

	public static List<ItemEntry> items() {
		ensureLoaded();
		return itemEntries;
	}

	public static List<BuffEntry> buffs() {
		ensureLoaded();
		return buffEntries;
	}

	public static List<StatEntry> stats() {
		ensureLoaded();
		return statEntries;
	}

	// ---------------------------------------------------------------- 按输入文字查找

	/** 去掉空白与标点，只保留汉字与字母数字，便于把玩家输入与名称对齐。 */
	public static String normalize(String s) {
		if (s == null) return "";
		StringBuilder sb = new StringBuilder();
		for (char c : s.toCharArray()) {
			if (isHan(c)) {
				sb.append(c);
			} else if (c < 128 && Character.isLetterOrDigit(c)) {
				sb.append(Character.toLowerCase(c));
			}
		}
		return sb.toString();
	}

	public static StatEntry statByText(String text) {
		ensureLoaded();
		String q = normalize(text);
		if (q.isEmpty()) return null;

		//常见别名，效果与标准词相同，消耗的仍是玩家实际输入的字
		if (q.equals("回血") || q.equals("回复")) {
			q = "治疗";
		} else if (q.equals("力气")) {
			q = "力量";
		}

		for (StatEntry e : statEntries) {
			if (normalize(e.name).equals(q)) return e;
		}
		return null;
	}

	public static ItemEntry itemByExactName(String text) {
		ensureLoaded();
		String q = normalize(text);
		if (q.isEmpty()) return null;
		for (ItemEntry e : itemEntries) {
			if (normalize(e.name).equals(q)) return e;
		}
		return null;
	}

	/** 模糊合成：输入物品名字开头的关键字（最多两字）。 */
	public static List<ItemEntry> itemsByKeyword(String text) {
		ensureLoaded();
		ArrayList<ItemEntry> out = new ArrayList<>();
		String q = normalize(text);
		if (q.isEmpty()) return out;
		for (ItemEntry e : itemEntries) {
			if (e.exactOnly) continue;
			if (normalize(e.keyword).equals(q)) out.add(e);
		}
		return out;
	}

	public static BuffEntry buffByExactName(String text) {
		ensureLoaded();
		String q = normalize(text);
		if (q.isEmpty()) return null;
		for (BuffEntry e : buffEntries) {
			if (normalize(e.name).equals(q)) return e;
		}
		return null;
	}

	/** 名称里包含输入内容的物品，作为「没写全名」时的候选。 */
	public static List<ItemEntry> itemCandidates(String text, int limit) {
		ensureLoaded();
		ArrayList<ItemEntry> out = new ArrayList<>();
		String q = normalize(text);
		if (q.isEmpty()) return out;
		for (ItemEntry e : itemEntries) {
			if (e.exactOnly) continue;
			if (normalize(e.name).contains(q)) {
				out.add(e);
				if (out.size() >= limit) break;
			}
		}
		return out;
	}

	/** 名称里包含输入内容的 Buff。 */
	public static List<BuffEntry> buffCandidates(String text, int limit) {
		ensureLoaded();
		ArrayList<BuffEntry> out = new ArrayList<>();
		String q = normalize(text);
		if (q.isEmpty()) return out;
		for (BuffEntry e : buffEntries) {
			if (normalize(e.name).contains(q)) {
				out.add(e);
				if (out.size() >= limit) break;
			}
		}
		return out;
	}

	/** 字库里缺哪些字，例如 "缺：剑×1 短×2"；够用时返回 null。 */
	public static String missingText(Map<Character, Integer> have, char[] cost) {
		LinkedHashMap<Character, Integer> need = new LinkedHashMap<>();
		for (char c : cost) {
			Integer n = need.get(c);
			need.put(c, n == null ? 1 : n + 1);
		}

		int shortfall = 0;
		for (Map.Entry<Character, Integer> e : need.entrySet()) {
			int owned = have.containsKey(e.getKey()) ? have.get(e.getKey()) : 0;
			if (owned < e.getValue()) shortfall += e.getValue() - owned;
		}

		Integer wild = have.get(WILDCARD);
		int wildCount = wild == null ? 0 : wild;

		//万用字够抵，就不算缺
		if (shortfall <= wildCount) return null;

		StringBuilder sb = new StringBuilder();
		for (Map.Entry<Character, Integer> e : need.entrySet()) {
			int owned = have.containsKey(e.getKey()) ? have.get(e.getKey()) : 0;
			if (owned < e.getValue()) {
				if (sb.length() > 0) sb.append(' ');
				sb.append(e.getKey()).append('×').append(e.getValue() - owned);
			}
		}
		if (wildCount > 0) {
			sb.append("（＊可抵 ").append(wildCount).append('）');
		}
		return sb.toString();
	}

	// ---------------------------------------------------------------- 消耗判定

	/** 判断已有字库里是否凑得齐 cost 里的每一个字。 */
	public static boolean canAfford(Map<Character, Integer> have, char[] cost) {
		if (cost.length == 0) return false;
		int[] need = new int[cost.length];
		int distinct = 0;
		char[] keys = new char[cost.length];
		for (char c : cost) {
			int idx = -1;
			for (int i = 0; i < distinct; i++) {
				if (keys[i] == c) { idx = i; break; }
			}
			if (idx == -1) { keys[distinct] = c; idx = distinct; distinct++; }
			need[idx]++;
		}
		int shortfall = 0;
		for (int i = 0; i < distinct; i++) {
			if (keys[i] == WILDCARD) continue;
			Integer n = have.get(keys[i]);
			int owned = n == null ? 0 : n;
			if (owned < need[i]) shortfall += need[i] - owned;
		}
		if (shortfall == 0) return true;
		Integer wild = have.get(WILDCARD);
		return wild != null && wild >= shortfall;
	}

	public static String costText(char[] cost) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < cost.length; i++) {
			if (i > 0) sb.append(' ');
			sb.append(cost[i]);
		}
		return sb.toString();
	}

	public static Item craftItem(ItemEntry entry) {
		Item item = Reflection.newInstance(entry.cls);
		if (item == null) return null;
		try {
			item.random();
		} catch (Throwable ignored) {
			//有些物品的 random() 会做额外检查，失败时保留基础物品
		}
		return item;
	}

	@SuppressWarnings("unchecked")
	public static boolean applyBuff(BuffEntry entry) {
		Hero hero = Dungeon.hero;
		if (hero == null) return false;
		try {
			if (FlavourBuff.class.isAssignableFrom(entry.cls)) {
				Buff.affect(hero, (Class<? extends FlavourBuff>) (Class<?>) entry.cls, entry.duration);
			} else {
				Buff.affect(hero, entry.cls);
			}
			return true;
		} catch (Throwable t) {
			//某些 Buff 在特定情况下无法附着（例如免疫），忽略即可
			return false;
		}
	}

	public static boolean applyStat(StatEntry entry) {
		Hero hero = Dungeon.hero;
		if (hero == null) return false;

		switch (entry.type) {
			case STRENGTH:
				hero.STR++;
				hero.HT += 5;
				hero.HP += 5;
				break;
			case LIFE:
				hero.HT += 5;
				hero.HP = Math.min(hero.HT, hero.HP + 5);
				break;
			case HEAL:
				hero.HP = hero.HT;
				break;
			case GOLD:
				Dungeon.gold += 50;
				break;
			default:
				return false;
		}
		return true;
	}

	private static boolean instantiable(Class<?> c) {
		if (java.lang.reflect.Modifier.isAbstract(c.getModifiers())) return false;
		try {
			c.getConstructor();
			return true;
		} catch (NoSuchMethodException e) {
			return false;
		}
	}
}
