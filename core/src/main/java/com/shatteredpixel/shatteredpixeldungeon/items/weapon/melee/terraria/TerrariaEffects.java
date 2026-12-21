
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.PointF;

/** Shared Terraria-style impact, explosion and flight-particle effects. */
public final class TerrariaEffects {

	private TerrariaEffects(){}

	public static void hit(Char target, boolean magic){
		if (target == null || target.pos < 0 || target.sprite == null || Dungeon.level == null){
			return;
		}
		if (magic){
			CellEmitter.get(target.pos).burst(PurpleParticle.BURST, 3);
			CellEmitter.get(target.pos).burst(SparkParticle.STATIC, 2);
		} else {
			CellEmitter.get(target.pos).burst(SparkParticle.FACTORY, 3);
			CellEmitter.get(target.pos).burst(BlastParticle.FACTORY, 1);
		}
	}

	public static void explosion(int cell, boolean magic, int damage){
		if (Dungeon.level == null || cell < 0 || !Dungeon.level.insideMap(cell)){
			return;
		}
		CellEmitter.get(cell).burst(BlastParticle.FACTORY, 8);
		CellEmitter.get(cell).burst(FlameParticle.FACTORY, 5);
		if (magic){
			CellEmitter.get(cell).burst(PurpleParticle.BURST, 5);
		} else {
			CellEmitter.get(cell).burst(SparkParticle.FACTORY, 6);
		}
		if (Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null){
			new Flare(magic ? 6 : 5, magic ? 32f : 24f)
					.color(magic ? 0xB388FF : 0xFFCC66, true)
					.show(Dungeon.hero.sprite.parent, DungeonTilemap.tileCenterToWorld(cell), 0.3f);
		}
		PixelScene.shake(damage >= 40 ? 2f : 1f, 0.2f);
	}

	public static void trail(PointF pos, boolean magic){
		if (pos == null || Dungeon.level == null) return;
		int cell = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
		if (!Dungeon.level.insideMap(cell)) return;
		if (magic){
			CellEmitter.get(cell).burst(PurpleParticle.MISSILE, 1);
		} else {
			CellEmitter.get(cell).burst(SparkParticle.STATIC, 1);
		}
	}
}