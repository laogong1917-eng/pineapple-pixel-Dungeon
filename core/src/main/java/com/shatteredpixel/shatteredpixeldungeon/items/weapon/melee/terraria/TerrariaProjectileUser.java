
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** Common contract for Terraria weapons that can spawn projectile/effect shots. */
public interface TerrariaProjectileUser {
	void projectileHit(Char attacker, Char target, int damage);
	String weaponKey();
}
