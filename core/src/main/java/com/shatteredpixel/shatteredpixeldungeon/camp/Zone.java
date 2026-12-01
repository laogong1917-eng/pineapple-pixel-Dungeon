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

package com.shatteredpixel.shatteredpixeldungeon.camp;

/**
 * 一次「出击」可以去的搜刮地点。
 *
 * depth 决定关卡生成器使用的地区与难度（2 下水道、7 监狱、12 矿坑、17 城区、22 王陵）。
 * danger 只用于界面展示与额外物资数量。
 */
public enum Zone {

	DRAINS  ("排水隧洞", 2,  1, "潮湿的排水管网，鼠群和腐物是这里的常客。", "食物、药水与零碎补给"),
	PRISON  ("废弃监狱", 7,  2, "被遗弃的看守所，铁门后还锁着不少东西。", "武器、护甲与工具"),
	MINES   ("塌陷矿坑", 12, 3, "矿道已经塌了一半，深处仍有人活动。", "矿石、法杖与稀有材料"),
	CITY    ("废墟城区", 17, 4, "曾经的商业区，物资最密集，也最危险。", "高级装备与大量物资"),
	TOMB    ("王陵地宫", 22, 5, "古老王陵的入口，只有疯子才会独自进去。", "顶级战利品，极度危险");

	private final String title;
	private final int depth;
	private final int danger;
	private final String desc;
	private final String lootHint;

	Zone(String title, int depth, int danger, String desc, String lootHint) {
		this.title = title;
		this.depth = depth;
		this.danger = danger;
		this.desc = desc;
		this.lootHint = lootHint;
	}

	public String title() {
		return title;
	}

	public int depth() {
		return depth;
	}

	public int danger() {
		return danger;
	}

	public String desc() {
		return desc;
	}

	public String lootHint() {
		return lootHint;
	}

	public String dangerStars() {
		//不用 ★ 之类的符号，避免字体缺字
		return "危险度 " + danger + "/5";
	}

	/** 额外散落的物资数量，越危险的地方东西越多。 */
	public int extraLoot() {
		return 3 + danger * 2;
	}

	public static Zone byDepth(int depth) {
		for (Zone z : values()) {
			if (z.depth == depth) {
				return z;
			}
		}
		return null;
	}
}
