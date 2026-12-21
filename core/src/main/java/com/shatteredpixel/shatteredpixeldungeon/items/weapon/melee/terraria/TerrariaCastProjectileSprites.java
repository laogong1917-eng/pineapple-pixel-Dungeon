package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import java.util.HashMap;

public class TerrariaCastProjectileSprites {

	private static final HashMap<String, String> SPRITES = new HashMap<>();
	private static final HashMap<String, int[]> ANIMATIONS = new HashMap<>();
	static {
		SPRITES.put("amethyst_staff", "sprites/terraria_cast_projectiles/p_121_Amethyst_Bolt_png.png");
		SPRITES.put("bee_gun", "sprites/terraria_cast_projectiles/p_181_Bee_projectile_gif.png");
		SPRITES.put("crimson_rod", "sprites/terraria_cast_projectiles/p_243_Blood_Cloud_projectile_animated_gif.png");
		SPRITES.put("daybloom_staff", "sprites/terraria_cast_projectiles/p_1114_Daybloom_Pellet_png.png");
		SPRITES.put("glacier_fang", "sprites/terraria_cast_projectiles/p_1115_Glacier_Fang_projectile_gif.png");
		SPRITES.put("vilethorn", "sprites/terraria_cast_projectiles/p_7_Vilethorn_projectile_png.png");
		SPRITES.put("wand_of_sparking", "sprites/terraria_cast_projectiles/spark.png");
		SPRITES.put("weather_pain", "sprites/terraria_cast_projectiles/p_969_Hurtnado_gif.png");
		SPRITES.put("amber_staff", "sprites/terraria_cast_projectiles/p_597_Amber_Bolt_png.png");
		SPRITES.put("diamond_staff", "sprites/terraria_cast_projectiles/p_126_Diamond_Bolt_png.png");
		SPRITES.put("emerald_staff", "sprites/terraria_cast_projectiles/p_124_Emerald_Bolt_png.png");
		SPRITES.put("mystic_bloom", "sprites/terraria_cast_projectiles/p_1116_Mystic_Petal_gif.png");
		SPRITES.put("ruby_staff", "sprites/terraria_cast_projectiles/p_125_Ruby_Bolt_png.png");
		SPRITES.put("sapphire_staff", "sprites/terraria_cast_projectiles/p_123_Sapphire_Bolt_png.png");
		SPRITES.put("space_gun", "sprites/terraria_cast_projectiles/p_20_Green_Laser_projectile_png.png");
		SPRITES.put("topaz_staff", "sprites/terraria_cast_projectiles/p_122_Topaz_Bolt_png.png");
		SPRITES.put("wand_of_frosting", "sprites/terraria_cast_projectiles/frost_spark.png");
		SPRITES.put("water_bolt", "sprites/terraria_cast_projectiles/p_27_Water_Bolt_projectile_png.png");
		SPRITES.put("aqua_scepter", "sprites/terraria_cast_projectiles/p_22_Water_Stream_projectile_png.png");
		SPRITES.put("book_of_skulls", "sprites/terraria_cast_projectiles/p_837_Skull_projectile_png.png");
		SPRITES.put("crystal_storm", "sprites/terraria_cast_projectiles/p_94_Crystal_Storm_projectile_png.png");
		SPRITES.put("crystal_vile_shard", "sprites/terraria_cast_projectiles/p_494_Crystal_Vile_Shard_Shaft_png.png");
		SPRITES.put("demon_scythe", "sprites/terraria_cast_projectiles/p_45_Demon_Scythe_projectile_gif.png");
		SPRITES.put("flamelash", "sprites/terraria_cast_projectiles/p_34_Flamelash_projectile_gif.png");
		SPRITES.put("flower_of_fire", "sprites/terraria_cast_projectiles/p_15_Ball_of_Fire_png.png");
		SPRITES.put("golden_shower", "sprites/terraria_cast_projectiles/p_280_Golden_Shower_projectile_png.png");
		SPRITES.put("gray_zapinator", "sprites/terraria_cast_projectiles/p_876_Zapinator_projectile_png.png");
		SPRITES.put("ice_rod", "sprites/terraria_cast_projectiles/p_80_Ice_Block_projectile_png.png");
		SPRITES.put("killing_deck", "sprites/terraria_cast_projectiles/p_1024_Killing_Card_png.png");
		SPRITES.put("laser_rifle", "sprites/terraria_cast_projectiles/p_88_Purple_Laser_projectile_png.png");
		SPRITES.put("life_drain", "sprites/terraria_cast_projectiles/p_476_Life_Drain_png.png");
		SPRITES.put("magic_dagger", "sprites/terraria_cast_projectiles/p_93_Magic_Dagger_png.png");
		SPRITES.put("magic_missile", "sprites/terraria_cast_projectiles/p_16_Magic_Missile_projectile_png.png");
		SPRITES.put("nettle_burst", "sprites/terraria_cast_projectiles/p_150_Nettle_Burst_1_png.png");
		SPRITES.put("nimbus_rod", "sprites/terraria_cast_projectiles/p_237_Rain_Cloud_projectile_animated_gif.png");
		SPRITES.put("shadowflame_hex_doll", "sprites/terraria_cast_projectiles/shadowflame_tentacle.png");
		SPRITES.put("sky_fracture", "sprites/terraria_cast_projectiles/p_660_Sky_Fracture_projectile_png.png");
		SPRITES.put("thunder_zapper", "sprites/terraria_cast_projectiles/p_731_Thunder_Zapper_projectile_gif.png");
		SPRITES.put("tome_of_infinite_wisdom", "sprites/terraria_cast_projectiles/p_712_Tome_of_Infinite_Wisdom_projectile_png.png");
		SPRITES.put("wasp_gun", "sprites/terraria_cast_projectiles/p_189_Wasp_gif.png");
		SPRITES.put("bat_scepter", "sprites/terraria_cast_projectiles/p_316_Bat_projectile_gif.png");
		SPRITES.put("blizzard_staff", "sprites/terraria_cast_projectiles/p_337_Blizzard_gif.png");
		SPRITES.put("blood_thorn", "sprites/terraria_cast_projectiles/p_756_Blood_Thorn_projectile_png.png");
		SPRITES.put("clinger_staff", "sprites/terraria_cast_projectiles/p_482_Clinger_Staff_projectile_png.png");
		SPRITES.put("crystal_serpent", "sprites/terraria_cast_projectiles/crystal_shard.png");
		SPRITES.put("cursed_flames", "sprites/terraria_cast_projectiles/p_95_Cursed_Flame_projectile_png.png");
		SPRITES.put("frost_staff", "sprites/terraria_cast_projectiles/p_359_Frost_Bolt_png.png");
		SPRITES.put("leaf_blower", "sprites/terraria_cast_projectiles/p_206_Leaf_projectile_gif.png");
		SPRITES.put("magical_harp", "sprites/terraria_cast_projectiles/p_76_Note_1_png.png");
		SPRITES.put("magnet_sphere", "sprites/terraria_cast_projectiles/p_254_Magnet_Sphere_projectile_gif.png");
		SPRITES.put("medusa_head", "sprites/terraria_cast_projectiles/p_535_Medusa_Head_gif.png");
		SPRITES.put("meteor_staff", "sprites/terraria_cast_projectiles/p_424_Meteor_1_projectile_png.png");
		SPRITES.put("nightglow", "sprites/terraria_cast_projectiles/p_931_Nightglow_projectile_png.png");
		SPRITES.put("poison_staff", "sprites/terraria_cast_projectiles/p_265_Poison_Fang_projectile_png.png");
		SPRITES.put("rainbow_gun", "sprites/terraria_cast_projectiles/p_250_Rainbow_projectile_png.png");
		SPRITES.put("rainbow_rod", "sprites/terraria_cast_projectiles/p_79_Rainbow_Rod_projectile_png.png");
		SPRITES.put("razorpine", "sprites/terraria_cast_projectiles/p_336_Pine_Needle_png.png");
		SPRITES.put("toxic_flask", "sprites/terraria_cast_projectiles/p_510_Toxic_Flask_projectile_png.png");
		SPRITES.put("venom_staff", "sprites/terraria_cast_projectiles/p_355_Venom_Fang_png.png");
		SPRITES.put("arc_surge", "sprites/terraria_cast_projectiles/p_1122_Arc_Surge_png.png");
		SPRITES.put("betsy_s_wrath", "sprites/terraria_cast_projectiles/p_711_Betsy_s_Fireball_png.png");
		SPRITES.put("bubble_gun", "sprites/terraria_cast_projectiles/p_410_Bubble_Gun_projectile_png.png");
		SPRITES.put("charged_blaster_cannon", "sprites/terraria_cast_projectiles/p_459_Charged_Blaster_Orb_gif.png");
		SPRITES.put("flower_of_frost", "sprites/terraria_cast_projectiles/p_253_Ball_of_Frost_projectile_png.png");
		SPRITES.put("heat_ray", "sprites/terraria_cast_projectiles/p_260_Heat_Ray_png.png");
		SPRITES.put("inferno_fork", "sprites/terraria_cast_projectiles/inferno_fireball.png");
		SPRITES.put("laser_machinegun", "sprites/terraria_cast_projectiles/p_440_Laser_projectile_png.png");
		SPRITES.put("last_prism", "sprites/terraria_cast_projectiles/p_633_Last_Prism_projectile_gif.png");
		SPRITES.put("lightning_strike", "sprites/terraria_cast_projectiles/p_1117_Lightning_Strike_projectile_png.png");
		SPRITES.put("lunar_flare", "sprites/terraria_cast_projectiles/p_645_Lunar_Flare_projectile_gif.png");
		SPRITES.put("nebula_arcanum", "sprites/terraria_cast_projectiles/p_617_Nebula_Arcanum_projectile_png.png");
		SPRITES.put("nebula_blaze", "sprites/terraria_cast_projectiles/p_634_Nebula_Blaze_projectile_gif.png");
		SPRITES.put("orange_zapinator", "sprites/terraria_cast_projectiles/p_876_Zapinator_projectile_png.png");
		SPRITES.put("razorblade_typhoon", "sprites/terraria_cast_projectiles/p_409_Typhoon_gif.png");
		SPRITES.put("resonance_scepter", "sprites/terraria_cast_projectiles/p_950_Royal_Resonance_png.png");
		SPRITES.put("shadowbeam_staff", "sprites/terraria_cast_projectiles/p_294_Shadowbeam_Staff_png.png");
		SPRITES.put("spectre_staff", "sprites/terraria_cast_projectiles/lost_soul.png");
		SPRITES.put("spirit_flame", "sprites/terraria_cast_projectiles/p_659_Spirit_Flame_projectile_gif.png");
		SPRITES.put("staff_of_earth", "sprites/terraria_cast_projectiles/p_261_Staff_of_Earth_projectile_png.png");
		SPRITES.put("stellar_tune", "sprites/terraria_cast_projectiles/stellar_star.png");
		SPRITES.put("unholy_trident", "sprites/terraria_cast_projectiles/p_114_Unholy_Trident_projectile_png.png");
		SPRITES.put("blowpipe", "sprites/terraria_cast_projectiles/p_51_Seed_projectile_png.png");
		SPRITES.put("boreal_wood_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("copper_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("ebonwood_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("iron_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("lead_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("minishark", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("palm_wood_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("rich_mahogany_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("shadewood_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("tin_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("wooden_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("ash_wood_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("blood_rain_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("boomstick", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("demon_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("flintlock_pistol", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("gold_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("paintball_gun", "sprites/terraria_cast_projectiles/paintball_0.png");
		SPRITES.put("pew_matic_horn", "sprites/terraria_cast_projectiles/p_968_Pew_Matic_Stuff_png.png");
		SPRITES.put("platinum_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("quad_barrel_shotgun", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("red_ryder", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("silver_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("snowball_cannon", "sprites/terraria_cast_projectiles/p_166_Snow_Ball_friendly_projectile_png.png");
		SPRITES.put("tendon_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("the_undertaker", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("tungsten_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("ale_tosser", "sprites/terraria_cast_projectiles/p_669_Ale_png.png");
		SPRITES.put("blowgun", "sprites/terraria_cast_projectiles/p_51_Seed_projectile_png.png");
		SPRITES.put("celebration", "sprites/terraria_cast_projectiles/p_134_Rocket_I_png.png");
		SPRITES.put("chlorophyte_shotbow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("clockwork_assault_rifle", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("cobalt_repeater", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("dart_pistol", "sprites/terraria_cast_projectiles/p_184_Poison_Dart_projectile_png.png");
		SPRITES.put("flamethrower", "sprites/terraria_cast_projectiles/p_85_Flamethrower_projectile_gif.png");
		SPRITES.put("gatligator", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("handgun", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("harpoon", "sprites/terraria_cast_projectiles/p_23_Harpoon_projectile_png.png");
		SPRITES.put("hellwing_bow", "sprites/terraria_cast_projectiles/p_485_Hellwing_Bat_gif.png");
		SPRITES.put("megashark", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("molten_fury", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("musket", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("onyx_blaster", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("pearlwood_bow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("phantom_phoenix", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("phoenix_blaster", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("revolver", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("sandgun", "sprites/terraria_cast_projectiles/p_42_Sand_Ball_png.png");
		SPRITES.put("shotgun", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("star_cannon", "sprites/terraria_cast_projectiles/p_955_Fallen_Star_png.png");
		SPRITES.put("the_bee_s_knees", "sprites/terraria_cast_projectiles/p_469_Bee_Arrow_png.png");
		SPRITES.put("uzi", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("adamantite_repeater", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("aerial_bane", "sprites/terraria_cast_projectiles/p_710_Aerial_Bane_projectile_png.png");
		SPRITES.put("celebration_mk2", "sprites/terraria_cast_projectiles/p_715_Celebration_Mk2_projectile_png.png");
		SPRITES.put("chain_gun", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("daedalus_stormbow", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("electrosphere_launcher", "sprites/terraria_cast_projectiles/p_442_Electrosphere_Missile_png.png");
		SPRITES.put("ice_bow", "sprites/terraria_cast_projectiles/p_120_Frost_Arrow_png.png");
		SPRITES.put("marrow", "sprites/terraria_cast_projectiles/p_117_Bone_Arrow_projectile_png.png");
		SPRITES.put("mythril_repeater", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("orichalcum_repeater", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("palladium_repeater", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("piranha_gun", "sprites/terraria_cast_projectiles/p_190_Piranha_Gun_projectile_gif.png");
		SPRITES.put("shadowflame_bow", "sprites/terraria_cast_projectiles/p_495_Shadowflame_Arrow_png.png");
		SPRITES.put("stynger", "sprites/terraria_cast_projectiles/p_246_Stynger_Shot_png.png");
		SPRITES.put("tactical_shotgun", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("titanium_repeater", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("toxikarp", "sprites/terraria_cast_projectiles/p_523_Toxic_Bubble_png.png");
		SPRITES.put("xenopopper", "sprites/terraria_cast_projectiles/p_444_Xenopopper_projectile_png.png");
		SPRITES.put("barrel_launcher", "sprites/terraria_cast_projectiles/p_1023_Barrel_projectile_png.png");
		SPRITES.put("candy_corn_rifle", "sprites/terraria_cast_projectiles/p_311_Candy_Corn_projectile_png.png");
		SPRITES.put("dart_rifle", "sprites/terraria_cast_projectiles/p_184_Poison_Dart_projectile_png.png");
		SPRITES.put("elf_melter", "sprites/terraria_cast_projectiles/p_85_Flamethrower_projectile_gif.png");
		SPRITES.put("eventide", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("grenade_launcher", "sprites/terraria_cast_projectiles/p_133_Grenade_I_png.png");
		SPRITES.put("hallowed_repeater", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("jack_o_lantern_launcher", "sprites/terraria_cast_projectiles/p_312_Explosive_Jack_O_Lantern_png.png");
		SPRITES.put("nail_gun", "sprites/terraria_cast_projectiles/p_514_Nail2_projectile_png.png");
		SPRITES.put("phantasm", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("proximity_mine_launcher", "sprites/terraria_cast_projectiles/p_135_Mine_I_png.png");
		SPRITES.put("pulse_bow", "sprites/terraria_cast_projectiles/pulse_bolt.png");
		SPRITES.put("rocket_launcher", "sprites/terraria_cast_projectiles/p_134_Rocket_I_png.png");
		SPRITES.put("s_d_m_g", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("sniper_rifle", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("snowman_cannon", "sprites/terraria_cast_projectiles/p_338_Snowman_Rocket_I_png.png");
		SPRITES.put("stake_launcher", "sprites/terraria_cast_projectiles/p_323_Stake_png.png");
		SPRITES.put("super_star_shooter", "sprites/terraria_cast_projectiles/p_728_White_Star_png.png");
		SPRITES.put("tsunami", "sprites/terraria_cast_projectiles/p_1_Wooden_Arrow_png.png");
		SPRITES.put("venus_magnum", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		SPRITES.put("vortex_beater", "sprites/terraria_cast_projectiles/p_14_Bullet_projectile_png.png");
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_181_Bee_projectile_gif.png", new int[]{4, 20});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_243_Blood_Cloud_projectile_animated_gif.png", new int[]{4, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_1115_Glacier_Fang_projectile_gif.png", new int[]{3, 4});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_969_Hurtnado_gif.png", new int[]{8, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_1116_Mystic_Petal_gif.png", new int[]{9, 14});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_45_Demon_Scythe_projectile_gif.png", new int[]{8, 20});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_34_Flamelash_projectile_gif.png", new int[]{6, 12});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_237_Rain_Cloud_projectile_animated_gif.png", new int[]{4, 14});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_731_Thunder_Zapper_projectile_gif.png", new int[]{4, 12});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_189_Wasp_gif.png", new int[]{4, 20});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_316_Bat_projectile_gif.png", new int[]{4, 14});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_337_Blizzard_gif.png", new int[]{5, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_206_Leaf_projectile_gif.png", new int[]{5, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_254_Magnet_Sphere_projectile_gif.png", new int[]{5, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_535_Medusa_Head_gif.png", new int[]{24, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_439_Laser_Machinegun_gif.png", new int[]{6, 20});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_633_Last_Prism_projectile_gif.png", new int[]{5, 12});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_645_Lunar_Flare_projectile_gif.png", new int[]{7, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_634_Nebula_Blaze_projectile_gif.png", new int[]{4, 12});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_409_Typhoon_gif.png", new int[]{3, 12});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_712_Tome_of_Infinite_Wisdom_projectile_png.png", new int[]{8, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_659_Spirit_Flame_projectile_gif.png", new int[]{4, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_85_Flamethrower_projectile_gif.png", new int[]{7, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_485_Hellwing_Bat_gif.png", new int[]{5, 20});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_714_Celebration_Mk2_gif.png", new int[]{7, 17});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_190_Piranha_Gun_projectile_gif.png", new int[]{4, 12});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_615_Vortex_Beater_gif.png", new int[]{7, 20});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_459_Charged_Blaster_Orb_gif.png", new int[]{3, 10});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_706_Phantom_Phoenix_projectile_animated_gif.png", new int[]{8, 20});
		ANIMATIONS.put("sprites/terraria_cast_projectiles/p_660_Sky_Fracture_projectile_png.png", new int[]{14, 16});
	}

	public static String image(String key){ return SPRITES.get(key); }

	/** Returns {frameCount, fps} when the asset is an animated sprite strip. */
	public static int[] animation(String asset){ return ANIMATIONS.get(asset); }

	public static java.util.Collection<String> all(){ return SPRITES.values(); }

	public static void preload(){
		for (String asset : SPRITES.values()){
			try { com.watabou.gltextures.TextureCache.get(asset); } catch (Exception ignored){}
		}
		try { com.watabou.gltextures.TextureCache.get(TerrariaWaterStream.ASSET); } catch (Exception ignored){}
		TerrariaPrismBeam.preload();
		try { com.watabou.gltextures.TextureCache.get(TerrariaBeam.ASSET); } catch (Exception ignored){}
		for (String asset : new String[]{
				"sprites/terraria_cast_projectiles/p_616_Vortex_Rocket_png.png",
				"sprites/terraria_cast_projectiles/p_706_Phantom_Phoenix_projectile_animated_gif.png",
				"sprites/terraria_cast_projectiles/p_631_Phantasm_Arrow_png.png",
				"sprites/terraria_cast_projectiles/p_639_Twilight_Lance_png.png",
				"sprites/terraria_cast_projectiles/p_511_Toxic_Cloud_1_projectile_png.png",
				"sprites/terraria_cast_projectiles/p_512_Toxic_Cloud_2_projectile_png.png",
				"sprites/terraria_cast_projectiles/p_513_Toxic_Cloud_3_projectile_png.png",
				"sprites/terraria_cast_projectiles/p_493_Crystal_Vile_Shard_Head_png.png",
				"sprites/terraria_cast_projectiles/inferno_explosion.png"}){
			try { com.watabou.gltextures.TextureCache.get(asset); } catch (Exception ignored){}
		}
		for (int i = 0; i < 6; i++){
			try { com.watabou.gltextures.TextureCache.get("sprites/terraria_cast_projectiles/paintball_" + i + ".png"); } catch (Exception ignored){}
		}
	}
}