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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.watabou.utils.Random;

public class TerrariaCatalog {

	public static final class Def {
		public final String key, arch, debuff;
		public final int tier, sprite, spdMax, rch, debuffDur;
		public final float dly, acc, debuffChance;
		public final boolean projectile, lifesteal;
		Def(String key, String arch, String debuff, int tier, int sprite, int spdMax, float dly, float acc, int rch, boolean projectile, float debuffChance, int debuffDur, boolean lifesteal){
			this.key = key; this.arch = arch; this.debuff = debuff; this.tier = tier; this.sprite = sprite;
			this.spdMax = spdMax; this.dly = dly; this.acc = acc; this.rch = rch; this.projectile = projectile;
			this.debuffChance = debuffChance; this.debuffDur = debuffDur; this.lifesteal = lifesteal;
		}
	}

	private static final int[] SPRITE_W = {
		16,16,16,15,16,16,16,16,16,16,16,16,16,7,16,16,16,15,16,16,
		16,16,14,9,16,16,16,16,12,14,16,16,10,9,13,15,16,16,16,16,
		14,16,16,15,16,16,16,16,16,16,16,16,15,16,14,15,16,16,15,16,
		16,15,10,16,16,14,16,16,16,16,16,15,15,16,16,16,16,14,9,12,
		15,15,16,16,9,16,12,16,15,16,16,16,16,7,9,16,16,16,15,16,
		16,16,16,16,16,16,16,16,14,16,16,13,16,16,16,16,16,16,16,16,
		16,16,16,15,16,13,16,16,10,15,16,16,16,16,16,16,16,16,16,16,
		16,16,14,16,16,16,16,16,15,16,14,16,16,16,15,16,16,15,16,13,
		16,16,16,16,16,16,14,16
	};
	private static final int[] SPRITE_H = {
		16,16,16,16,16,16,16,16,16,16,16,16,16,16,16,16,16,16,16,16,
		16,16,16,16,14,14,14,16,16,16,16,16,16,16,16,16,16,16,16,16,
		16,16,16,16,14,16,16,16,14,16,16,16,16,16,16,16,16,16,15,16,
		14,16,16,16,16,16,15,14,14,16,16,16,16,14,14,16,16,16,16,15,
		16,16,14,14,16,11,16,16,16,15,16,16,15,16,16,14,13,16,15,14,
		14,14,16,16,16,15,16,16,16,13,14,16,15,15,15,14,16,14,14,16,
		16,16,16,16,16,16,16,16,16,16,16,16,16,14,16,16,16,16,16,16,
		14,16,16,16,16,11,16,16,16,14,16,16,16,14,16,16,16,16,16,16,
		16,14,14,16,16,16,16,16
	};
	public static int spriteW(int i){ return SPRITE_W[i]; }
	public static int spriteH(int i){ return SPRITE_H[i]; }
	public static int count(){ return ALL.length; }

