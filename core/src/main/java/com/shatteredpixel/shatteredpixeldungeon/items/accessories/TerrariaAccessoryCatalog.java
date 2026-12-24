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
			new Def("hermes_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 0, 2, m(Effect.SPEED, 0.15f)),
			new Def("flurry_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 1, 1, m(Effect.SPEED, 0.12f)),
			new Def("sailfish_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 2, 1, m(Effect.SPEED, 0.12f)),
			new Def("dunerider_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 3, 1, m(Effect.SPEED, 0.12f)),
			new Def("amphibian_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 4, 2, m(Effect.SPEED, 0.1f), m(Effect.ACCURACY, 0.05f), m(Effect.JUMP, 1f), m(Effect.FALL_RESIST, 0.5f)),
			new Def("frostspark_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 5, 3, m(Effect.SPEED, 0.07f), m(Effect.KNOCKBACK_IMMUNE, 1f), m(Effect.FLIGHT, 2f)),
			new Def("lightning_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 6, 2, m(Effect.SPEED, 0.16f), m(Effect.FLIGHT, 2f)),
			new Def("terraspark_boots", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 7, 4, m(Effect.SPEED, 0.08f), m(Effect.KNOCKBACK_IMMUNE, 1f), m(Effect.FLIGHT, 3f), m(Effect.FIRE_IMMUNE, 1f)),
			new Def("shiny_red_balloon", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 8, 1, m(Effect.MAX_HP, 10f), m(Effect.EVASION, 0.05f), m(Effect.JUMP, 1f)),
			new Def("cloud_in_a_bottle", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 9, 1, m(Effect.EVASION, 0.08f), m(Effect.JUMP, 1f)),
			new Def("blizzard_in_a_bottle", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 10, 2, m(Effect.EVASION, 0.1f), m(Effect.JUMP, 1f)),
			new Def("sandstorm_in_a_bottle", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 11, 2, m(Effect.EVASION, 0.08f), m(Effect.ACCURACY, 0.05f), m(Effect.JUMP, 1f)),
			new Def("fart_in_a_jar", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 12, 1, m(Effect.SPEED, 0.05f), m(Effect.EVASION, 0.05f), m(Effect.JUMP, 1f)),
			new Def("tsunami_in_a_bottle", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 13, 3, m(Effect.EVASION, 0.1f), m(Effect.SPEED, 0.05f), m(Effect.JUMP, 1f)),
			new Def("band_of_regeneration", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 14, 2, m(Effect.REGEN, 1f)),
			new Def("charm_of_myths", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 15, 3, m(Effect.REGEN, 0.5f), m(Effect.POTION_BOOST, 0.3f)),
			new Def("philosophers_stone", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 16, 2, m(Effect.POTION_BOOST, 0.2f)),
			new Def("honey_comb", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 17, 1, m(Effect.ON_DAMAGE_BEES, 2f)),
			new Def("celestial_shell", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 18, 4, m(Effect.REGEN, 0.5f), m(Effect.DAMAGE, 0.08f), m(Effect.DAMAGE_TAKEN, 0.08f), m(Effect.SPEED, 0.08f)),
			new Def("celestial_stone", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 19, 3, m(Effect.REGEN, 0.5f), m(Effect.DAMAGE, 0.06f), m(Effect.DAMAGE_TAKEN, 0.06f)),
			new Def("sun_stone", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 20, 2, m(Effect.REGEN, 0.5f), m(Effect.DAMAGE, 0.06f)),
			new Def("moon_stone", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 21, 2, m(Effect.REGEN, 0.5f), m(Effect.DAMAGE_TAKEN, 0.08f)),
			new Def("frozen_turtle_shell", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 22, 3, m(Effect.LOW_HP_DR, 0.25f)),
			new Def("worm_scarf", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 23, 3, m(Effect.DAMAGE_TAKEN, 0.17f)),
			new Def("feral_claws", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 24, 2, m(Effect.ATTACK_SPEED, 0.12f)),
			new Def("fire_gauntlet", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 25, 3, m(Effect.DAMAGE, 0.1f), m(Effect.ATTACK_SPEED, 0.1f), m(Effect.FIRE_GAUNTLET, 1f), m(Effect.MELEE_KNOCKBACK, 1f)),
			new Def("mechanical_glove", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 26, 3, m(Effect.DAMAGE, 0.12f), m(Effect.ATTACK_SPEED, 0.12f), m(Effect.MELEE_KNOCKBACK, 1f)),
			new Def("avenger_emblem", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 27, 3, m(Effect.DAMAGE, 0.12f)),
			new Def("destroyer_emblem", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 28, 4, m(Effect.DAMAGE, 0.1f), m(Effect.CRIT_CHANCE, 0.08f)),
			new Def("warrior_emblem", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 29, 2, m(Effect.DAMAGE, 0.15f)),
			new Def("ranger_emblem", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 30, 2, m(Effect.DAMAGE, 0.15f)),
			new Def("sorcerer_emblem", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 31, 2, m(Effect.DAMAGE, 0.15f)),
			new Def("summoner_emblem", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 32, 2, m(Effect.SUMMON_DAMAGE, 0.15f)),
			new Def("sniper_scope", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 33, 3, m(Effect.VIEW_RANGE, 0.5f)),
			new Def("magic_quiver", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 34, 2, m(Effect.DAMAGE, 0.1f)),
			new Def("cobalt_shield", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 35, 1, m(Effect.KNOCKBACK_IMMUNE, 1f)),
			new Def("obsidian_shield", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 36, 2, m(Effect.KNOCKBACK_IMMUNE, 1f), m(Effect.DEBUFF_RESIST, 0.15f), m(Effect.FIRE_IMMUNE, 1f)),
			new Def("ankh_shield", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 37, 4, m(Effect.KNOCKBACK_IMMUNE, 1f), m(Effect.DEBUFF_IMMUNE, 1f), m(Effect.FIRE_IMMUNE, 1f)),
			new Def("cross_necklace", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 38, 2, m(Effect.ON_DAMAGE_INVULN, 1f)),
			new Def("panic_necklace", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 39, 1, m(Effect.ON_DAMAGE_SPEED, 0.3f)),
			new Def("brain_of_confusion", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 40, 3, m(Effect.ON_DAMAGE_CONFUSE, 0.25f)),
			new Def("star_veil", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 41, 2, m(Effect.ON_DAMAGE_INVULN, 1f)),
			new Def("spore_sac", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 42, 2, m(Effect.SPORE_SAC, 1f)),
			new Def("bee_cloak", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 43, 2, m(Effect.ON_DAMAGE_BEES, 3f)),
			new Def("putrid_scent", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 44, 2, m(Effect.DAMAGE, 0.05f), m(Effect.CRIT_CHANCE, 0.05f)),
			new Def("shield_of_cthulhu", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 45, 2, m(Effect.DASH, 1f)),
			new Def("bone_helm", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 46, 1, m(Effect.BONE_HELM, 1f)),
			new Def("bone_glove", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 47, 1, m(Effect.BONE_GLOVE, 1f)),
			new Def("lava_charm", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 48, 2, m(Effect.FIRE_IMMUNE, 1f)),
			new Def("obsidian_rose", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 49, 1, m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("natures_gift", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 50, 1, m(Effect.WAND_RECHARGE, 0.2f)),
			new Def("mana_flower", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 51, 1, m(Effect.SPELL_DAMAGE, 0.1f)),
			new Def("lucky_horseshoe", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 52, 1, m(Effect.EVASION, 0.06f), m(Effect.FALL_IMMUNE, 1f)),
			new Def("blue_horseshoe_balloon", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 53, 2, m(Effect.MAX_HP, 10f), m(Effect.EVASION, 0.06f), m(Effect.SPEED, 0.05f), m(Effect.JUMP, 1f), m(Effect.FALL_IMMUNE, 1f)),
			new Def("frog_leg", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 54, 2, m(Effect.SPEED, 0.1f), m(Effect.EVASION, 0.05f), m(Effect.JUMP, 1f), m(Effect.FALL_RESIST, 0.5f)),
			new Def("flipper", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 55, 1, m(Effect.SPEED, 0.08f), m(Effect.EVASION, 0.04f)),
			new Def("frog_flipper", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 56, 2, m(Effect.SPEED, 0.1f), m(Effect.EVASION, 0.05f), m(Effect.JUMP, 1f), m(Effect.FALL_RESIST, 0.5f)),
			new Def("diving_gear", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 57, 2, m(Effect.SPEED, 0.08f), m(Effect.EVASION, 0.08f)),
			new Def("obsidian_horseshoe", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 58, 2, m(Effect.FIRE_IMMUNE, 1f), m(Effect.FALL_IMMUNE, 1f)),
			new Def("neptunes_shell", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 59, 3, m(Effect.SPEED, 0.1f), m(Effect.EVASION, 0.08f)),
			new Def("moon_charm", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 60, 2, m(Effect.DAMAGE, 0.08f), m(Effect.DAMAGE_TAKEN, 0.05f)),
			new Def("moon_shell", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 61, 3, m(Effect.DAMAGE, 0.08f), m(Effect.DAMAGE_TAKEN, 0.05f), m(Effect.SPEED, 0.05f)),
			new Def("celestial_magnet", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 62, 2, m(Effect.WAND_RECHARGE, 0.15f)),
			new Def("mana_cloak", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 63, 2, m(Effect.SPELL_DAMAGE, 0.15f)),
			new Def("magic_mirror", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 64, 2, m(Effect.MIRROR, 1f)),
			new Def("ice_mirror", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 65, 2, m(Effect.MIRROR, 1f)),
			new Def("sweetheart_necklace", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 66, 2, m(Effect.ON_DAMAGE_SPEED, 0.3f), m(Effect.ON_DAMAGE_BEES, 1f)),
			new Def("hive_pack", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 67, 2, m(Effect.BEE_BOOST, 0.5f)),
			new Def("tabi", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 68, 2, m(Effect.EVASION, 0.1f)),
			new Def("black_belt", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 69, 2, m(Effect.EVASION, 0.12f)),
			new Def("master_ninja_gear", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 70, 4, m(Effect.EVASION, 0.15f), m(Effect.SPEED, 0.1f)),
			new Def("paladins_shield", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 71, 2, m(Effect.DAMAGE_TAKEN, 0.25f)),
			new Def("frozen_shield", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 72, 3, m(Effect.LOW_HP_DR, 0.25f), m(Effect.KNOCKBACK_IMMUNE, 1f)),
			new Def("heros_shield", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 73, 2, m(Effect.DAMAGE_TAKEN, 0.25f)),
			new Def("recon_scope", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 74, 3, m(Effect.VIEW_RANGE, 0.35f)),
			new Def("rifle_scope", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 75, 2, m(Effect.VIEW_RANGE, 0.25f)),
			new Def("papyrus_scarab", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 76, 3, m(Effect.SUMMON_DAMAGE, 0.1f), m(Effect.SUMMON_COUNT, 1f), m(Effect.SUMMON_KNOCKBACK, 1f)),
			new Def("necromantic_scroll", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 77, 2, m(Effect.SUMMON_DAMAGE, 0.1f), m(Effect.SUMMON_COUNT, 1f)),
			new Def("hercules_beetle", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 78, 2, m(Effect.SUMMON_DAMAGE, 0.15f), m(Effect.SUMMON_KNOCKBACK, 1f)),
			new Def("yoyo_bag", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 79, 2, m(Effect.DAMAGE, 0.1f), m(Effect.ATTACK_SPEED, 0.1f)),
			new Def("soaring_insignia", ItemSpriteSheet.TERRARIA_ACCESSORY_START + 80, 4, m(Effect.FLIGHT_TIME, 3f), m(Effect.SPEED, 0.075f))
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
