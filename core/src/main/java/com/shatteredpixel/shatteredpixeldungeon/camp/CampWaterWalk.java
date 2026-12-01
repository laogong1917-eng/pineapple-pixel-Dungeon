package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

/** WA WaterWalk 轻量版：踩水水环 + 脚踝水位线 + 泡沫圈。 */
public class CampWaterWalk extends Group {

	private int lastCell = -1;
	private float cooldown = 0;
	private ColorBlock line;
	private Image foam;

	@Override
	public void update() {
		super.update();
		cooldown -= Game.elapsed;
		if (Dungeon.hero == null || Dungeon.hero.sprite == null) return;
		int cell = Dungeon.hero.pos;
		boolean inWater = CampLevel.isShallowWater(cell);

		if (!inWater) {
			if (line != null) { line.killAndErase(); line = null; }
			if (foam != null) { foam.killAndErase(); foam = null; }
			lastCell = cell;
			return;
		}

		if (line == null) {
			line = new ColorBlock(1, 8, 0xE023424A);
			foam = new Image(Effects.get(Effects.Type.RIPPLE));
			foam.tint(0xD8F0E8);
			foam.alpha(0.55f);
			Dungeon.hero.sprite.parent.add(line);
			Dungeon.hero.sprite.parent.add(foam);
		}

		float bob = (float) Math.sin(Game.elapsed * 7.5f);
		line.size(Dungeon.hero.sprite.width() - 2, 8);
		line.x = Dungeon.hero.sprite.x + 2;
		line.y = Dungeon.hero.sprite.y + Dungeon.hero.sprite.height() - 8 + bob;

		foam.origin.set(foam.width() / 2f, foam.height() / 2f);
		foam.scale.set(0.45f);
		foam.x = Dungeon.hero.sprite.center().x - foam.width() * 0.225f;
		foam.y = Dungeon.hero.sprite.y + Dungeon.hero.sprite.height() - 8 + bob;

		if (cell != lastCell) {
			lastCell = cell;
			if (cooldown > 0) return;
			cooldown = 0.18f;
			Ring r = new Ring();
			r.reset(Dungeon.hero.sprite.center().x, Dungeon.hero.sprite.center().y, 0.45f, 0.7f);
			add(r);
		}
	}

	private static class Ring extends Image {
		private float life, max, start, end;
		Ring() { super(Effects.get(Effects.Type.RIPPLE)); }
		void reset(float x, float y, float start, float end) {
			revive(); this.x = x; this.y = y;
			origin.set(width()/2f, height()/2f);
			this.start = start; this.end = end;
			max = life = 0.45f;
			scale.set(start); alpha(0.55f); tint(0xB8E8E0);
		}
		@Override public void update() {
			super.update();
			life -= Game.elapsed;
			if (life <= 0) { kill(); return; }
			float p = 1 - life / max;
			scale.set(start + (end - start) * p);
			alpha(0.55f * (1 - p));
		}
	}
}
