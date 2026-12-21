
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.MovieClip;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

/** Magnet Sphere: a bouncy orb that fires beams at nearby enemies. */
public class TerrariaMagnetSphere extends MovieClip {

	private final TerrariaProjectileUser weapon;
	private final Char owner;
	private final int damage;
	private final PointF pos = new PointF();
	private final PointF vel = new PointF();
	private int bounces = 8;
	private float life = 8f;
	private float beamClock;

	public TerrariaMagnetSphere(String asset, TerrariaProjectileUser weapon, Char owner, int damage, PointF target){
		super(asset);
		int[] animation = TerrariaCastProjectileSprites.animation(asset);
		if (animation != null && animation[0] > 1){
			RectF[] frames = new RectF[animation[0]];
			for (int i = 0; i < frames.length; i++){
				frames[i] = new RectF(i / (float)animation[0], 0, (i + 1) / (float)animation[0], 1);
			}
			play(new MovieClip.Animation(animation[1], true).frames(frames));
			frame(frames[0]);
		}
		this.weapon = weapon;
		this.owner = owner;
		this.damage = damage;
		pos.set(owner.sprite.center());
		float dx = target.x - pos.x, dy = target.y - pos.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len > 0.01f) vel.set(dx / len * 180f, dy / len * 180f);
		origin.set(width / 2f, height / 2f);
		scale.set(0.6f, 0.6f);
	}

	@Override
	public void update(){
		super.update();
		if (life <= 0f) {
			killAndErase();
			return;
		}
		life -= Game.elapsed;
		beamClock -= Game.elapsed;
		float nx = pos.x + vel.x * Game.elapsed;
		float ny = pos.y + vel.y * Game.elapsed;
		if (wallAt(nx, pos.y)){
			vel.x = -vel.x;
			bounces--;
		}
		if (wallAt(pos.x, ny)){
			vel.y = -vel.y;
			bounces--;
		}
		if (bounces < 0){
			killAndErase();
			return;
		}
		pos.x += vel.x * Game.elapsed;
		pos.y += vel.y * Game.elapsed;
		if (beamClock <= 0f){
			beamClock = 0.5f;
			fireBeam();
		}
		x = pos.x - width / 2f;
		y = pos.y - height / 2f;
		alpha(Math.min(1f, life));
	}

	private void fireBeam(){
		Char target = null;
		float best = Float.MAX_VALUE;
		int cell = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
		if (!Dungeon.level.insideMap(cell)) return;
		for (Char ch : Actor.chars()){
			if (ch == owner || ch == null || !ch.isAlive() || ch.sprite == null || ch.alignment == owner.alignment) continue;
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			PointF c = ch.sprite.center();
			float dx = c.x - pos.x, dy = c.y - pos.y;
			float d = dx*dx + dy*dy;
			if (d < best && new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(cell, ch.pos,
					com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_SOLID).collisionPos == ch.pos){
				best = d;
				target = ch;
			}
		}
		if (target != null){
			GameScene.effect(new TerrariaBeam(pos, target.sprite.center(), 0xFF58D8FF));
			TerrariaProjectiles.scheduleHit(weapon, owner, target, damage);
		}
	}

	private boolean wallAt(float px, float py){
		int cell = DungeonTilemap.worldToTile(px, py, Dungeon.level.width());
		return !Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell];
	}
}