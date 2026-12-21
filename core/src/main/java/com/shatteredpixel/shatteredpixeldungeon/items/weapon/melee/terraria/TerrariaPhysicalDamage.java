package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** Marker for Terraria ranged projectile damage. Deliberately not in AntiMagic.RESISTS. */
public class TerrariaPhysicalDamage {
	public final String weaponKey;
	public final Char attacker;

	public TerrariaPhysicalDamage(){
		this(null, null);
	}

	public TerrariaPhysicalDamage(String weaponKey){
		this(weaponKey, null);
	}

	public TerrariaPhysicalDamage(String weaponKey, Char attacker){
		this.weaponKey = weaponKey;
		this.attacker = attacker;
	}
}
