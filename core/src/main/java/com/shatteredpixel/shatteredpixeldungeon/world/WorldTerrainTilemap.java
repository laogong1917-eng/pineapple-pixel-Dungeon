package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;

/**
 * 开放世界的地形绘制：直接使用轻量的 6 格世界图集，
 * 只按地形与装饰查表，不套用地牢的抬墙/水岸拼接。
 */
public class WorldTerrainTilemap extends DungeonTerrainTilemap {

	public WorldTerrainTilemap() {
		super();
	}

	@Override
	protected int getTileVisual(int pos, int tile, boolean flat) {
		if (Dungeon.level instanceof WorldWindowLevel) {
			return ((WorldWindowLevel) Dungeon.level).visualAt(pos);
		}
		return 0;
	}
}
