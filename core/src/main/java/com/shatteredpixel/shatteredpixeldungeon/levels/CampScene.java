/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;

/**
 * 营地整张场景图：地形、森林、帐篷、篝火、汽车、木箱等都画在一张图里，
 * 每格对应 16x16 的贴图，整层作为 customTiles 画在地面之上、角色之下。
 */
public class CampScene extends CustomTilemap {

	{
		texture = Assets.Environment.CAMP_GROUND;
	}

	@Override
	public Tilemap create() {
		setRect(0, 0, CampLevel.W, CampLevel.H);
		Tilemap v = super.create();
		int[] data = new int[CampLevel.W * CampLevel.H];
		for (int i = 0; i < data.length; i++) {
			data[i] = i;
		}
		v.map(data, CampLevel.W);
		return v;
	}
}
