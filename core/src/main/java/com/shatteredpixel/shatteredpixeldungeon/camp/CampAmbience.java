package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;

/** 营地环境音：白天鸟鸣、夜晚虫鸣、雨声、风声，篝火偶尔噼啪。 */
public final class CampAmbience {

	private static String current = null;
	private static float crackle = 2f;
	private static final java.util.Random rng = new java.util.Random();

	private CampAmbience() {}

	public static void start() {
		current = null;
		crackle = 2f;
		update();
	}

	public static void stop() {
		current = null;
		Music.INSTANCE.stop();
	}

	public static void update() {
		String want = choose();
		if (!want.equals(current)) {
			current = want;
			Music.INSTANCE.play(want, true);
			Music.INSTANCE.volume(0.55f);
		}

		crackle -= Game.elapsed;
		if (crackle <= 0) {
			Sample.INSTANCE.play(Assets.Ambient.CRACKLE, 0.28f, 0.9f + rng.nextFloat() * 0.2f);
			crackle = 2.5f + rng.nextFloat() * 4.5f;
		}
	}

	private static String choose() {
		if (CampWeather.isStorm()) {
			return Assets.Ambient.RAIN_HEAVY;
		}
		if (CampWeather.isRain()) {
			return Assets.Ambient.RAIN_LIGHT;
		}
		if (CampWeather.isSnow() || CampWeather.isFog()) {
			return Assets.Ambient.WIND;
		}
		if (WorldTime.phase() == WorldTime.Phase.NIGHT
				|| WorldTime.phase() == WorldTime.Phase.DUSK) {
			return Assets.Ambient.CRICKETS;
		}
		return Assets.Ambient.BIRDS;
	}
}
