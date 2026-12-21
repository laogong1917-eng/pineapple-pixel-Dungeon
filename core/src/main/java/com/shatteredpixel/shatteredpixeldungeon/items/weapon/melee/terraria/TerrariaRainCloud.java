
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.MovieClip;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

/** Nimbus Rod / Crimson Rod stationary rain cloud. */
public class TerrariaRainCloud extends MovieClip {

	private final TerrariaProjectileUser weapon;
	private final Char owner;
	private final int damage;
	private final PointF pos = new PointF();
	private final PointF targetPos = new PointF();

	private float time;
	private float rainClock;
	private float life = 30f;
	private boolean raining;
	private boolean finished;

	public TerrariaRainCloud(String asset, TerrariaProjectileUser weapon, Char owner, int damage, PointF target){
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
		targetPos.set(target);
		pos.set(owner.sprite.center());
		origin.set(width / 2f, height / 2f);
	}

	@Override
	public void update(){
		super.update();
		if (finished) return;
		time += Game.elapsed;
		if (!raining){
			float dx = targetPos.x - pos.x, dy = targetPos.y - pos.y;
			float len = (float)Math.sqrt(dx*dx + dy*dy);
			if (len <= 14f || time > 2f){
				raining = true;
				pos.set(targetPos);
				rainClock = 0f;
			} else {
				float nx = pos.x + dx / len * 260f * Game.elapsed;
				float ny = pos.y + dy / len * 260f * Game.elapsed;
				if (wallAt(nx, ny)){
					raining = true;
					rainClock = 0f;
				} else {
					pos.x = nx;
					pos.y = ny;
				}
			}
		} else {
			life -= Game.elapsed;
			rainClock += Game.elapsed;
			if (rainClock >= 0.15f){
				rainClock = 0f;
				rain();
			}
			if (life <= 0f){
				finished = true;
				killAndErase();
				return;
			}
		}
		x = pos.x - width / 2f;
		y = pos.y - height / 2f;
		alpha(raining && life < 1f ? Math.max(0f, life) : 1f);
	}

	private void rain(){
		int cell = DungeonTilemap.worldToTile(pos.x, pos.y, Dungeon.level.width());
		if (!Dungeon.level.insideMap(cell)) return;
		int hits = 0;
		for (Char ch : Actor.chars()){
			if (ch == owner || !ch.isAlive() || ch.sprite == null || ch.alignment == owner.alignment) continue;
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			PointF cc = ch.sprite.center();
			if (cc.y <= pos.y - 4f) continue;
			if (Math.abs(cc.x - pos.x) > 24f) continue;
			if (new Ballistica(cell, ch.pos, Ballistica.STOP_SOLID).collisionPos != ch.pos) continue;
			TerrariaProjectiles.scheduleHit(weapon, owner, ch, damage);
			if (++hits >= 5) break;
		}
	}

	private boolean wallAt(float px, float py){
		int c = DungeonTilemap.worldToTile(px, py, Dungeon.level.width());
		return !Dungeon.level.insideMap(c) || Dungeon.level.solid[c];
	}
}