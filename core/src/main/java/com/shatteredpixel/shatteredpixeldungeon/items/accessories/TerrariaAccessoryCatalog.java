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

package com.shatteredpixel.shatteredpixeldungeon.items.accessories;

import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessory.Def;
import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessory.Effect;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/** Catalog of classic Terraria accessories. */
public class TerrariaAccessoryCatalog {

	private static TerrariaAccessory.Mod m( TerrariaAccessory.Effect effect, float amount ){
		return new TerrariaAccessory.Mod(effect, amount);
	}

	public static final TerrariaAccessory.Def[] ALL = {
			new Def("hermes_boots", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.SPEED, 0.15f)),
			new Def("flurry_boots", ItemSpriteSheet.FERRET_TUFT, 1, m(Effect.SPEED, 0.12f)),
			new Def("sailfish_boots", ItemSpriteSheet.FERRET_TUFT, 1, m(Effect.SPEED, 0.12f)),
			new Def("dunerider_boots", ItemSpriteSheet.FERRET_TUFT, 1, m(Effect.SPEED, 0.12f)),
			new Def("amphibian_boots", ItemSpriteSheet.MOSSY_CLUMP, 2, m(Effect.SPEED, 0.1f), m(Effect.ACCURACY, 0.05f)),
			new Def("frostspark_boots", ItemSpriteSheet.FERRET_TUFT, 3, m(Effect.SPEED, 0.18f), m(Effect.KNOCKBACK_IMMUNE, 1f)),
			new Def("lightning_boots", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.SPEED, 0.16f)),
			new Def("terraspark_boots", ItemSpriteSheet.FERRET_TUFT, 4, m(Effect.SPEED, 0.22f), m(Effect.KNOCKBACK_IMMUNE, 1f)),
			new Def("shiny_red_balloon", ItemSpriteSheet.WONDROUS_RESIN, 1, m(Effect.MAX_HP, 10f), m(Effect.EVASION, 0.05f)),
			new Def("cloud_in_a_bottle", ItemSpriteSheet.MOSSY_CLUMP, 1, m(Effect.EVASION, 0.08f)),
			new Def("blizzard_in_a_bottle", ItemSpriteSheet.MOSSY_CLUMP, 2, m(Effect.EVASION, 0.1f)),
			new Def("sandstorm_in_a_bottle", ItemSpriteSheet.MOSSY_CLUMP, 2, m(Effect.EVASION, 0.08f), m(Effect.ACCURACY, 0.05f)),
			new Def("fart_in_a_jar", ItemSpriteSheet.MOSSY_CLUMP, 1, m(Effect.SPEED, 0.05f), m(Effect.EVASION, 0.05f)),
			new Def("tsunami_in_a_bottle", ItemSpriteSheet.MOSSY_CLUMP, 3, m(Effect.EVASION, 0.1f), m(Effect.SPEED, 0.05f)),
			new Def("band_of_regeneration", ItemSpriteSheet.BLOOD_VIAL, 2, m(Effect.MAX_HP, 25f)),
			new Def("charm_of_myths", ItemSpriteSheet.BLOOD_VIAL, 3, m(Effect.MAX_HP, 25f), m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("philosophers_stone", ItemSpriteSheet.BLOOD_VIAL, 2, m(Effect.MAX_HP, 20f)),
			new Def("honey_comb", ItemSpriteSheet.WONDROUS_RESIN, 1, m(Effect.MAX_HP, 15f), m(Effect.DAMAGE_TAKEN, 0.03f)),
			new Def("celestial_shell", ItemSpriteSheet.EXOTIC_CRYSTALS, 4, m(Effect.MAX_HP, 40f), m(Effect.DAMAGE, 0.08f), m(Effect.DAMAGE_TAKEN, 0.08f), m(Effect.SPEED, 0.08f)),
			new Def("celestial_stone", ItemSpriteSheet.EXOTIC_CRYSTALS, 3, m(Effect.MAX_HP, 25f), m(Effect.DAMAGE, 0.06f), m(Effect.DAMAGE_TAKEN, 0.06f)),
			new Def("sun_stone", ItemSpriteSheet.SUNDIAL, 2, m(Effect.MAX_HP, 20f), m(Effect.DAMAGE, 0.06f)),
			new Def("moon_stone", ItemSpriteSheet.SUNDIAL, 2, m(Effect.MAX_HP, 20f), m(Effect.DAMAGE_TAKEN, 0.08f)),
			new Def("frozen_turtle_shell", ItemSpriteSheet.SALT_CUBE, 3, m(Effect.DAMAGE_TAKEN, 0.15f)),
			new Def("worm_scarf", ItemSpriteSheet.PARCHMENT_SCRAP, 3, m(Effect.DAMAGE_TAKEN, 0.17f)),
			new Def("feral_claws", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.ATTACK_SPEED, 0.15f)),
			new Def("fire_gauntlet", ItemSpriteSheet.EYE_OF_NEWT, 3, m(Effect.DAMAGE, 0.1f), m(Effect.ATTACK_SPEED, 0.08f)),
			new Def("mechanical_glove", ItemSpriteSheet.TRAP_MECHANISM, 3, m(Effect.DAMAGE, 0.12f)),
			new Def("avenger_emblem", ItemSpriteSheet.EXOTIC_CRYSTALS, 3, m(Effect.DAMAGE, 0.12f)),
			new Def("destroyer_emblem", ItemSpriteSheet.EXOTIC_CRYSTALS, 4, m(Effect.DAMAGE, 0.15f), m(Effect.ACCURACY, 0.05f)),
			new Def("warrior_emblem", ItemSpriteSheet.EXOTIC_CRYSTALS, 2, m(Effect.DAMAGE, 0.1f)),
			new Def("ranger_emblem", ItemSpriteSheet.EXOTIC_CRYSTALS, 2, m(Effect.DAMAGE, 0.1f), m(Effect.ACCURACY, 0.05f)),
			new Def("sorcerer_emblem", ItemSpriteSheet.EXOTIC_CRYSTALS, 2, m(Effect.DAMAGE, 0.1f)),
			new Def("summoner_emblem", ItemSpriteSheet.EXOTIC_CRYSTALS, 2, m(Effect.DAMAGE, 0.1f)),
			new Def("sniper_scope", ItemSpriteSheet.SPYGLASS, 3, m(Effect.ACCURACY, 0.15f), m(Effect.DAMAGE, 0.05f)),
			new Def("magic_quiver", ItemSpriteSheet.CLOVER, 2, m(Effect.DAMAGE, 0.08f), m(Effect.ATTACK_SPEED, 0.08f)),
			new Def("cobalt_shield", ItemSpriteSheet.SALT_CUBE, 1, m(Effect.KNOCKBACK_IMMUNE, 1f)),
			new Def("obsidian_shield", ItemSpriteSheet.SALT_CUBE, 2, m(Effect.KNOCKBACK_IMMUNE, 1f), m(Effect.DEBUFF_RESIST, 0.15f)),
			new Def("ankh_shield", ItemSpriteSheet.SALT_CUBE, 4, m(Effect.KNOCKBACK_IMMUNE, 1f), m(Effect.DEBUFF_RESIST, 0.25f)),
			new Def("cross_necklace", ItemSpriteSheet.EYE_OF_NEWT, 2, m(Effect.EVASION, 0.05f), m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("panic_necklace", ItemSpriteSheet.EYE_OF_NEWT, 1, m(Effect.SPEED, 0.1f)),
			new Def("brain_of_confusion", ItemSpriteSheet.EYE_OF_NEWT, 3, m(Effect.EVASION, 0.1f), m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("star_veil", ItemSpriteSheet.CLOVER, 2, m(Effect.DAMAGE_TAKEN, 0.05f), m(Effect.DAMAGE, 0.05f)),
			new Def("spore_sac", ItemSpriteSheet.MOSSY_CLUMP, 2, m(Effect.EVASION, 0.06f)),
			new Def("bee_cloak", ItemSpriteSheet.WONDROUS_RESIN, 2, m(Effect.EVASION, 0.06f)),
			new Def("putrid_scent", ItemSpriteSheet.EYE_OF_NEWT, 2, m(Effect.EVASION, 0.08f)),
			new Def("shield_of_cthulhu", ItemSpriteSheet.EYE_OF_NEWT, 2, m(Effect.EVASION, 0.08f), m(Effect.SPEED, 0.08f)),
			new Def("bone_helm", ItemSpriteSheet.RAT_SKULL, 1, m(Effect.ACCURACY, 0.05f)),
			new Def("bone_glove", ItemSpriteSheet.RAT_SKULL, 1, m(Effect.DAMAGE, 0.06f)),
			new Def("lava_charm", ItemSpriteSheet.EYE_OF_NEWT, 2, m(Effect.DAMAGE_TAKEN, 0.08f)),
			new Def("obsidian_rose", ItemSpriteSheet.CLOVER, 1, m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("natures_gift", ItemSpriteSheet.MOSSY_CLUMP, 1, m(Effect.MAX_HP, 10f)),
			new Def("mana_flower", ItemSpriteSheet.CLOVER, 1, m(Effect.MAX_HP, 10f)),
			new Def("lucky_horseshoe", ItemSpriteSheet.CLOVER, 1, m(Effect.EVASION, 0.06f)),
			new Def("blue_horseshoe_balloon", ItemSpriteSheet.WONDROUS_RESIN, 2, m(Effect.MAX_HP, 10f), m(Effect.EVASION, 0.06f), m(Effect.SPEED, 0.05f)),
			new Def("frog_leg", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.SPEED, 0.1f), m(Effect.EVASION, 0.05f)),
			new Def("flipper", ItemSpriteSheet.FERRET_TUFT, 1, m(Effect.SPEED, 0.08f), m(Effect.EVASION, 0.04f)),
			new Def("frog_flipper", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.SPEED, 0.1f), m(Effect.EVASION, 0.05f)),
			new Def("diving_gear", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.SPEED, 0.08f), m(Effect.EVASION, 0.08f)),
			new Def("obsidian_horseshoe", ItemSpriteSheet.SALT_CUBE, 2, m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("neptunes_shell", ItemSpriteSheet.MOSSY_CLUMP, 3, m(Effect.SPEED, 0.1f), m(Effect.EVASION, 0.08f)),
			new Def("moon_charm", ItemSpriteSheet.SUNDIAL, 2, m(Effect.DAMAGE, 0.08f), m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("moon_shell", ItemSpriteSheet.SUNDIAL, 3, m(Effect.DAMAGE, 0.08f), m(Effect.DAMAGE_TAKEN, 0.05f), m(Effect.SPEED, 0.05f)),
			new Def("celestial_magnet", ItemSpriteSheet.EXOTIC_CRYSTALS, 2, m(Effect.ACCURACY, 0.05f)),
			new Def("mana_cloak", ItemSpriteSheet.CLOVER, 2, m(Effect.MAX_HP, 10f)),
			new Def("magic_mirror", ItemSpriteSheet.SPYGLASS, 2, m(Effect.EVASION, 0.05f)),
			new Def("ice_mirror", ItemSpriteSheet.SPYGLASS, 2, m(Effect.EVASION, 0.05f)),
			new Def("sweetheart_necklace", ItemSpriteSheet.EYE_OF_NEWT, 2, m(Effect.EVASION, 0.05f), m(Effect.SPEED, 0.05f)),
			new Def("hive_pack", ItemSpriteSheet.WONDROUS_RESIN, 2, m(Effect.DAMAGE, 0.08f)),
			new Def("tabi", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.EVASION, 0.1f)),
			new Def("black_belt", ItemSpriteSheet.FERRET_TUFT, 2, m(Effect.EVASION, 0.12f)),
			new Def("master_ninja_gear", ItemSpriteSheet.FERRET_TUFT, 4, m(Effect.EVASION, 0.15f), m(Effect.SPEED, 0.1f)),
			new Def("paladins_shield", ItemSpriteSheet.SALT_CUBE, 2, m(Effect.DAMAGE_TAKEN, 0.1f)),
			new Def("frozen_shield", ItemSpriteSheet.SALT_CUBE, 3, m(Effect.DAMAGE_TAKEN, 0.12f), m(Effect.KNOCKBACK_IMMUNE, 1f), m(Effect.DEBUFF_RESIST, 0.1f)),
			new Def("heros_shield", ItemSpriteSheet.SALT_CUBE, 2, m(Effect.DAMAGE_TAKEN, 0.1f)),
			new Def("recon_scope", ItemSpriteSheet.SPYGLASS, 3, m(Effect.ACCURACY, 0.15f), m(Effect.DAMAGE, 0.08f)),
			new Def("rifle_scope", ItemSpriteSheet.SPYGLASS, 2, m(Effect.ACCURACY, 0.1f)),
			new Def("papyrus_scarab", ItemSpriteSheet.EXOTIC_CRYSTALS, 3, m(Effect.DAMAGE, 0.1f), m(Effect.ATTACK_SPEED, 0.08f)),
			new Def("necromantic_scroll", ItemSpriteSheet.EXOTIC_CRYSTALS, 2, m(Effect.DAMAGE, 0.08f)),
			new Def("hercules_beetle", ItemSpriteSheet.EXOTIC_CRYSTALS, 2, m(Effect.DAMAGE, 0.1f)),
			new Def("yoyo_bag", ItemSpriteSheet.TRAP_MECHANISM, 2, m(Effect.DAMAGE, 0.1f), m(Effect.ATTACK_SPEED, 0.1f))
	};

	public static TerrariaAccessory.Def byKey( String key ){
		for (TerrariaAccessory.Def def : ALL){
			if (def.key.equals(key)) return def;
		}
		return null;
	}

	public static TerrariaAccessory randomAccessory(){
		return new TerrariaAccessory(Random.element(ALL));
	}
}