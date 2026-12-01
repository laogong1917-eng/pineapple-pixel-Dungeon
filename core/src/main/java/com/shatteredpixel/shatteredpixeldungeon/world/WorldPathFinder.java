package com.shatteredpixel.shatteredpixeldungeon.world;

import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/**
 * 世界坐标寻路门面：调用方用世界坐标，内部映射到当前窗口的 PathFinder，
 * 结果再转回世界坐标。窗口外的目标返回 null。
 */
public final class WorldPathFinder {

	private WorldPathFinder() {}

	/** 返回从 from 到 to 的世界坐标路径（每个元素 {wx, wy}，不含起点）。 */
	public static ArrayList<int[]> findWorld(WorldWindowLevel level,
	                                         int fromWx, int fromWy,
	                                         int toWx, int toWy,
	                                         boolean[] passable) {
		int from = level.localOf(fromWx, fromWy);
		int to = level.localOf(toWx, toWy);
		if (from < 0 || to < 0) return null;

		PathFinder.Path local = PathFinder.find(from, to, passable);
		if (local == null) return null;

		ArrayList<int[]> out = new ArrayList<>(local.size());
		for (int cell : local) {
			out.add(new int[]{ level.worldXOf(cell), level.worldYOf(cell) });
		}
		return out;
	}

	/** 只取第一步的世界坐标；不可达返回 null。 */
	public static int[] firstStepWorld(WorldWindowLevel level,
	                                   int fromWx, int fromWy,
	                                   int toWx, int toWy,
	                                   boolean[] passable) {
		ArrayList<int[]> path = findWorld(level, fromWx, fromWy, toWx, toWy, passable);
		return path == null || path.isEmpty() ? null : path.get(0);
	}
}
