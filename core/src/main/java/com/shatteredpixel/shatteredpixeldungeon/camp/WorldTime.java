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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;

/**
 * 世界时钟：一次完整昼夜 2500 个回合，按季节改变白昼长度。
 * 一个回合 = 英雄的一次行动；营地和出击地图共用同一套时间。
 */
public class WorldTime {

	/** 一整个昼夜的回合数。 */
	public static final int FULL_CYCLE = 2500;
	/** 黎明/黄昏各占的回合数。 */
	public static final int TWILIGHT = 250;
	/** 新游戏的起始时间：第 1 天上午。 */
	public static final int START_TURN = 600;

	public enum Phase {
		DAWN("黎明"), DAY("白天"), DUSK("黄昏"), NIGHT("夜晚");

		public final String label;
		Phase(String label) { this.label = label; }
	}

	public enum Season {
		SPRING("春"), SUMMER("夏"), AUTUMN("秋"), WINTER("冬");

		public final String label;
		Season(String label) { this.label = label; }

		public Season next() {
			return values()[(ordinal() + 1) % values().length];
		}
	}

	private WorldTime() {}

	/** 每个英雄回合推进一次世界时间，并顺带让天气状态机走一步。 */
	public static void onHeroTurn() {
		// 营地长按休息时由 CampEnvironment 按真实时间推进，避免等待时时钟不动
		if (Dungeon.hero != null && Dungeon.hero.resting && Dungeon.level instanceof CampLevel) {
			return;
		}
		advanceTurn();
	}

	public static void advanceRestTurn() {
		advanceTurn();
	}

	private static void advanceTurn() {
		Dungeon.cycleTurn++;
		CampWeather.update();
	}

	public static void reset() {
		Dungeon.cycleTurn = START_TURN;
		CampWeather.reset();
	}

	/** 睡到第二天黎明。 */
	public static void sleepUntilDawn() {
		int nextDay = Dungeon.cycleTurn / FULL_CYCLE + 1;
		Dungeon.cycleTurn = nextDay * FULL_CYCLE + 60;
		CampWeather.sleepToMorning();
	}

	/** 睡到当天/下一天入夜。 */
	public static void sleepUntilNight() {
		int nightStart = 2 * TWILIGHT + dayLength();
		int target = dayIndex() * FULL_CYCLE + nightStart + 60;
		if (target <= Dungeon.cycleTurn) {
			target += FULL_CYCLE;
		}
		Dungeon.cycleTurn = target;
		CampWeather.sleepToMorning();
	}
	public static int dayIndex() {
		//第 0 天是第 1 天
		return Dungeon.cycleTurn / FULL_CYCLE;
	}

	public static int dayNumber() {
		return dayIndex() + 1;
	}

	public static int turnOfDay() {
		return Dungeon.cycleTurn % FULL_CYCLE;
	}

	public static Season season() {
		return Season.values()[(dayIndex() / 10) % 4];
	}

	/** 当前季节的白昼回合数。 */
	public static int dayLength() {
		switch (season()) {
			case SUMMER: return 1500;
			case WINTER: return 900;
			case SPRING:
			case AUTUMN:
			default:     return 1200;
		}
	}

	public static int nightLength() {
		return FULL_CYCLE - 2 * TWILIGHT - dayLength();
	}

	public static Phase phase() {
		int t = turnOfDay();
		int day = dayLength();
		if (t < TWILIGHT) {
			return Phase.DAWN;
		} else if (t < TWILIGHT + day) {
			return Phase.DAY;
		} else if (t < 2 * TWILIGHT + day) {
			return Phase.DUSK;
		} else {
			return Phase.NIGHT;
		}
	}

	/** 0..24 的小时数（带小数，用于平滑光照）。 */
	public static float hour() {
		int t = turnOfDay();
		int day = dayLength();
		int night = nightLength();
		float h;
		switch (phase()) {
			case DAWN:
				h = 5f + 2f * (t / (float) TWILIGHT);
				break;
			case DAY:
				h = 7f + 12f * ((t - TWILIGHT) / (float) day);
				break;
			case DUSK:
				h = 19f + 2f * ((t - TWILIGHT - day) / (float) TWILIGHT);
				break;
			case NIGHT:
			default:
				h = 21f + 8f * ((t - 2 * TWILIGHT - day) / (float) night);
				if (h >= 24f) h -= 24f;
				break;
		}
		if (h < 0) h += 24;
		return h;
	}

	public static String clockText() {
		float h = hour();
		int hours = (int) h;
		int minutes = (int) ((h - hours) * 60);
		if (minutes >= 60) {
			minutes = 59;
		}
		return String.format(java.util.Locale.ENGLISH, "%02d:%02d", hours, minutes);
	}

	/** 顶部 HUD 的第一行。 */
	public static String dateLabel() {
		return "第" + dayNumber() + "天 · " + season().label + " · " + clockText();
	}
}
