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
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.Random;

/**
 * 简化版天气状态机：每个天气持续几百个回合，按季节权重切换到下一种。
 * 只保存 current / next / untilTurn 三个字段，读档后天气不会重置。
 */
public class CampWeather {

	public enum State {
		CLEAR("晴"),
		FAIR("多云"),
		OVERCAST("阴"),
		RAIN("小雨"),
		STORM("雷雨"),
		SNOW("雪"),
		FOG("雾");

		public final String label;
		State(String label) { this.label = label; }
	}

	private static State current = State.CLEAR;
	private static State next = State.FAIR;
	private static int untilTurn = 0;

	private static final String CURRENT = "weather_current";
	private static final String NEXT = "weather_next";
	private static final String UNTIL = "weather_until";

	private CampWeather() {}

	/** 睡醒后进入下一段天气，而不是把天气重置成晴天。 */
	public static void sleepToMorning() {
		untilTurn = Dungeon.cycleTurn;
		update();
	}
	public static void reset() {
		current = State.CLEAR;
		next = State.FAIR;
		untilTurn = Dungeon.cycleTurn + 700;
	}

	/** 每个英雄回合调用；时间到了就切换天气。 */
	public static void update() {
		if (Dungeon.cycleTurn < untilTurn) {
			return;
		}

		State old = current;
		current = next;
		next = pickNext(WorldTime.season(), current);
		untilTurn = Dungeon.cycleTurn + duration(current);

		if (Dungeon.level instanceof CampLevel && old != current) {
			GLog.h(message(current));
		}
	}

	private static String message(State state) {
		switch (state) {
			case CLEAR:    return "云层散开，天色放晴。";
			case FAIR:     return "风把云推开了些。";
			case OVERCAST: return "天色暗了下来，云压得很低。";
			case RAIN:     return "开始下雨了，雨点打在地面和帐篷上。";
			case STORM:    return "雷声滚过营地，风也大了起来。";
			case SNOW:     return "下雪了，营地慢慢被白色盖住。";
			case FOG:      return "起了雾，树林变得影影绰绰。";
			default:       return "天气变了。";
		}
	}

	private static State pickNext(WorldTime.Season season, State current) {
		State[] pool = new State[7];
		int[] weights = new int[7];
		int n = 0;

		switch (season) {
			case SPRING:
				n = add(pool, weights, n, State.CLEAR, 25);
				n = add(pool, weights, n, State.FAIR, 25);
				n = add(pool, weights, n, State.OVERCAST, 15);
				n = add(pool, weights, n, State.RAIN, 20);
				n = add(pool, weights, n, State.FOG, 15);
				break;
			case SUMMER:
				n = add(pool, weights, n, State.CLEAR, 40);
				n = add(pool, weights, n, State.FAIR, 25);
				n = add(pool, weights, n, State.OVERCAST, 5);
				n = add(pool, weights, n, State.RAIN, 15);
				n = add(pool, weights, n, State.STORM, 15);
				break;
			case AUTUMN:
				n = add(pool, weights, n, State.CLEAR, 10);
				n = add(pool, weights, n, State.FAIR, 25);
				n = add(pool, weights, n, State.OVERCAST, 20);
				n = add(pool, weights, n, State.RAIN, 25);
				n = add(pool, weights, n, State.FOG, 20);
				break;
			case WINTER:
				n = add(pool, weights, n, State.CLEAR, 10);
				n = add(pool, weights, n, State.FAIR, 15);
				n = add(pool, weights, n, State.OVERCAST, 25);
				n = add(pool, weights, n, State.SNOW, 40);
				n = add(pool, weights, n, State.FOG, 10);
				break;
		}

		Random rng = new Random(Dungeon.seed
				^ (Dungeon.cycleTurn * 0x9E3779B97F4A7C15L)
				^ ((long) season.ordinal() << 32)
				^ (current.ordinal() * 0xBF58476D1CE4E5B9L));

		State result = current;
		for (int tries = 0; tries < 4 && result == current; tries++) {
			int total = 0;
			for (int i = 0; i < n; i++) total += weights[i];
			int roll = rng.nextInt(total);
			for (int i = 0; i < n; i++) {
				roll -= weights[i];
				if (roll < 0) {
					result = pool[i];
					break;
				}
			}
		}
		return result;
	}

