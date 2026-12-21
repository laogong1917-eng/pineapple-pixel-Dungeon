package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

public class TerrariaCastSounds {
	public static final String[] ALL = {
		"sounds/terraria/item_1.wav", "sounds/terraria_cast/dd2_betsy_fireball_shot_0.wav",
		"sounds/terraria_cast/dd2_book_staff_cast_0.wav", "sounds/terraria_cast/deadcells_barrel_launcher_fire.wav",
		"sounds/terraria_cast/item_1.wav", "sounds/terraria_cast/item_10.wav",
		"sounds/terraria_cast/item_100.wav", "sounds/terraria_cast/item_102.wav",
		"sounds/terraria_cast/item_103.wav", "sounds/terraria_cast/item_106.wav",
		"sounds/terraria_cast/item_109.wav", "sounds/terraria_cast/item_11.wav",
		"sounds/terraria_cast/item_111.wav", "sounds/terraria_cast/item_117.wav",
		"sounds/terraria_cast/item_12.wav", "sounds/terraria_cast/item_13.wav",
		"sounds/terraria_cast/item_15.wav", "sounds/terraria_cast/item_156.wav",
		"sounds/terraria_cast/item_157.wav", "sounds/terraria_cast/item_158.wav",
		"sounds/terraria_cast/item_183.wav", "sounds/terraria_cast/item_184.wav",
		"sounds/terraria_cast/item_20.wav", "sounds/terraria_cast/item_21.wav",
		"sounds/terraria_cast/item_28.wav", "sounds/terraria_cast/item_31.wav",
		"sounds/terraria_cast/item_32.wav", "sounds/terraria_cast/item_34.wav",
		"sounds/terraria_cast/item_36.wav", "sounds/terraria_cast/item_38.wav",
		"sounds/terraria_cast/item_39.wav", "sounds/terraria_cast/item_40.wav",
		"sounds/terraria_cast/item_41.wav", "sounds/terraria_cast/item_43.wav",
		"sounds/terraria_cast/item_5.wav", "sounds/terraria_cast/item_61.wav",
		"sounds/terraria_cast/item_63.wav", "sounds/terraria_cast/item_64.wav",
		"sounds/terraria_cast/item_66.wav", "sounds/terraria_cast/item_67.wav",
		"sounds/terraria_cast/item_69.wav", "sounds/terraria_cast/item_7.wav",
		"sounds/terraria_cast/item_72.wav", "sounds/terraria_cast/item_73.wav",
		"sounds/terraria_cast/item_75.wav", "sounds/terraria_cast/item_8.wav",
		"sounds/terraria_cast/item_82.wav", "sounds/terraria_cast/item_84.wav",
		"sounds/terraria_cast/item_85.wav", "sounds/terraria_cast/item_88.wav",
		"sounds/terraria_cast/item_9.wav", "sounds/terraria_cast/item_92.wav",
		"sounds/terraria_cast/item_95.wav", "sounds/terraria_cast/item_97.wav",
		"sounds/terraria_cast/item_98.wav", "sounds/terraria_cast/item_99.wav"
	};

	public static void preload(){
		com.watabou.noosa.audio.Sample.INSTANCE.load(ALL);
	}
}