	public static final Def[] ALL = {
		new Def("boreal_wood_sword","broadsword","",1,0,9,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("breathing_reed","broadsword","",1,1,10,1.15f,1.0f,1,false,1.0f,3,false),
		new Def("cactus_sword","broadsword","",1,2,10,1.22f,1.0f,1,false,1.0f,3,false),
		new Def("chain_knife","flail","",1,3,11,0.99f,1.0f,2,false,1.0f,3,false),
		new Def("copper_broadsword","broadsword","",1,4,9,1.02f,1.0f,1,false,1.0f,3,false),
		new Def("ebonwood_sword","broadsword","",1,5,11,0.97f,1.0f,1,false,1.0f,3,false),
		new Def("gold_shortsword","shortsword","",1,6,11,0.79f,1.0f,1,false,1.0f,3,false),
		new Def("gravedigger_s_shovel","broadsword","",1,7,11,1.04f,1.0f,1,false,1.0f,3,false),
		new Def("iron_broadsword","broadsword","",1,8,11,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("iron_shortsword","shortsword","",1,9,9,0.82f,1.0f,1,false,1.0f,3,false),
		new Def("lead_shortsword","shortsword","",1,10,9,0.82f,1.0f,1,false,1.0f,3,false),
		new Def("palm_wood_sword","broadsword","",1,11,9,0.97f,1.0f,1,false,1.0f,3,false),
		new Def("rich_mahogany_sword","broadsword","",1,12,9,0.97f,1.0f,1,false,1.0f,3,false),
		new Def("ruler","shortsword","",1,13,11,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("shadewood_sword","broadsword","",1,14,11,0.97f,1.0f,1,false,1.0f,3,false),
		new Def("sickle","broadsword","",1,15,10,1.08f,1.0f,1,false,1.0f,3,false),
		new Def("silver_shortsword","shortsword","",1,16,10,0.82f,1.0f,1,false,1.0f,3,false),
		new Def("slime_spear","spear","Slime",1,17,12,1.08f,1.0f,3,false,1.0f,3,false),
		new Def("spear","spear","",1,18,9,1.24f,1.0f,3,false,1.0f,3,false),
		new Def("tin_broadsword","broadsword","",1,19,10,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("tin_shortsword","shortsword","",1,20,8,0.82f,1.0f,1,false,1.0f,3,false),
		new Def("tungsten_shortsword","shortsword","",1,21,10,0.79f,1.0f,1,false,1.0f,3,false),
		new Def("umbrella","broadsword","",1,22,10,1.04f,1.0f,1,false,1.0f,3,false),
		new Def("wooden_boomerang","boomerang","",1,23,10,0.99f,1.0f,3,false,1.0f,3,false),
		new Def("wooden_yoyo","yoyo","",1,24,10,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("amazon","yoyo","",2,25,16,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("artery","yoyo","",2,26,15,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("ash_wood_sword","broadsword","",2,27,13,0.93f,1.0f,1,false,1.0f,3,false),
		new Def("axearang","boomerang","",2,28,17,0.99f,1.0f,3,false,1.0f,3,false),
		new Def("bladed_glove","broadsword","",2,29,13,0.73f,1.0f,1,false,1.0f,3,false),
		new Def("bloody_machete","boomerang","Bleeding",2,30,17,0.88f,1.0f,3,false,1.0f,3,false),
		new Def("bone_sword","broadsword","",2,31,16,1.04f,1.0f,2,true,1.0f,3,false),
		new Def("candy_cane_sword","broadsword","",2,32,17,1.15f,1.0f,1,false,1.0f,3,false),
		new Def("enchanted_boomerang","boomerang","",2,33,15,0.99f,1.0f,3,false,1.0f,3,false),
		new Def("exotic_scimitar","broadsword","",2,34,17,0.95f,1.0f,1,false,1.0f,3,false),
		new Def("flaming_mace","flail","On Fire!",2,35,16,1.55f,1.0f,2,false,0.16670000000000001f,2,false),
		new Def("flymeal","broadsword","Stinky",2,36,14,0.93f,1.0f,1,false,1.0f,5,false),
		new Def("fruitcake_chakram","boomerang","",2,37,17,0.88f,1.0f,3,false,1.0f,3,false),
		new Def("gladius","shortsword","",2,38,14,0.95f,1.0f,1,false,1.0f,3,false),
		new Def("gold_broadsword","broadsword","",2,39,14,0.95f,1.0f,1,false,1.0f,3,false),
		new Def("katana","broadsword","",2,40,16,0.99f,1.23f,1,false,1.0f,3,false),
		new Def("lead_broadsword","broadsword","",2,41,13,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("light_s_bane","broadsword","",2,42,15,0.99f,1.0f,2,true,1.0f,3,false),
		new Def("mace","flail","",2,43,16,1.55f,1.0f,2,false,1.0f,3,false),
		new Def("malaise","yoyo","",2,44,15,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("mandible_blade","broadsword","",2,45,15,0.88f,1.1f,2,true,1.0f,3,false),
		new Def("platinum_broadsword","broadsword","",2,46,15,0.93f,1.0f,1,false,1.0f,3,false),
		new Def("platinum_shortsword","shortsword","",2,47,13,0.77f,1.0f,1,false,1.0f,3,false),
		new Def("rally","yoyo","",2,48,13,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("silver_broadsword","broadsword","",2,49,13,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("storm_spear","spear","",2,50,14,1.17f,1.0f,3,true,1.0f,3,false),
		new Def("stylish_scissors","broadsword","Bleeding",2,51,14,0.84f,1.0f,2,true,1.0f,4,false),
		new Def("swordfish","spear","",2,52,17,0.99f,1.0f,3,false,1.0f,3,false),
		new Def("terragrim","broadsword","",2,53,16,1.11f,1.0f,2,true,1.0f,3,false),
		new Def("the_rotted_fork","spear","",2,54,16,1.24f,1.0f,3,false,1.0f,3,false),
		new Def("tragic_umbrella","broadsword","",2,55,15,1.04f,1.0f,1,false,1.0f,3,false),
		new Def("trident","spear","",2,56,14,1.24f,1.0f,3,false,1.0f,3,false),
		new Def("tungsten_broadsword","broadsword","",2,57,14,0.97f,1.0f,1,false,1.0f,3,false),
		new Def("zombie_arm","broadsword","",2,58,15,1.04f,1.0f,1,false,1.0f,3,false),
		new Def("adamantite_glaive","spear","",3,59,22,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("amarok","yoyo","Frostbite",3,60,22,1.11f,1.0f,3,false,0.67f,2,false),
		new Def("ball_o_hurt","flail","",3,61,19,1.55f,1.0f,2,false,1.0f,3,false),
		new Def("bananarang","boomerang","",3,62,22,0.79f,1.0f,3,false,1.0f,3,false),
		new Def("bat_bat","broadsword","",3,63,20,1.44f,1.0f,1,false,1.0f,3,true),
		new Def("bee_keeper","broadsword","Confused",3,64,19,0.99f,1.0f,2,true,1.0f,2,false),
		new Def("blood_butcherer","broadsword","Blood Butchered",3,65,18,1.11f,1.0f,2,true,1.0f,8,false),
		new Def("blue_moon","flail","",3,66,23,1.55f,1.0f,2,false,1.0f,3,false),
		new Def("cascade","yoyo","On Fire!",3,67,19,1.11f,1.0f,3,true,0.3333f,1,false),
		new Def("chik","yoyo","",3,68,20,1.11f,1.0f,3,true,1.0f,3,false),
		new Def("chlorophyte_partisan","spear","",3,69,22,1.06f,1.0f,3,true,1.0f,3,false),
		new Def("classy_cane","broadsword","",3,70,20,0.88f,1.0f,1,false,1.0f,3,false),
		new Def("cobalt_naginata","spear","",3,71,21,1.17f,1.0f,3,false,1.0f,3,false),
		new Def("cobalt_sword","broadsword","",3,72,20,0.97f,1.0f,1,false,1.0f,3,false),
		new Def("code_1","yoyo","",3,73,17,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("combat_wrench","boomerang","",3,74,18,0.88f,1.0f,3,false,1.0f,3,false),
		new Def("dark_lance","spear","Shadowflame",3,75,20,1.04f,1.0f,3,false,1.0f,4,false),
		new Def("enchanted_sword","broadsword","",3,76,18,1.02f,1.0f,2,true,1.0f,3,false),
		new Def("falcon_blade","broadsword","",3,77,18,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("flamarang","boomerang","On Fire!",3,78,23,0.99f,1.0f,3,false,0.5f,3,false),
		new Def("flying_knife","shortsword","",3,79,20,0.88f,1.0f,2,true,1.0f,3,false),
		new Def("frostbrand","broadsword","Frostbite",3,80,23,1.06f,1.0f,2,true,1.0f,4,false),
		new Def("ghastly_glaive","spear","",3,81,22,1.15f,1.0f,3,true,1.0f,3,false),
		new Def("hel_fire","yoyo","Hellfire",3,82,21,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("hive_five","yoyo","",3,83,18,1.11f,1.0f,3,true,1.0f,3,false),
		new Def("ice_boomerang","boomerang","Frostburn",3,84,17,0.99f,1.03f,3,false,0.5f,3,false),
		new Def("ko_cannon","flail","",3,85,21,1.17f,1.0f,2,false,1.0f,3,false),
		new Def("muramasa","broadsword","",3,86,18,0.95f,1.0f,2,true,1.0f,3,false),
		new Def("mythril_halberd","spear","",3,87,22,1.13f,1.0f,3,false,1.0f,3,false),
		new Def("orichalcum_halberd","spear","",3,88,22,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("palladium_pike","spear","",3,89,21,1.15f,1.0f,3,false,1.0f,3,false),
		new Def("pearlwood_sword","broadsword","",3,90,19,0.88f,1.0f,1,false,1.0f,3,false),
		new Def("phaseblades","broadsword","",3,91,19,0.95f,1.0f,2,true,1.0f,3,false),
		new Def("purple_clubberfish","broadsword","Confused",3,92,20,1.33f,1.0f,1,false,0.5f,1,false),
		new Def("shadowflame_knife","shortsword","Shadowflame",3,93,21,0.82f,1.04f,2,true,1.0f,1,false),
		new Def("shroomerang","boomerang","",3,94,18,0.99f,1.0f,3,false,1.0f,3,false),
		new Def("sunfury","flail","On Fire!",3,95,23,1.55f,1.1f,2,false,0.25f,3,false),
		new Def("tentacle_spike","broadsword","",3,96,17,1.02f,1.0f,2,true,1.0f,3,false),
		new Def("the_meatball","flail","",3,97,20,1.55f,1.0f,2,false,1.0f,3,false),
		new Def("thorn_chakram","boomerang","Poisoned",3,98,18,0.88f,1.0f,3,false,0.5f,7,false),
		new Def("titanium_trident","spear","",3,99,22,1.06f,1.0f,3,false,1.0f,3,false),
		new Def("trimarang","boomerang","",3,100,17,0.99f,1.0f,3,false,1.0f,3,false),
		new Def("valor","yoyo","",3,101,19,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("vampire_knives","shortsword","",3,102,19,0.91f,1.0f,2,true,1.0f,3,true),
		new Def("volcano","broadsword","On Fire!",3,103,21,1.44f,1.0f,2,true,0.5f,3,false),
		new Def("adamantite_sword","broadsword","",4,104,27,1.02f,1.0f,1,false,1.0f,3,false),
		new Def("anchor","flail","Confused",4,105,28,0.99f,1.0f,2,false,0.33f,1,false),
		new Def("beam_sword","broadsword","",4,106,23,0.99f,1.0f,2,true,1.0f,3,false),
		new Def("bladetongue","broadsword","Ichor",4,107,24,1.17f,1.0f,2,true,1.0f,3,false),
		new Def("breaker_blade","broadsword","",4,108,28,1.33f,1.0f,1,false,1.0f,3,false),
		new Def("chain_guillotines","flail","",4,109,25,0.86f,1.0f,2,false,1.0f,3,false),
		new Def("code_2","yoyo","",4,110,24,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("cutlass","broadsword","",4,111,23,0.91f,1.0f,1,false,1.0f,3,false),
		new Def("death_sickle","broadsword","",4,112,25,1.11f,1.0f,2,true,1.0f,3,false),
		new Def("fetid_baghnakhs","broadsword","",4,113,26,0.73f,1.0f,1,false,1.0f,3,false),
		new Def("flint","broadsword","",4,114,28,0.88f,1.0f,2,true,1.0f,3,false),
		new Def("gradient","yoyo","",4,115,24,1.11f,1.0f,3,false,1.0f,3,false),
		new Def("gungnir","spear","",4,116,27,1.04f,1.0f,3,false,1.0f,3,false),
		new Def("ham_bat","broadsword","",4,117,25,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("ice_sickle","broadsword","",4,118,22,1.11f,1.0f,2,true,1.0f,3,false),
		new Def("jousting_lance","spear","",4,119,26,1.08f,1.0f,3,false,1.0f,3,false),
		new Def("light_disc","boomerang","",4,120,26,0.86f,1.0f,3,false,1.0f,3,false),
		new Def("mushroom_spear","spear","",4,121,26,1.44f,1.0f,3,true,1.0f,3,false),
		new Def("mythril_sword","broadsword","",4,122,22,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("obsidian_swordfish","spear","Hellfire",4,123,28,0.99f,1.25f,3,true,1.0f,3,false),
		new Def("orichalcum_sword","broadsword","",4,124,25,1.04f,1.0f,1,false,1.0f,3,false),
		new Def("palladium_sword","broadsword","",4,125,21,1.04f,1.0f,1,false,1.0f,3,false),
		new Def("phasesabers","broadsword","",4,126,22,0.91f,1.0f,2,true,1.0f,3,false),
		new Def("scourge_of_the_corruptor","broadsword","",4,127,29,0.99f,1.0f,2,true,1.0f,3,false),
		new Def("seedler","broadsword","",4,128,22,1.06f,1.0f,2,true,1.0f,3,false),
		new Def("slap_hand","broadsword","",4,129,24,0.99f,1.23f,1,false,1.0f,3,false),
		new Def("sleepy_octopod","flail","",4,130,23,1.22f,1.0f,2,true,1.0f,3,false),
		new Def("titanium_sword","broadsword","",4,131,27,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("waffle_s_iron","broadsword","Hellfire",4,132,23,1.06f,1.0f,2,true,0.3333f,5,false),
		new Def("yelets","yoyo","Acid Venom",4,133,27,1.11f,1.0f,3,false,1.0f,2,false),
		new Def("brand_of_the_inferno","broadsword","Hellfire",5,134,29,0.99f,1.0f,1,false,0.25f,5,false),
		new Def("chlorophyte_claymore","broadsword","",5,135,29,1.26f,1.0f,2,true,1.0f,3,false),
		new Def("chlorophyte_saber","shortsword","Spored",5,136,26,1.22f,1.0f,1,false,1.0f,5,false),
		new Def("christmas_tree_sword","broadsword","",5,137,28,1.06f,1.0f,2,true,1.0f,3,false),
		new Def("dao_of_pow","flail","Confused",5,138,29,1.55f,1.0f,2,false,0.8f,2,false),
		new Def("daybreak","broadsword","Daybroken",5,139,33,0.91f,1.0f,2,true,1.0f,5,false),
		new Def("drippler_crippler","flail","",5,140,31,1.44f,1.0f,2,true,1.0f,3,false),
		new Def("excalibur","broadsword","",5,141,26,0.99f,1.0f,1,false,1.0f,3,false),
		new Def("flairon","flail","",5,142,32,0.99f,1.0f,2,true,1.0f,3,false),
		new Def("flower_pow","flail","",5,143,32,1.44f,1.0f,2,true,1.0f,3,false),
		new Def("flying_dragon","broadsword","",5,144,33,0.99f,1.0f,2,true,1.0f,3,false),
		new Def("golem_fist","flail","Confused",5,145,28,1.08f,1.0f,2,false,0.33f,2,false),
		new Def("hallowed_jousting_lance","spear","",5,146,28,1.08f,1.0f,3,false,1.0f,3,false),
		new Def("influx_waver","broadsword","",5,147,30,0.99f,1.0f,2,true,1.0f,3,false),
		new Def("keybrand","broadsword","",5,148,30,0.99f,1.24f,2,true,1.0f,3,false),
		new Def("kraken","yoyo","",5,149,31,1.11f,1.15f,3,true,1.0f,3,false),
		new Def("meowmere","broadsword","",5,150,34,0.86f,1.0f,2,true,1.0f,3,false),
		new Def("north_pole","spear","",5,151,27,1.22f,1.0f,3,true,1.0f,3,false),
		new Def("paladin_s_hammer","broadsword","Broken Armor",5,152,30,0.88f,1.0f,2,true,1.0f,3,false),
		new Def("possessed_hatchet","boomerang","Hemorrhage",5,153,27,0.86f,1.0f,3,false,1.0f,2,false),
		new Def("psycho_knife","broadsword","",5,154,28,0.73f,1.0f,1,false,1.0f,3,false),
		new Def("sergeant_united_shield","boomerang","",5,155,27,1.35f,1.0f,3,false,1.0f,3,false),
		new Def("shadow_jousting_lance","spear","",5,156,32,1.08f,1.0f,3,false,1.0f,3,false),
		new Def("sky_dragon_s_fury","broadsword","",5,157,32,1.22f,1.0f,2,true,1.0f,3,false),
		new Def("solar_eruption","flail","Daybroken",5,158,30,0.99f,1.0f,2,true,1.0f,5,false),
		new Def("star_wrath","broadsword","",5,159,33,0.91f,1.0f,2,true,1.0f,3,false),
		new Def("starlight","shortsword","",5,160,27,0.95f,1.15f,2,true,1.0f,3,false),
		new Def("terrarian","yoyo","",5,161,34,1.11f,1.15f,3,true,1.0f,3,false),
		new Def("the_eye_of_cthulhu","yoyo","",5,162,31,1.11f,1.0f,3,true,1.0f,3,false),
		new Def("the_horseman_s_blade","broadsword","",5,163,33,1.13f,1.0f,2,true,1.0f,3,false),
		new Def("true_copper_shortsword","shortsword","",5,164,34,1.22f,1.15f,2,true,1.0f,3,false),
		new Def("true_excalibur","broadsword","",5,165,26,0.95f,1.0f,2,true,1.0f,3,false),
		new Def("true_night_s_edge","broadsword","",5,166,26,1.26f,1.0f,2,true,1.0f,3,false),
		new Def("zenith","broadsword","",5,167,34,1.22f,1.15f,2,true,1.0f,3,false),
	};

	private static final Def[][] BY_TIER = new Def[5][];
	static {
		for (int t = 1; t <= 5; t++){
			int n = 0;
			for (Def d : ALL) if (d.tier == t) n++;
			Def[] pool = new Def[n];
			int i = 0;
			for (Def d : ALL) if (d.tier == t) pool[i++] = d;
			BY_TIER[t-1] = pool;
		}
	}

	private static final float[][] TIER_PROBS = new float[][]{
		{20, 60, 15, 4, 1},
		{0, 25, 50, 20, 5},
		{0, 0, 40, 50, 10},
		{0, 0, 20, 40, 40},
		{0, 0, 0, 20, 80}
	};

	public static TerrariaMeleeWeapon randomForFloorSet(int floorSet){
		floorSet = Math.max(0, Math.min(4, floorSet));
		int tier = Random.chances(TIER_PROBS[floorSet]) + 1;
		Def[] pool = BY_TIER[tier-1];
		if (pool == null || pool.length == 0) return null;
		return new TerrariaMeleeWeapon(pool[Random.Int(pool.length)]);
	}

	private static java.util.HashMap<String, Def> byKey;
	public static Def byKey(String key){
		if (byKey == null){
			byKey = new java.util.HashMap<>();
			for (Def d : ALL) byKey.put(d.key, d);
		}
		return byKey.get(key);
	}
}