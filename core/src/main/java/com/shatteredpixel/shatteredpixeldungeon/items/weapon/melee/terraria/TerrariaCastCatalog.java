package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

public class TerrariaCastCatalog {

	public static final class Def {
		public final String key, kind, arch, debuff, sound, mode;
		public final int tier, sprite, spdMax, debuffDur;
		public final float dly, acc, debuffChance;
		public final boolean explodes;
		Def(String key, String kind, String arch, String debuff, String sound, String mode, int tier, int sprite, int spdMax, float dly, float acc, float debuffChance, int debuffDur, boolean explodes){
			this.key=key; this.kind=kind; this.arch=arch; this.debuff=debuff; this.sound=sound; this.mode=mode;
			this.tier=tier; this.sprite=sprite; this.spdMax=spdMax; this.dly=dly; this.acc=acc; this.debuffChance=debuffChance; this.debuffDur=debuffDur; this.explodes=explodes;
		}
	}

	private static final int[] SPRITE_W = {
		16,16,16,16,14,16,15,13,16,16,16,16,16,16,16,16,15,15,16,15,
		15,16,15,16,16,15,16,16,16,16,16,7,16,16,16,16,16,16,16,16,
		16,16,12,16,13,15,16,16,12,15,16,16,10,16,16,16,16,16,16,14,
		16,16,16,16,16,15,16,14,16,15,16,16,16,15,16,16,15,16,16,16,
		16,16,8,8,8,8,8,16,8,8,8,8,8,8,8,16,6,16,8,16,
		16,8,16,16,8,16,9,16,8,16,16,16,16,16,16,16,16,16,16,16,
		6,16,8,16,16,8,8,16,16,16,16,16,9,16,16,8,16,16,7,16,
		8,10,16,15,15,16,7,16,16,16,16,16,16,16,15,16,6,16,16,16,
		16,8,16,10,16,16,16,16,16,16,8,16,16
	};
	private static final int[] SPRITE_H = {
		15,9,16,14,16,16,16,16,15,15,15,16,15,15,11,15,16,16,5,16,
		16,16,16,16,15,16,8,16,15,9,15,16,16,15,14,16,16,15,15,9,
		16,16,16,16,16,16,16,12,16,16,14,15,16,16,7,16,16,16,16,16,
		16,5,12,16,11,16,7,16,15,16,15,16,8,16,16,16,16,9,16,16,
		16,3,16,16,16,16,16,6,16,16,16,16,16,16,16,6,16,10,16,10,
		15,16,7,5,16,8,16,8,16,15,8,10,7,6,6,8,5,7,11,9,
		16,6,16,5,6,16,16,11,6,9,6,6,16,12,6,16,6,10,16,7,
		16,16,6,9,9,10,16,9,9,8,15,8,7,9,8,6,16,6,6,11,
		8,16,8,16,7,8,6,9,7,6,16,9,7
	};
	public static int spriteW(int i){ return SPRITE_W[i]; }
	public static int spriteH(int i){ return SPRITE_H[i]; }
	public static final Def[] ALL = {
		new Def("amethyst_staff","magic","wand","","sounds/terraria_cast/item_43.wav","homing",1,0,12,1.37f,1.0f,0.0f,0,false),
		new Def("bee_gun","magic","magicgun","","sounds/terraria_cast/item_11.wav","homing",1,1,10,0.82f,1.0f,0.0f,0,false),
		new Def("crimson_rod","magic","wand","","sounds/terraria_cast/item_8.wav","straight",1,2,11,1.08f,1.0f,0.0f,0,false),
		new Def("daybloom_staff","magic","wand","","sounds/terraria_cast/item_8.wav","straight",1,3,10,1.44f,1.0f,0.0f,0,false),
		new Def("glacier_fang","magic","wand","","sounds/terraria/item_1.wav","straight",1,4,11,1.08f,1.0f,0.0f,0,false),
		new Def("vilethorn","magic","wand","","sounds/terraria/item_1.wav","straight",1,5,11,1.17f,1.0f,0.0f,0,false),
		new Def("wand_of_sparking","magic","wand","On Fire!","sounds/terraria_cast/item_8.wav","straight",1,6,11,1.13f,1.0f,1.0f,3,false),
		new Def("weather_pain","magic","wand","","sounds/terraria_cast/item_66.wav","homing",1,7,11,1.55f,1.0f,0.0f,0,false),
		new Def("amber_staff","magic","wand","","sounds/terraria_cast/item_43.wav","bounce",2,8,17,1.17f,1.0f,0.0f,0,false),
		new Def("diamond_staff","magic","wand","","sounds/terraria_cast/item_43.wav","straight",2,9,17,1.13f,1.0f,0.0f,0,false),
		new Def("emerald_staff","magic","wand","","sounds/terraria_cast/item_43.wav","straight",2,10,16,1.26f,1.0f,0.0f,0,false),
		new Def("mystic_bloom","magic","magic","","sounds/terraria/item_1.wav","homing",2,11,16,1.48f,1.0f,0.0f,0,false),
		new Def("ruby_staff","magic","wand","","sounds/terraria_cast/item_43.wav","straight",2,12,15,1.17f,1.0f,0.0f,0,false),
		new Def("sapphire_staff","magic","wand","","sounds/terraria_cast/item_43.wav","straight",2,13,15,1.31f,1.0f,0.0f,0,false),
		new Def("space_gun","magic","magicgun","","sounds/terraria_cast/item_157.wav","straight",2,14,17,0.93f,1.0f,0.0f,0,false),
		new Def("topaz_staff","magic","wand","","sounds/terraria_cast/item_43.wav","straight",2,15,15,1.35f,1.0f,0.0f,0,true),
		new Def("wand_of_frosting","magic","wand","Frostburn","sounds/terraria_cast/item_8.wav","straight",2,16,15,1.13f,1.0f,0.5f,2,false),
		new Def("water_bolt","magic","tome","","sounds/terraria_cast/item_21.wav","bounce",2,17,16,0.93f,1.0f,0.0f,0,false),
		new Def("aqua_scepter","magic","wand","","sounds/terraria_cast/item_13.wav","straight",3,18,19,0.91f,1.0f,0.0f,0,false),
		new Def("book_of_skulls","magic","tome","","sounds/terraria_cast/item_8.wav","homing",3,19,19,1.26f,1.0f,0.0f,0,false),
		new Def("crystal_storm","magic","tome","","sounds/terraria_cast/item_9.wav","bounce",3,20,22,0.71f,1.0f,0.0f,0,false),
		new Def("crystal_vile_shard","magic","wand","","sounds/terraria/item_1.wav","straight",3,21,18,1.28f,1.0f,0.0f,0,false),
		new Def("demon_scythe","magic","tome","","sounds/terraria_cast/item_8.wav","straight",3,22,22,0.99f,1.0f,0.0f,0,false),
		new Def("flamelash","magic","wand","On Fire!","sounds/terraria_cast/item_20.wav","homing",3,23,21,1.22f,1.0f,0.5f,6,true),
		new Def("flower_of_fire","magic","wand","On Fire!","sounds/terraria_cast/item_20.wav","bounce",3,24,23,0.91f,1.0f,0.5f,5,false),
		new Def("golden_shower","magic","tome","Ichor","sounds/terraria_cast/item_13.wav","straight",3,25,20,0.95f,1.0f,1.0f,8,false),
		new Def("gray_zapinator","magic","magicgun","","sounds/terraria_cast/item_158.wav","straight",3,26,23,1.35f,1.0f,0.0f,0,false),
		new Def("ice_rod","magic","wand","","sounds/terraria_cast/item_28.wav","straight",3,27,19,0.75f,1.0f,0.0f,0,false),
		new Def("killing_deck","magic","magic","","sounds/terraria_cast/item_7.wav","straight",3,28,18,0.99f,1.0f,0.0f,0,false),
		new Def("laser_rifle","magic","magicgun","","sounds/terraria_cast/item_12.wav","straight",3,29,20,0.82f,1.0f,0.0f,0,false),
		new Def("life_drain","magic","wand","","sounds/terraria/item_1.wav","straight",3,30,22,0.82f,1.0f,0.0f,0,false),
		new Def("magic_dagger","magic","magic","","sounds/terraria_cast/item_1.wav","straight",3,31,20,0.73f,1.0f,0.0f,0,false),
		new Def("magic_missile","magic","wand","","sounds/terraria_cast/item_9.wav","homing",3,32,22,1.04f,1.0f,0.0f,0,true),
		new Def("nettle_burst","magic","wand","","sounds/terraria/item_1.wav","straight",3,33,22,1.11f,1.0f,0.0f,0,false),
		new Def("nimbus_rod","magic","wand","","sounds/terraria_cast/item_66.wav","straight",3,34,20,1.04f,1.0f,0.0f,0,false),
		new Def("shadowflame_hex_doll","magic","magic","Shadowflame","sounds/terraria_cast/item_103.wav","homing",3,35,21,1.02f,1.0f,1.0f,6,false),
		new Def("sky_fracture","magic","wand","","sounds/terraria_cast/item_9.wav","straight",3,36,23,0.82f,1.0f,0.0f,0,false),
		new Def("thunder_zapper","magic","wand","","sounds/terraria_cast/item_43.wav","straight",3,37,18,0.93f,1.0f,0.0f,0,false),
		new Def("tome_of_infinite_wisdom","magic","tome","","sounds/terraria_cast/dd2_book_staff_cast_0.wav","straight",3,38,22,1.11f,1.0f,0.0f,0,false),
		new Def("wasp_gun","magic","magicgun","","sounds/terraria_cast/item_11.wav","homing",3,39,21,0.95f,1.0f,0.0f,0,false),
		new Def("bat_scepter","magic","wand","","sounds/terraria_cast/item_32.wav","homing",4,40,26,0.82f,1.0f,0.0f,0,false),
		new Def("blizzard_staff","magic","wand","","sounds/terraria/item_1.wav","straight",4,41,29,0.77f,1.0f,0.0f,0,false),
		new Def("blood_thorn","magic","magic","","sounds/terraria/item_1.wav","straight",4,42,23,1.28f,1.0f,0.0f,0,false),
		new Def("clinger_staff","magic","wand","Cursed Inferno","sounds/terraria_cast/item_100.wav","straight",4,43,25,1.08f,1.0f,1.0f,7,false),
		new Def("crystal_serpent","magic","wand","","sounds/terraria_cast/item_109.wav","bounce",4,44,23,1.19f,1.0f,0.0f,0,false),
		new Def("cursed_flames","magic","tome","Cursed Inferno","sounds/terraria_cast/item_20.wav","bounce",4,45,29,0.88f,1.0f,1.0f,7,false),
		new Def("frost_staff","magic","wand","Frostbite","sounds/terraria_cast/item_20.wav","straight",4,46,26,0.82f,1.0f,1.0f,7,false),
		new Def("leaf_blower","magic","magicgun","","sounds/terraria/item_1.wav","straight",4,47,27,0.88f,1.0f,0.0f,0,false),
		new Def("magical_harp","magic","instrument","","sounds/terraria/item_1.wav","bounce",4,48,24,0.82f,1.0f,0.0f,0,false),
		new Def("magnet_sphere","magic","tome","","sounds/terraria_cast/item_20.wav","homing",4,49,27,0.99f,1.0f,0.0f,0,false),
		new Def("medusa_head","magic","magic","","sounds/terraria/item_1.wav","straight",4,50,24,0.99f,1.0f,0.0f,0,false),
		new Def("meteor_staff","magic","wand","","sounds/terraria_cast/item_88.wav","straight",4,51,28,0.77f,1.0f,0.0f,0,false),
		new Def("nightglow","magic","magic","","sounds/terraria_cast/item_82.wav","homing",4,52,28,1.35f,1.0f,0.0f,0,false),
		new Def("poison_staff","magic","wand","Poisoned","sounds/terraria_cast/item_43.wav","straight",4,53,25,1.35f,1.0f,1.0f,8,false),
		new Def("rainbow_gun","magic","magicgun","","sounds/terraria_cast/item_67.wav","straight",4,54,26,1.44f,1.0f,0.0f,0,false),
		new Def("rainbow_rod","magic","wand","","sounds/terraria_cast/item_28.wav","homing",4,55,28,1.11f,1.0f,0.0f,0,true),
		new Def("razorpine","magic","wand","","sounds/terraria_cast/item_39.wav","straight",4,56,27,0.73f,1.0f,0.0f,0,false),
		new Def("toxic_flask","magic","magic","","sounds/terraria_cast/item_106.wav","straight",4,57,28,1.55f,1.0f,0.0f,0,false),
		new Def("venom_staff","magic","wand","Acid Venom","sounds/terraria_cast/item_43.wav","straight",4,58,25,1.22f,1.0f,1.0f,8,false),
		new Def("arc_surge","magic","magic","Zapped","sounds/terraria_cast/item_15.wav","straight",5,59,34,0.95f,1.0f,1.0f,6,false),
		new Def("betsy_s_wrath","magic","wand","Betsy's Curse","sounds/terraria_cast/dd2_betsy_fireball_shot_0.wav","straight",5,60,32,0.99f,1.0f,1.0f,8,false),
		new Def("bubble_gun","magic","magicgun","","sounds/terraria_cast/item_85.wav","straight",5,61,29,0.75f,1.0f,0.0f,0,false),
		new Def("charged_blaster_cannon","magic","magicgun","","sounds/terraria_cast/item_75.wav","straight",5,62,33,0.99f,1.0f,0.0f,0,false),
		new Def("flower_of_frost","magic","wand","Frostbite","sounds/terraria_cast/item_20.wav","bounce",5,63,28,0.82f,1.0f,1.0f,8,false),
		new Def("heat_ray","magic","magicgun","","sounds/terraria_cast/item_12.wav","straight",5,64,32,0.77f,1.0f,0.0f,0,false),
		new Def("inferno_fork","magic","wand","Hellfire","sounds/terraria_cast/item_73.wav","straight",5,65,29,1.22f,1.0f,1.0f,8,true),
		new Def("laser_machinegun","magic","magicgun","","sounds/terraria_cast/item_91.wav","straight",5,66,28,0.99f,1.0f,0.0f,0,false),
		new Def("last_prism","magic","magic","","sounds/terraria/item_1.wav","straight",5,67,33,0.77f,1.0f,0.0f,0,false),
		new Def("lightning_strike","magic","wand","Hellfire","sounds/terraria_cast/item_43.wav","straight",5,68,34,1.65f,1.0f,1.0f,6,false),
		new Def("lunar_flare","magic","tome","","sounds/terraria_cast/item_88.wav","straight",5,69,33,0.77f,1.0f,0.0f,0,false),
		new Def("nebula_arcanum","magic","magic","","sounds/terraria_cast/item_117.wav","homing",5,70,29,1.22f,1.0f,0.0f,0,true),
		new Def("nebula_blaze","magic","magic","","sounds/terraria_cast/item_20.wav","homing",5,71,34,0.82f,1.0f,0.0f,0,false),
		new Def("orange_zapinator","magic","magicgun","","sounds/terraria_cast/item_158.wav","straight",5,72,33,1.35f,1.0f,0.0f,0,false),
		new Def("razorblade_typhoon","magic","tome","","sounds/terraria_cast/item_84.wav","homing",5,73,31,1.44f,1.0f,0.0f,0,false),
		new Def("resonance_scepter","magic","wand","","sounds/terraria_cast/item_43.wav","straight",5,74,30,1.11f,1.0f,0.0f,0,false),
		new Def("shadowbeam_staff","magic","wand","","sounds/terraria_cast/item_72.wav","straight",5,75,30,0.88f,1.0f,0.0f,0,false),
		new Def("spectre_staff","magic","wand","","sounds/terraria_cast/item_43.wav","homing",5,76,28,1.08f,1.0f,0.0f,0,false),
		new Def("spirit_flame","magic","magic","","sounds/terraria_cast/item_117.wav","homing",5,77,32,1.04f,1.0f,0.0f,0,true),
		new Def("staff_of_earth","magic","wand","","sounds/terraria_cast/item_69.wav","bounce",5,78,33,1.08f,1.0f,0.0f,0,false),
		new Def("stellar_tune","magic","instrument","","sounds/terraria/item_1.wav","homing",5,79,32,0.82f,1.0f,0.0f,0,true),
		new Def("unholy_trident","magic","wand","Shadowflame","sounds/terraria_cast/item_20.wav","straight",5,80,34,1.15f,1.0f,1.0f,8,false),
		new Def("blowpipe","ranged","gun","","sounds/terraria_cast/item_63.wav","straight",1,81,10,1.11f,1.0f,0.0f,0,false),
		new Def("boreal_wood_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,82,9,1.19f,1.0f,0.0f,0,false),
		new Def("copper_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,83,9,1.19f,1.0f,0.0f,0,false),
		new Def("ebonwood_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,84,10,1.17f,1.0f,0.0f,0,false),
		new Def("iron_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,85,10,1.17f,1.0f,0.0f,0,false),
		new Def("lead_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,86,11,1.15f,1.0f,0.0f,0,false),
		new Def("minishark","ranged","gun","","sounds/terraria_cast/item_11.wav","straight",1,87,9,0.73f,1.0f,0.0f,0,false),
		new Def("palm_wood_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,88,9,1.19f,1.0f,0.0f,0,false),
		new Def("rich_mahogany_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,89,9,1.19f,1.0f,0.0f,0,false),
		new Def("shadewood_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,90,10,1.17f,1.0f,0.0f,0,false),
		new Def("tin_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,91,9,1.17f,1.0f,0.0f,0,false),
		new Def("wooden_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",1,92,8,1.22f,1.0f,0.0f,0,false),
		new Def("ash_wood_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,93,13,1.11f,1.0f,0.0f,0,false),
		new Def("blood_rain_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,94,14,0.97f,1.0f,0.0f,0,false),
		new Def("boomstick","ranged","gun","","sounds/terraria_cast/item_36.wav","straight",2,95,14,1.44f,1.0f,0.0f,0,false),
		new Def("demon_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,96,15,1.11f,1.0f,0.0f,0,false),
		new Def("flintlock_pistol","ranged","gun","","sounds/terraria_cast/item_184.wav","straight",2,97,14,0.91f,1.0f,0.0f,0,false),
		new Def("gold_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,98,13,1.13f,1.0f,0.0f,0,false),
		new Def("paintball_gun","ranged","gun","","sounds/terraria_cast/item_5.wav","straight",2,99,14,1.08f,1.0f,0.0f,0,false),
		new Def("pew_matic_horn","ranged","gun","","sounds/terraria_cast/item_61.wav","straight",2,100,17,0.88f,1.0f,0.0f,0,false),
		new Def("platinum_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,101,14,1.11f,1.0f,0.0f,0,false),
		new Def("quad_barrel_shotgun","ranged","gun","","sounds/terraria_cast/item_36.wav","straight",2,102,15,1.65f,1.0f,0.0f,0,false),
		new Def("red_ryder","ranged","gun","","sounds/terraria_cast/item_11.wav","straight",2,103,17,1.39f,1.0f,0.0f,0,false),
		new Def("silver_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,104,13,1.15f,1.0f,0.0f,0,false),
		new Def("snowball_cannon","ranged","launcher","","sounds/terraria_cast/item_11.wav","straight",2,105,13,0.97f,1.0f,0.0f,0,false),
		new Def("tendon_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,106,16,1.22f,1.0f,0.0f,0,false),
		new Def("the_undertaker","ranged","gun","","sounds/terraria_cast/item_11.wav","straight",2,107,16,0.99f,1.0f,0.0f,0,false),
		new Def("tungsten_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",2,108,13,1.13f,1.0f,0.0f,0,false),
		new Def("ale_tosser","ranged","launcher","Confused","sounds/terraria_cast/item_1.wav","straight",3,109,21,1.26f,1.0f,0.05f,4,true),
		new Def("blowgun","ranged","gun","","sounds/terraria_cast/item_64.wav","straight",3,110,19,1.33f,1.0f,0.0f,0,false),
		new Def("celebration","ranged","launcher","","sounds/terraria_cast/item_156.wav","straight",3,111,18,1.22f,1.0f,0.0f,0,true),
		new Def("chlorophyte_shotbow","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",3,112,21,0.97f,1.0f,0.0f,0,false),
		new Def("clockwork_assault_rifle","ranged","gun","","sounds/terraria_cast/item_31.wav","straight",3,113,17,0.82f,1.0f,0.0f,0,false),
		new Def("cobalt_repeater","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",3,114,22,1.06f,1.0f,0.0f,0,false),
		new Def("dart_pistol","ranged","gun","","sounds/terraria_cast/item_98.wav","straight",3,115,19,1.04f,1.0f,0.0f,0,false),
		new Def("flamethrower","ranged","gun","Hellfire","sounds/terraria_cast/item_34.wav","straight",3,116,22,1.22f,1.0f,1.0f,8,false),
		new Def("gatligator","ranged","gun","","sounds/terraria_cast/item_41.wav","straight",3,117,17,0.71f,1.0f,0.0f,0,false),
		new Def("handgun","ranged","gun","","sounds/terraria_cast/item_41.wav","straight",3,118,19,0.88f,1.0f,0.0f,0,false),
		new Def("harpoon","ranged","gun","Bleeding","sounds/terraria_cast/item_10.wav","straight",3,119,19,1.22f,1.0f,1.0f,8,false),
		new Def("hellwing_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",3,120,18,0.84f,1.0f,0.0f,0,false),
		new Def("megashark","ranged","gun","","sounds/terraria_cast/item_11.wav","straight",3,121,19,0.71f,1.0f,0.0f,0,false),
		new Def("molten_fury","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",3,122,21,1.04f,1.0f,0.0f,0,false),
		new Def("musket","ranged","gun","","sounds/terraria_cast/item_183.wav","straight",3,123,21,1.26f,1.0f,0.0f,0,false),
		new Def("onyx_blaster","ranged","gun","","sounds/terraria_cast/item_36.wav","straight",3,124,18,1.62f,1.0f,0.0f,0,false),
		new Def("pearlwood_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",3,125,17,0.99f,1.0f,0.0f,0,false),
		new Def("phantom_phoenix","ranged","bow","Hellfire","sounds/terraria_cast/dd2_phantom_phoenix_shot_0.wav","straight",3,126,21,0.95f,1.0f,1.0f,8,false),
		new Def("phoenix_blaster","ranged","gun","","sounds/terraria_cast/item_41.wav","straight",3,127,20,0.86f,1.0f,0.0f,0,false),
		new Def("revolver","ranged","gun","","sounds/terraria_cast/item_41.wav","straight",3,128,17,1.04f,1.0f,0.0f,0,false),
		new Def("sandgun","ranged","gun","","sounds/terraria_cast/item_11.wav","straight",3,129,20,0.91f,1.0f,0.0f,0,false),
		new Def("shotgun","ranged","gun","","sounds/terraria_cast/item_36.wav","straight",3,130,18,1.55f,1.0f,0.0f,0,false),
		new Def("star_cannon","ranged","launcher","","sounds/terraria_cast/item_9.wav","straight",3,131,23,0.82f,1.0f,0.0f,0,false),
		new Def("the_bee_s_knees","ranged","bow","","sounds/terraria_cast/item_97.wav","straight",3,132,18,1.06f,1.0f,0.0f,0,false),
		new Def("uzi","ranged","gun","","sounds/terraria_cast/item_11.wav","straight",3,133,20,0.75f,1.0f,0.0f,0,false),
		new Def("adamantite_repeater","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",4,134,24,0.95f,1.0f,0.0f,0,false),
		new Def("aerial_bane","ranged","bow","","sounds/terraria_cast/item_102.wav","straight",4,135,22,1.22f,1.0f,0.0f,0,false),
		new Def("celebration_mk2","ranged","launcher","","sounds/terraria_cast/item_156.wav","straight",4,136,28,0.99f,1.0f,0.0f,0,true),
		new Def("chain_gun","ranged","gun","","sounds/terraria_cast/item_41.wav","straight",4,137,22,0.65f,1.0f,0.0f,0,false),
		new Def("daedalus_stormbow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",4,138,22,0.97f,1.0f,0.0f,0,false),
		new Def("electrosphere_launcher","ranged","launcher","","sounds/terraria_cast/item_92.wav","straight",4,139,23,0.82f,1.0f,0.0f,0,true),
		new Def("ice_bow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",4,140,22,0.86f,1.0f,0.0f,0,false),
		new Def("marrow","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",4,141,23,0.97f,1.0f,0.0f,0,false),
		new Def("mythril_repeater","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",4,142,22,0.99f,1.0f,0.0f,0,false),
		new Def("orichalcum_repeater","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",4,143,24,0.97f,1.0f,0.0f,0,false),
		new Def("palladium_repeater","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",4,144,21,1.04f,1.0f,0.0f,0,false),
		new Def("piranha_gun","ranged","gun","Hemorrhage","sounds/terraria_cast/item_10.wav","straight",4,145,24,1.22f,1.0f,1.0f,5,false),
		new Def("shadowflame_bow","ranged","bow","Shadowflame","sounds/terraria_cast/item_102.wav","straight",4,146,27,0.99f,1.0f,1.0f,4,false),
		new Def("stynger","ranged","launcher","","sounds/terraria/item_1.wav","straight",4,147,26,1.04f,1.0f,0.0f,0,true),
		new Def("tactical_shotgun","ranged","gun","","sounds/terraria_cast/item_38.wav","straight",4,148,21,1.31f,1.0f,0.0f,0,false),
		new Def("titanium_repeater","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",4,149,25,0.93f,1.0f,0.0f,0,false),
		new Def("toxikarp","ranged","gun","Poisoned","sounds/terraria_cast/item_111.wav","straight",4,150,25,0.77f,1.0f,1.0f,8,false),
		new Def("xenopopper","ranged","gun","","sounds/terraria_cast/item_95.wav","straight",4,151,26,1.02f,1.0f,0.0f,0,false),
		new Def("barrel_launcher","ranged","launcher","","sounds/terraria_cast/deadcells_barrel_launcher_fire.wav","straight",5,152,32,1.44f,1.0f,0.0f,0,true),
		new Def("candy_corn_rifle","ranged","gun","","sounds/terraria/item_1.wav","bounce",5,153,27,0.75f,1.0f,0.0f,0,false),
		new Def("dart_rifle","ranged","gun","","sounds/terraria_cast/item_99.wav","straight",5,154,26,1.39f,1.0f,0.0f,0,false),
		new Def("elf_melter","ranged","gun","Frostbite","sounds/terraria_cast/item_34.wav","straight",5,155,27,1.22f,1.0f,1.0f,8,false),
		new Def("eventide","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",5,156,26,1.22f,1.0f,0.0f,0,false),
		new Def("grenade_launcher","ranged","launcher","","sounds/terraria_cast/item_61.wav","straight",5,157,28,0.99f,1.0f,0.0f,0,true),
		new Def("hallowed_repeater","ranged","repeater","","sounds/terraria_cast/item_5.wav","straight",5,158,27,0.91f,1.0f,0.0f,0,false),
		new Def("jack_o_lantern_launcher","ranged","launcher","","sounds/terraria/item_1.wav","straight",5,159,31,1.11f,1.0f,0.0f,0,true),
		new Def("nail_gun","ranged","launcher","","sounds/terraria/item_1.wav","straight",5,160,31,0.88f,1.0f,0.0f,0,false),
		new Def("phantasm","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",5,161,26,0.99f,1.0f,0.0f,0,false),
		new Def("proximity_mine_launcher","ranged","launcher","","sounds/terraria_cast/item_11.wav","straight",5,162,30,1.65f,1.0f,0.0f,0,true),
		new Def("pulse_bow","ranged","bow","","sounds/terraria_cast/item_75.wav","bounce",5,163,30,0.99f,1.0f,0.0f,0,false),
		new Def("rocket_launcher","ranged","launcher","","sounds/terraria_cast/item_11.wav","straight",5,164,27,1.22f,1.0f,0.0f,0,true),
		new Def("s_d_m_g","ranged","gun","","sounds/terraria_cast/item_40.wav","straight",5,165,31,0.66f,1.0f,0.0f,0,false),
		new Def("sniper_rifle","ranged","gun","","sounds/terraria_cast/item_40.wav","straight",5,166,34,1.35f,1.0f,0.0f,0,false),
		new Def("snowman_cannon","ranged","launcher","","sounds/terraria_cast/item_11.wav","straight",5,167,29,0.88f,1.0f,0.0f,0,true),
		new Def("stake_launcher","ranged","repeater","","sounds/terraria/item_1.wav","straight",5,168,30,0.82f,1.0f,0.0f,0,false),
		new Def("super_star_shooter","ranged","gun","","sounds/terraria/item_1.wav","straight",5,169,28,0.95f,1.0f,0.0f,0,false),
		new Def("tsunami","ranged","bow","","sounds/terraria_cast/item_5.wav","straight",5,170,27,1.08f,1.0f,0.0f,0,false),
		new Def("venus_magnum","ranged","gun","","sounds/terraria_cast/item_41.wav","straight",5,171,26,0.75f,1.0f,0.0f,0,false),
		new Def("vortex_beater","ranged","gun","","sounds/terraria_cast/item_36.wav","straight",5,172,26,0.99f,1.0f,0.0f,0,false),
	};

	private static java.util.HashMap<String, Def> byKey;
	public static Def byKey(String key){
		if (byKey == null){
			byKey = new java.util.HashMap<>();
			for (Def d : ALL) byKey.put(d.key, d);
		}
		return byKey.get(key);
	}

	private static final float[][] TIER_PROBS = new float[][]{
			{20, 60, 15, 4, 1},
			{0, 25, 50, 20, 5},
			{0, 0, 40, 50, 10},
			{0, 0, 20, 40, 40},
			{0, 0, 0, 20, 80}
	};

	public static TerrariaCastWeapon randomForFloorSet(String kind, int floorSet){
		floorSet = Math.max(0, Math.min(4, floorSet));
		int tier = com.watabou.utils.Random.chances(TIER_PROBS[floorSet]) + 1;
		java.util.ArrayList<Def> pool = new java.util.ArrayList<>();
		for (Def d : ALL){
			if (d.kind.equals(kind) && d.tier == tier) pool.add(d);
		}
		if (pool.isEmpty()){
			for (Def d : ALL) if (d.kind.equals(kind)) pool.add(d);
		}
		if (pool.isEmpty()) return null;
		return new TerrariaCastWeapon(pool.get(com.watabou.utils.Random.Int(pool.size())));
	}
}