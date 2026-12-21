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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

/**
 * Terraria-style weapon prefixes (modifiers). Values are multipliers, except crit,
 * which is added critical strike chance in percent.
 */
public class WeaponPrefix {

	public final String key;
	public final float damage, speed, crit, size, knockback, value;
	public final int tier;

	private WeaponPrefix(String key, float damage, float speed, float crit, float size, float knockback, float value, int tier){
		this.key = key; this.damage = damage; this.speed = speed; this.crit = crit; this.size = size;
		this.knockback = knockback; this.value = value; this.tier = tier;
	}

	public static final WeaponPrefix[] ALL = {
		new WeaponPrefix("legendary",1.15f,1.1f,5.0f,1.1f,1.15f,3.0985f,2),
		new WeaponPrefix("unreal",1.15f,1.1f,5.0f,1.0f,1.15f,3.0985f,2),
		new WeaponPrefix("mythical",1.15f,1.1f,5.0f,1.0f,1.15f,3.0985f,2),
		new WeaponPrefix("fabled",1.15f,1.0f,0.0f,1.0f,1.15f,2.7481f,2),
		new WeaponPrefix("godly",1.15f,1.0f,5.0f,1.0f,1.15f,2.1163f,2),
		new WeaponPrefix("masterful",1.15f,1.0f,0.0f,1.0f,1.05f,1.9283f,2),
		new WeaponPrefix("loyal",1.1f,1.0f,0.0f,1.0f,1.05f,1.8316f,2),
		new WeaponPrefix("savage",1.1f,1.0f,0.0f,1.1f,1.1f,1.7716f,2),
		new WeaponPrefix("deadly",1.1f,1.05f,2.0f,1.0f,1.05f,1.7538f,2),
		new WeaponPrefix("worthy",1.15f,1.0f,0.0f,1.0f,1.0f,1.6589f,2),
		new WeaponPrefix("superior",1.1f,1.0f,3.0f,1.0f,1.1f,1.6451f,2),
		new WeaponPrefix("demonic",1.15f,1.0f,5.0f,1.0f,1.0f,1.6002f,2),
		new WeaponPrefix("mystic",1.1f,1.0f,0.0f,1.0f,1.0f,1.6002f,2),
		new WeaponPrefix("staunch",1.1f,1.0f,0.0f,1.0f,1.15f,1.6002f,2),
		new WeaponPrefix("rapid",1.0f,1.15f,0.0f,1.0f,1.0f,1.6002f,2),
		new WeaponPrefix("hasty",1.0f,1.1f,0.0f,1.0f,1.0f,1.6002f,2),
		new WeaponPrefix("scraggling",1.0f,1.0f,0.0f,1.0f,1.25f,1.5625f,2),
		new WeaponPrefix("unpleasant",1.05f,1.0f,0.0f,1.0f,1.15f,1.4581f,2),
		new WeaponPrefix("intimidating",1.0f,1.0f,0.0f,1.0f,1.15f,1.4581f,2),
		new WeaponPrefix("murderous",1.07f,1.06f,3.0f,1.0f,1.0f,1.4454f,2),
		new WeaponPrefix("focused",1.1f,1.0f,0.0f,1.0f,1.0f,1.4376f,1),
		new WeaponPrefix("celestial",1.1f,0.9f,0.0f,1.0f,1.1f,1.435f,1),
		new WeaponPrefix("massive",1.0f,1.0f,0.0f,1.18f,1.0f,1.3924f,1),
		new WeaponPrefix("sighted",1.1f,1.0f,3.0f,1.0f,1.0f,1.3596f,1),
		new WeaponPrefix("agile",1.0f,1.1f,3.0f,1.0f,1.0f,1.3596f,1),
		new WeaponPrefix("sharp",1.15f,1.0f,0.0f,1.0f,1.0f,1.3225f,1),
		new WeaponPrefix("forceful",1.0f,1.0f,0.0f,1.0f,1.15f,1.3225f,1),
		new WeaponPrefix("strong",1.0f,1.0f,0.0f,1.0f,1.15f,1.3225f,1),
		new WeaponPrefix("dangerous",1.05f,1.0f,2.0f,1.05f,1.0f,1.3147f,1),
		new WeaponPrefix("large",1.0f,1.0f,0.0f,1.12f,1.0f,1.2544f,1),
		new WeaponPrefix("hurtful",1.1f,1.0f,0.0f,1.0f,1.0f,1.21f,1),
		new WeaponPrefix("pointy",1.1f,1.0f,0.0f,1.0f,1.0f,1.21f,1),
		new WeaponPrefix("quick",1.0f,1.1f,0.0f,1.0f,1.0f,1.21f,1),
		new WeaponPrefix("zealous",1.0f,1.0f,5.0f,1.0f,1.0f,1.21f,1),
		new WeaponPrefix("ill_tempered",0.95f,1.0f,0.0f,1.0f,1.0f,1.1936f,1),
		new WeaponPrefix("taboo",1.0f,1.1f,0.0f,1.0f,1.1f,1.1859f,1),
		new WeaponPrefix("manic",0.9f,1.1f,0.0f,1.0f,1.0f,1.1859f,1),
		new WeaponPrefix("nasty",1.05f,1.1f,2.0f,1.0f,0.9f,1.1687f,1),
		new WeaponPrefix("bulky",1.05f,0.85f,0.0f,1.1f,1.1f,1.1662f,1),
		new WeaponPrefix("ruthless",1.18f,1.0f,0.0f,1.0f,0.9f,1.1278f,1),
		new WeaponPrefix("keen",1.0f,1.0f,3.0f,1.0f,1.0f,1.1236f,1),
		new WeaponPrefix("furious",1.15f,1.0f,0.0f,1.0f,1.15f,1.1194f,1),
		new WeaponPrefix("powerful",1.15f,0.9f,1.0f,1.0f,1.0f,1.1145f,1),
		new WeaponPrefix("nimble",1.0f,1.05f,0.0f,1.0f,1.0f,1.1025f,1),
		new WeaponPrefix("patient",0.95f,1.0f,0.0f,1.0f,1.0f,1.0723f,0),
		new WeaponPrefix("light",1.0f,1.15f,0.0f,1.0f,0.9f,1.0712f,0),
		new WeaponPrefix("heavy",1.0f,0.9f,0.0f,1.0f,1.15f,1.0712f,0),
		new WeaponPrefix("rabid",1.1f,1.0f,0.0f,1.0f,0.9f,0.9801f,0),
		new WeaponPrefix("frenzying",0.85f,1.15f,0.0f,1.0f,1.0f,0.9555f,0),
		new WeaponPrefix("intense",1.1f,1.0f,0.0f,1.0f,1.0f,0.8742f,-1),
		new WeaponPrefix("lazy",1.0f,0.92f,0.0f,1.0f,1.0f,0.8464f,-1),
		new WeaponPrefix("small",1.0f,1.0f,0.0f,0.9f,1.0f,0.81f,-1),
		new WeaponPrefix("slow",1.0f,0.85f,0.0f,1.0f,1.0f,0.7225f,-1),
		new WeaponPrefix("damaged",0.85f,1.0f,0.0f,1.0f,1.0f,0.7225f,-1),
		new WeaponPrefix("dull",0.85f,1.0f,0.0f,1.0f,1.0f,0.7225f,-1),
		new WeaponPrefix("tiny",1.0f,1.0f,0.0f,0.82f,1.0f,0.6724f,-1),
		new WeaponPrefix("deranged",0.9f,1.0f,0.0f,1.0f,0.9f,0.6561f,-1),
		new WeaponPrefix("weak",1.0f,1.0f,0.0f,1.0f,0.8f,0.64f,-2),
		new WeaponPrefix("sluggish",1.0f,0.8f,0.0f,1.0f,1.0f,0.64f,-2),
		new WeaponPrefix("shameful",0.9f,1.0f,0.0f,1.1f,0.8f,0.6273f,-2),
		new WeaponPrefix("lethargic",1.0f,0.85f,0.0f,1.0f,1.0f,0.5852f,-2),
		new WeaponPrefix("shoddy",0.9f,1.0f,0.0f,1.0f,0.85f,0.5852f,-2),
		new WeaponPrefix("skittish",0.85f,1.0f,0.0f,1.0f,0.9f,0.5852f,-2),
		new WeaponPrefix("feeble",1.0f,1.0f,0.0f,1.0f,0.75f,0.5625f,-2),
		new WeaponPrefix("unhappy",1.0f,0.9f,0.0f,0.9f,0.9f,0.5314f,-2),
		new WeaponPrefix("awkward",1.0f,0.9f,0.0f,1.0f,0.8f,0.5184f,-2),
		new WeaponPrefix("ignorant",0.9f,1.0f,0.0f,1.0f,1.0f,0.5184f,-2),
		new WeaponPrefix("petty",0.7f,1.0f,0.0f,1.0f,1.0f,0.49f,-2),
		new WeaponPrefix("awful",0.85f,1.0f,0.0f,1.0f,0.9f,0.474f,-2),
		new WeaponPrefix("annoying",0.8f,0.85f,0.0f,1.0f,1.0f,0.4624f,-2),
		new WeaponPrefix("terrible",0.85f,1.0f,0.0f,0.87f,0.85f,0.3951f,-2),
		new WeaponPrefix("broken",0.7f,1.0f,0.0f,1.0f,0.8f,0.3136f,-2),
	};

