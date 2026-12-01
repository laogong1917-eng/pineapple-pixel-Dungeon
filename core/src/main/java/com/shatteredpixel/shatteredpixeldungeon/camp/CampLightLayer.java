package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;
import com.watabou.noosa.Group;

/** 营地轻量光照层：篝火、谷仓窗、帐篷灯。 */
public class CampLightLayer extends Group {

	public CampLightLayer() {
		super();

		FxLight fire = new FxLight(0xFFB060, 0.28f, FxLight.HEARTH);
		fire.scale.set(0.9f);
		fire.x = (15 + CampLevel.OX) * 16 + 8 - fire.width() * fire.scale.x / 2f;
		fire.y = (11 + CampLevel.OY) * 16 + 8 - fire.height() * fire.scale.y / 2f;
		add(fire);

		FxLight barn = new FxLight(0xFFC880, 0.16f, FxLight.BREATH);
		barn.scale.set(0.5f);
		barn.x = (40 + CampLevel.OX) * 16 - barn.width() * barn.scale.x / 2f;
		barn.y = (8 + CampLevel.OY) * 16 - barn.height() * barn.scale.y / 2f;
		add(barn);

		FxLight tent = new FxLight(0xFFD090, 0.10f, FxLight.TORCH);
		tent.scale.set(0.38f);
		tent.x = (16 + CampLevel.OX) * 16 - tent.width() * tent.scale.x / 2f;
		tent.y = (18 + CampLevel.OY) * 16 - tent.height() * tent.scale.y / 2f;
		add(tent);
	}
}
