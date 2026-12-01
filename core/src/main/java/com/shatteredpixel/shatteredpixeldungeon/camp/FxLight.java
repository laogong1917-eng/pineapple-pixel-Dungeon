package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.watabou.noosa.Game;

/** 轻量 2D 光照：加法 glow + 闪烁曲线（参考 WA FxLight 的行为，不依赖 WA 的 scene/light layer）。 */
public class FxLight extends CampGlow {

	public static final int STEADY = 0, BREATH = 1, HEARTH = 2, TORCH = 3;

	private final float baseAlpha;
	private final int profile;
	private float phase = (float) (Math.random() * 6.28);

	public FxLight(int color, float alpha, int profile) {
		super();
		this.baseAlpha = alpha;
		this.profile = profile;
		tint(color);
		alpha(alpha);
		origin.set(width() / 2f, height() / 2f);
	}

	@Override
	public void update() {
		super.update();
		float t = Game.elapsed + phase;
		float f = 1f;
		switch (profile) {
			case BREATH:
				f = 0.92f + 0.08f * (float) Math.sin(t * 1.1f);
				break;
			case HEARTH:
				f = 0.86f + 0.08f * (float) Math.sin(t * 5.3f)
						+ 0.04f * (float) Math.sin(t * 8.7f + 1.7f)
						+ 0.02f * (float) Math.sin(t * 17.1f + 0.8f);
				break;
			case TORCH:
				f = 0.82f + 0.12f * (float) Math.sin(t * 7.2f)
						+ 0.05f * (float) Math.sin(t * 12.3f + 0.4f);
				break;
		}
		f = Math.max(0.55f, Math.min(1.15f, f));
		alpha(baseAlpha * f);
	}
}