	private static int add(State[] pool, int[] weights, int n, State s, int w) {
		pool[n] = s;
		weights[n] = w;
		return n + 1;
	}

	private static int duration(State state) {
		Random rng = new Random(Dungeon.cycleTurn ^ Dungeon.seed);
		switch (state) {
			case CLEAR:    return 650 + rng.nextInt(450);
			case FAIR:     return 550 + rng.nextInt(350);
			case OVERCAST: return 400 + rng.nextInt(300);
			case RAIN:     return 280 + rng.nextInt(260);
			case STORM:    return 160 + rng.nextInt(160);
			case SNOW:     return 420 + rng.nextInt(320);
			case FOG:      return 220 + rng.nextInt(220);
			default:       return 400;
		}
	}

	public static State state() {
		return current;
	}

	public static State next() {
		return next;
	}

	public static String label() {
		return current.label;
	}

	public static String forecastLabel() {
		return next.label;
	}

	public static boolean isRain() {
		return current == State.RAIN || current == State.STORM;
	}

	public static boolean isSnow() {
		return current == State.SNOW;
	}

	public static boolean isStorm() {
		return current == State.STORM;
	}

	public static boolean isFog() {
		return current == State.FOG;
	}

	public static boolean isClear() {
		return current == State.CLEAR || current == State.FAIR;
	}

	public static boolean isOvercast() {
		return current == State.OVERCAST;
	}

	/** 雨雪强度 0..1，给粒子密度和透明度用。 */
	public static float intensity() {
		switch (current) {
			case RAIN:  return 0.55f;
			case STORM: return 1f;
			case SNOW:  return 0.7f;
			case FOG:   return 0.5f;
			default:    return 0f;
		}
	}

	/** 树摆动用的风速，晴天也有微风。 */
	public static float campWind() {
		switch (current) {
			case STORM:    return 14f;
			case RAIN:     return 8f;
			case SNOW:     return 5f;
			case OVERCAST: return 4f;
			case FAIR:     return 3f;
			case FOG:      return 1.5f;
			case CLEAR:
			default:       return 2f;
		}
	}

	/** 风吹向的方向（弧度），随世界时间缓慢变化。 */
	public static float windAngle() {
		return (Dungeon.cycleTurn * 0.00045f + current.ordinal() * 0.9f) % (float)(Math.PI * 2);
	}
	/** 风向/风速（像素每秒，屏幕空间）。 */
	public static float wind() {
		switch (current) {
			case RAIN:  return 24f;
			case STORM: return 80f;
			case SNOW:  return 10f;
			default:    return 0f;
		}
	}

	/** 测试/调试用：强制切到某种天气。 */
	public static void force(State state) {
		current = state;
		next = state == State.CLEAR ? State.FAIR : State.CLEAR;
		untilTurn = Integer.MAX_VALUE;
	}

	public static void store(Bundle bundle) {
		bundle.put(CURRENT, current.name());
		bundle.put(NEXT, next.name());
		bundle.put(UNTIL, untilTurn);
	}

	public static void restore(Bundle bundle) {
		if (bundle.contains(CURRENT)) {
			try {
				current = State.valueOf(bundle.getString(CURRENT));
			} catch (IllegalArgumentException e) {
				current = State.CLEAR;
			}
		} else {
			current = State.CLEAR;
		}
		if (bundle.contains(NEXT)) {
			try {
				next = State.valueOf(bundle.getString(NEXT));
			} catch (IllegalArgumentException e) {
				next = State.FAIR;
			}
		} else {
			next = State.FAIR;
		}
		untilTurn = bundle.contains(UNTIL) ? bundle.getInt(UNTIL) : Dungeon.cycleTurn + 700;
	}
}
