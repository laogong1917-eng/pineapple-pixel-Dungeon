package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.watabou.gltextures.TextureCache;

import java.util.HashMap;

/** Maps a weapon key to its Terraria projectile sprite (local-use art). */
public class TerrariaProjectileSprites {

	private static final HashMap<String, String> SPRITES = new HashMap<>();
	private static final HashMap<String, int[]> ANIMATIONS = new HashMap<>();
	static {
		SPRITES.put("chain_knife", "sprites/terraria_projectiles/p_273_Chain_Knife_projectile_png.png");
		SPRITES.put("wooden_boomerang", "sprites/terraria_projectiles/p_52_Wooden_Boomerang_png.png");
		SPRITES.put("wooden_yoyo", "sprites/terraria_projectiles/p_541_Wooden_Yoyo_projectile_png.png");
		SPRITES.put("amazon", "sprites/terraria_projectiles/p_544_Amazon_projectile_png.png");
		SPRITES.put("artery", "sprites/terraria_projectiles/p_543_Artery_projectile_png.png");
		SPRITES.put("axearang", "sprites/terraria_projectiles/p_1052_Axearang_png.png");
		SPRITES.put("bloody_machete", "sprites/terraria_projectiles/p_320_Bloody_Machete_png.png");
		SPRITES.put("enchanted_boomerang", "sprites/terraria_projectiles/p_6_Enchanted_Boomerang_png.png");
		SPRITES.put("flaming_mace", "sprites/terraria_projectiles/p_948_Flaming_Mace_projectile_png.png");
		SPRITES.put("fruitcake_chakram", "sprites/terraria_projectiles/p_333_Fruitcake_Chakram_png.png");
		SPRITES.put("light_s_bane", "sprites/terraria_projectiles/p_974_Light_s_Bane_projectile_inverted_gif.png");
		SPRITES.put("mace", "sprites/terraria_projectiles/p_947_Mace_projectile_png.png");
		SPRITES.put("malaise", "sprites/terraria_projectiles/p_542_Malaise_projectile_png.png");
		SPRITES.put("mandible_blade", "sprites/terraria_projectiles/p_1082_Mandible_Blade_png.png");
		SPRITES.put("rally", "sprites/terraria_projectiles/p_548_Rally_projectile_png.png");
		SPRITES.put("storm_spear", "sprites/terraria_projectiles/p_730_Storm_Spear_projectile_png.png");
		SPRITES.put("stylish_scissors", "sprites/terraria_projectiles/p_1083_Stylish_Scissors_png.png");
		SPRITES.put("terragrim", "sprites/terraria_projectiles/p_735_Terragrim_projectile_gif.png");
		SPRITES.put("amarok", "sprites/terraria_projectiles/p_552_Amarok_projectile_png.png");
		SPRITES.put("ball_o_hurt", "sprites/terraria_projectiles/p_25_Ball_O_Hurt_projectile_png.png");
		SPRITES.put("bananarang", "sprites/terraria_projectiles/p_272_Bananarang_png.png");
		SPRITES.put("bee_keeper", "sprites/terraria_projectiles/p_181_Bee_projectile_gif.png");
		SPRITES.put("blue_moon", "sprites/terraria_projectiles/p_26_Blue_Moon_projectile_png.png");
		SPRITES.put("cascade", "sprites/terraria_projectiles/p_545_Cascade_projectile_png.png");
		SPRITES.put("chik", "sprites/terraria_projectiles/p_546_Chik_projectile_png.png");
		SPRITES.put("chlorophyte_partisan", "sprites/terraria_projectiles/p_222_Chlorophyte_Partisan_projectile_png.png");
		SPRITES.put("code_1", "sprites/terraria_projectiles/p_534_Code_1_projectile_png.png");
		SPRITES.put("combat_wrench", "sprites/terraria_projectiles/p_902_Combat_Wrench_png.png");
		SPRITES.put("enchanted_sword", "sprites/terraria_projectiles/p_173_Enchanted_Sword_Beam_png.png");
		SPRITES.put("flamarang", "sprites/terraria_projectiles/p_19_Flamarang_png.png");
		SPRITES.put("flying_knife", "sprites/terraria_projectiles/p_491_Flying_Knife_png.png");
		SPRITES.put("frostbrand", "sprites/terraria_projectiles/p_119_Frost_Bolt_png.png");
		SPRITES.put("ghastly_glaive", "sprites/terraria_projectiles/p_699_Ghastly_Glaive_projectile_png.png");
		SPRITES.put("hel_fire", "sprites/terraria_projectiles/p_553_Hel_Fire_projectile_png.png");
		SPRITES.put("hive_five", "sprites/terraria_projectiles/p_999_Hive_Five_projectile_png.png");
		SPRITES.put("ice_boomerang", "sprites/terraria_projectiles/p_113_Ice_Boomerang_png.png");
		SPRITES.put("ko_cannon", "sprites/terraria_projectiles/p_271_Boxing_Glove_projectile_png.png");
		SPRITES.put("phaseblades", "sprites/terraria_projectiles/p_1059_Blue_Phaseblade_png.png");
		SPRITES.put("shadowflame_knife", "sprites/terraria_projectiles/p_497_Shadowflame_Knife_png.png");
		SPRITES.put("shroomerang", "sprites/terraria_projectiles/p_867_Shroomerang_png.png");
		SPRITES.put("sunfury", "sprites/terraria_projectiles/p_35_Sunfury_projectile_png.png");
		SPRITES.put("the_meatball", "sprites/terraria_projectiles/p_154_The_Meatball_projectile_png.png");
		SPRITES.put("thorn_chakram", "sprites/terraria_projectiles/p_33_Thorn_Chakram_png.png");
		SPRITES.put("trimarang", "sprites/terraria_projectiles/p_1000_Trimarang_png.png");
		SPRITES.put("valor", "sprites/terraria_projectiles/p_564_Valor_projectile_png.png");
		SPRITES.put("vampire_knives", "sprites/terraria_projectiles/p_304_Vampire_Knife_projectile_png.png");
		SPRITES.put("anchor", "sprites/terraria_projectiles/p_383_Anchor_png.png");
		SPRITES.put("beam_sword", "sprites/terraria_projectiles/p_116_Beam_Sword_Beam_png.png");
		SPRITES.put("chain_guillotines", "sprites/terraria_projectiles/p_481_Chain_Guillotine_png.png");
		SPRITES.put("code_2", "sprites/terraria_projectiles/p_547_Code_2_projectile_png.png");
		SPRITES.put("death_sickle", "sprites/terraria_projectiles/p_274_Death_Sickle_projectile_gif.png");
		SPRITES.put("flint", "sprites/terraria_projectiles/p_1040_Nightglow_projectile_png.png");
		SPRITES.put("gradient", "sprites/terraria_projectiles/p_563_Gradient_projectile_png.png");
		SPRITES.put("ice_sickle", "sprites/terraria_projectiles/p_263_Ice_Sickle_projectile_gif.png");
		SPRITES.put("light_disc", "sprites/terraria_projectiles/p_106_Light_Disc_png.png");
		SPRITES.put("mushroom_spear", "sprites/terraria_projectiles/p_130_Mushroom_Spear_projectile_png.png");
		SPRITES.put("obsidian_swordfish", "sprites/terraria_projectiles/p_367_Obsidian_Swordfish_projectile_png.png");
		SPRITES.put("phasesabers", "sprites/terraria_projectiles/p_1065_Blue_Phasesaber_png.png");
		SPRITES.put("scourge_of_the_corruptor", "sprites/terraria_projectiles/p_306_Eater_s_Bite_projectile_png.png");
		SPRITES.put("seedler", "sprites/terraria_projectiles/p_483_Seedler_projectile_png.png");
		SPRITES.put("sleepy_octopod", "sprites/terraria_projectiles/p_697_Sleepy_Octopod_projectile_png.png");
		SPRITES.put("waffle_s_iron", "sprites/terraria_projectiles/p_1012_Waffle_png.png");
		SPRITES.put("yelets", "sprites/terraria_projectiles/p_549_Yelets_projectile_png.png");
		SPRITES.put("chlorophyte_claymore", "sprites/terraria_projectiles/p_1126_Chlorophyte_Claymore_projectile_png.png");
		SPRITES.put("christmas_tree_sword", "sprites/terraria_projectiles/p_907_Ornament_png.png");
		SPRITES.put("dao_of_pow", "sprites/terraria_projectiles/p_63_Dao_of_Pow_projectile_png.png");
		SPRITES.put("daybreak", "sprites/terraria_projectiles/p_636_Daybreak_projectile_png.png");
		SPRITES.put("drippler_crippler", "sprites/terraria_projectiles/p_757_Drippler_Crippler_projectile_png.png");
		SPRITES.put("excalibur", "sprites/terraria_projectiles/p_982_Excalibur_projectile_png.png");
		SPRITES.put("flairon", "sprites/terraria_projectiles/p_1058_Flairon_projectile_png.png");
		SPRITES.put("flower_pow", "sprites/terraria_projectiles/p_247_Flower_Pow_projectile_png.png");
		SPRITES.put("flying_dragon", "sprites/terraria_projectiles/p_684_Flying_Dragon_projectile_png.png");
		SPRITES.put("golem_fist", "sprites/terraria_projectiles/p_262_Golem_Fist_projectile_png.png");
		SPRITES.put("influx_waver", "sprites/terraria_projectiles/p_451_Influx_Waver_Beam_png.png");
		SPRITES.put("keybrand", "sprites/terraria_projectiles/p_1074_Keybrand_png.png");
		SPRITES.put("kraken", "sprites/terraria_projectiles/p_554_Kraken_projectile_png.png");
		SPRITES.put("meowmere", "sprites/terraria_projectiles/p_502_Meowmere_projectile_png.png");
		SPRITES.put("north_pole", "sprites/terraria_projectiles/p_342_North_Pole_projectile_png.png");
		SPRITES.put("paladin_s_hammer", "sprites/terraria_projectiles/p_301_Paladin_s_Hammer_projectile_png.png");
		SPRITES.put("possessed_hatchet", "sprites/terraria_projectiles/p_182_Possessed_Hatchet_png.png");
		SPRITES.put("sergeant_united_shield", "sprites/terraria_projectiles/p_866_Sergeant_United_Shield_projectile_gif.png");
		SPRITES.put("sky_dragon_s_fury", "sprites/terraria_projectiles/p_707_Sky_Dragon_s_Fury_projectile_png.png");
		SPRITES.put("solar_eruption", "sprites/terraria_projectiles/p_611_Solar_Eruption_projectile_png.png");
		SPRITES.put("star_wrath", "sprites/terraria_projectiles/p_503_Star_Wrath_projectile_png.png");
		SPRITES.put("starlight", "sprites/terraria_projectiles/p_927_Starlight_projectile_png.png");
		SPRITES.put("terrarian", "sprites/terraria_projectiles/p_603_Terrarian_Projectile_2_png.png");
		SPRITES.put("the_eye_of_cthulhu", "sprites/terraria_projectiles/p_555_The_Eye_of_Cthulhu_projectile_png.png");
		SPRITES.put("the_horseman_s_blade", "sprites/terraria_projectiles/p_997_The_Horseman_s_Blade_projectile_png.png");
		SPRITES.put("true_copper_shortsword", "sprites/terraria_projectiles/p_1100_True_Copper_Shortsword_png.png");
		SPRITES.put("true_excalibur", "sprites/terraria_projectiles/p_983_True_Excalibur_projectile_png.png");
		SPRITES.put("true_night_s_edge", "sprites/terraria_projectiles/p_973_True_Night_s_Edge_projectile_png.png");
		SPRITES.put("zenith", "sprites/terraria_projectiles/p_933_Zenith_png.png");
		ANIMATIONS.put("sprites/terraria_projectiles/p_974_Light_s_Bane_projectile_inverted_gif.png", new int[]{12, 11});
		ANIMATIONS.put("sprites/terraria_projectiles/p_735_Terragrim_projectile_gif.png", new int[]{28, 50});
		ANIMATIONS.put("sprites/terraria_projectiles/p_181_Bee_projectile_gif.png", new int[]{4, 20});
		ANIMATIONS.put("sprites/terraria_projectiles/p_274_Death_Sickle_projectile_gif.png", new int[]{4, 12});
		ANIMATIONS.put("sprites/terraria_projectiles/p_263_Ice_Sickle_projectile_gif.png", new int[]{4, 12});
		ANIMATIONS.put("sprites/terraria_projectiles/p_866_Sergeant_United_Shield_projectile_gif.png", new int[]{4, 12});
		ANIMATIONS.put("sprites/terraria_projectiles/p_611_Solar_Eruption_projectile_png.png", new int[]{4, 12});
	}

	public static int[] animation(String asset){ return ANIMATIONS.get(asset); }

	public static String image(String key){
		return SPRITES.get(key);
	}

	public static java.util.Collection<String> all(){
		return SPRITES.values();
	}

	/** Load all projectile textures up-front so the first shot does not hitch a turn. */
	public static void preload(){
		for (String asset : SPRITES.values()){
			try {
				TextureCache.get(asset);
			} catch (Exception ignored){
			}
		}
	}
}