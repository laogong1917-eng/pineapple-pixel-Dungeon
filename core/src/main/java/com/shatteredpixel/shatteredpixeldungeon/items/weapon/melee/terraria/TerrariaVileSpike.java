
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** Tiled crystal shaft + head for Crystal Vile Shard. */
public class TerrariaVileSpike extends Group {

	private static final float LIFE = 0.38f;
	private final Image[] parts;
	private float life = LIFE;

	public TerrariaVileSpike(PointF start, PointF end, String shaft, String head){
		float dx = end.x - start.x, dy = end.y - start.y;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		float angle = (float)Math.toDegrees(Math.atan2(dy, dx));
		int count = Math.max(1, (int)Math.ceil(len / 14f));
		parts = new Image[count + 1];
		for (int i = 0; i < count; i++){
			float t = count == 1 ? 1f : i / (float)(count - 1);
			float px = start.x + dx * t, py = start.y + dy * t;
			Image seg = new Image(shaft);
			seg.origin.set(seg.width / 2f, seg.height / 2f);
			seg.scale.set(0.62f, 0.62f);
			seg.x = px - seg.width * seg.scale.x / 2f;
			seg.y = py - seg.height * seg.scale.y / 2f;
			//source shaft/head art points upward
			seg.angle = angle + 90f;
			add(seg);
			parts[i] = seg;
		}
		Image tip = new Image(head);
		tip.origin.set(tip.width / 2f, tip.height / 2f);
		tip.scale.set(0.7f, 0.7f);
		tip.x = end.x - tip.width / 2f;
		tip.y = end.y - tip.height / 2f;
		tip.angle = angle + 90f;
		add(tip);
		parts[count] = tip;
	}

	@Override
	public void update(){
		super.update();
		life -= Game.elapsed;
		float p = Math.max(0f, Math.min(1f, life / LIFE));
		for (Image img : parts){
			if (img != null) img.alpha(p);
		}
		if (life <= 0f) killAndErase();
	}
}