package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;

/** 深水层：在标准地牢水面上叠一层深色，浅水保持原色。 */
public class CampDeepWater extends Group {

	public CampDeepWater() {
		super();
		for (int y = 0; y < CampLevel.H; y++) {
			for (int x = 0; x < CampLevel.W; x++) {
				int cell = y * CampLevel.W + x;
				if (!CampLevel.isDeepWater(cell)) continue;
				int depth = CampLevel.waterDepth(cell);
				int color = depth >= 2 ? 0x66101C28 : 0x441A3038;
				ColorBlock b = new ColorBlock(16, 16, color);
				b.x = x * 16;
				b.y = y * 16;
				add(b);
			}
		}
	}
}
