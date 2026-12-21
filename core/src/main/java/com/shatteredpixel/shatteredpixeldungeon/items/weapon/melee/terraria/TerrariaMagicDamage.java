package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** Source marker so Char.damage treats a Terraria magic weapon's projectile as magical damage. */
public class TerrariaMagicDamage {
	public final String weaponKey;
	public final Char attacker;

	public TerrariaMagicDamage(){
		this(null, null);
	}

	public TerrariaMagicDamage(String weaponKey){
		this(weaponKey, null);
	}

	public TerrariaMagicDamage(String weaponKey, Char attacker){
		this.weaponKey = weaponKey;
		this.attacker = attacker;
	}
}
