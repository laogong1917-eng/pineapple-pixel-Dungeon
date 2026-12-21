
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria;

import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** Last Prism's six colored beams fan out and converge into one rainbow beam. */
public class TerrariaPrismBeam extends Group {

	public static final String ASSET = "sprites/terraria_cast_projectiles/prism_beam.png";

	private static final int BEAMS = 6;
	private static final float DURATION = 0.9f;
	private static final float FADE = 0.15f;
	public static final float SPREAD = 56f;

	private final Image[] beams = new Image[BEAMS];
	private final Image core;
	private final PointF start;
	private final PointF end;
	private final Runnable onConverged;

	private float time;
	private boolean converged;

	public static String beamAsset(int i){
		return "sprites/terraria_cast_projectiles/prism_beam_" + i + ".png";
	}

	public static void preload(){
		try {
			TextureCache.get(ASSET);
			for (int i = 0; i < BEAMS; i++){
				TextureCache.get(beamAsset(i));
			}
		} catch (Exception ignored){}
	}

	public TerrariaPrismBeam(PointF start, PointF end, Runnable onConverged){
		this.start = start;
		this.end = end;
		this.onConverged = onConverged;
		for (int i = 0; i < BEAMS; i++){
			Image beam = new Image(beamAsset(i));
			beam.origin.set(0, beam.height / 2f);
			add(beam);
			beams[i] = beam;
		}
		core = new Image(ASSET);
		core.origin.set(0, core.height / 2f);
		add(core);
	}

	@Override
	public void update(){
		super.update();
		time += Game.elapsed;
		float p = Math.min(1f, time / DURATION);
		float fade = time <= DURATION ? 1f : Math.max(0f, 1f - (time - DURATION) / FADE);

		float dx = end.x - start.x;
		float dy = end.y - start.y;
		float baseLen = (float)Math.sqrt(dx*dx + dy*dy);
		float angle = (float)Math.toDegrees(Math.atan2(dy, dx));
		float perpX = baseLen > 0.01f ? -dy / baseLen : 0f;
		float perpY = baseLen > 0.01f ? dx / baseLen : 1f;
		float spread = (1f - p) * SPREAD;

		for (int i = 0; i < BEAMS; i++){
			Image beam = beams[i];
			float offset = (i - (BEAMS - 1) / 2f) / ((BEAMS - 1) / 2f) * spread;
			float ex = end.x + perpX * offset;
			float ey = end.y + perpY * offset;
			float bx = ex - start.x;
			float by = ey - start.y;
			float blen = (float)Math.sqrt(bx*bx + by*by);
			beam.x = start.x;
			beam.y = start.y - beam.height / 2f;
			beam.angle = (float)Math.toDegrees(Math.atan2(by, bx));
			beam.scale.x = blen / beam.width;
			beam.scale.y = 0.65f + 0.4f * p;
			beam.alpha((0.45f + 0.55f * p) * fade);
		}

		core.x = start.x;
		core.y = start.y - core.height / 2f;
		core.angle = angle;
		core.scale.x = baseLen / core.width;
		core.scale.y = 0.85f + 0.25f * p;
		core.alpha(Math.max(0f, (p - 0.35f) / 0.65f) * fade);

		if (!converged && time >= DURATION){
			converged = true;
			if (onConverged != null){
				onConverged.run();
			}
		}
		if (time >= DURATION + FADE){
			killAndErase();
		}
	}
}