	private static final WeaponPrefix[] ROLLABLE;
	private static final float[] WEIGHTS;
	static {
		int n = 0;
		for (WeaponPrefix p : ALL) n++;
		ROLLABLE = new WeaponPrefix[n];
		WEIGHTS = new float[n];
		int i = 0;
		for (WeaponPrefix p : ALL){
			ROLLABLE[i] = p;
			switch (p.tier){
				case 2: WEIGHTS[i] = 1f; break;
				case 1: WEIGHTS[i] = 3f; break;
				case 0: WEIGHTS[i] = 6f; break;
				case -1: WEIGHTS[i] = 2f; break;
				default: WEIGHTS[i] = 1f;
			}
			i++;
		}
	}

	public static WeaponPrefix random(){
		return random(true);
	}

	public static WeaponPrefix random(boolean allowSize){
		if (allowSize) return ROLLABLE[Random.chances(WEIGHTS)];
		float[] weights = WEIGHTS.clone();
		for (int i = 0; i < ROLLABLE.length; i++){
			if (ROLLABLE[i].size != 1.0f) weights[i] = 0f;
		}
		return ROLLABLE[Random.chances(weights)];
	}

	private static java.util.HashMap<String, WeaponPrefix> byKey;
	public static WeaponPrefix byKey(String key){
		if (key == null || key.isEmpty()) return null;
		if (byKey == null){
			byKey = new java.util.HashMap<>();
			for (WeaponPrefix p : ALL) byKey.put(p.key, p);
		}
		return byKey.get(key);
	}

	public String name(){ return Messages.get("items.weapon.prefix." + key + ".name"); }
	public String desc(){ return Messages.get("items.weapon.prefix." + key + ".desc"); }
}