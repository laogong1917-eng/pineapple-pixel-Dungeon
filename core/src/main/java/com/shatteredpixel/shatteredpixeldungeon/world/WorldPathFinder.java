package com.shatteredpixel.shatteredpixeldungeon.world;

import com.watabou.utils.PathFinder;

import java.util.ArrayList;\nimport java.util.HashMap;\nimport java.util.PriorityQueue;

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

	/** 本地调用点门面：内部转世界坐标走一遍，再映射回本地下标。 */
	public static PathFinder.Path findLocal(WorldWindowLevel level, int from, int to, boolean[] passable) {
		ArrayList<int[]> world = findWorld(level,
				level.worldXOf(from), level.worldYOf(from),
				level.worldXOf(to), level.worldYOf(to), passable);
		if (world == null) return null;
		PathFinder.Path out = new PathFinder.Path();
		for (int[] p : world) {
			int local = level.localOf(p[0], p[1]);
			if (local >= 0) out.add(local);
		}
		return out;
	}

	public static int getStepLocal(WorldWindowLevel level, int from, int to, boolean[] passable) {
		int[] w = firstStepWorld(level,
				level.worldXOf(from), level.worldYOf(from),
				level.worldXOf(to), level.worldYOf(to), passable);
		return w == null ? -1 : level.localOf(w[0], w[1]);
	}
	public static int getStepBackLocal(WorldWindowLevel level, int from, int to,
	                                    int radius, boolean[] passable, boolean canApproach) {
		int f = level.localOf(level.worldXOf(from), level.worldYOf(from));
		int t = level.localOf(level.worldXOf(to), level.worldYOf(to));
		if (f < 0 || t < 0) return -1;
		int step = PathFinder.getStepBack(f, t, radius, passable, canApproach);
		return step < 0 ? -1 : step;
	}
	/** 世界坐标距离场：目标在窗口内才计算；窗口外先返回 false。 */
	public static boolean buildDistanceMapWorld(WorldWindowLevel level, int targetWx, int targetWy,
	                                            boolean[] passable, int maxDist) {
		int to = level.localOf(targetWx, targetWy);
		if (to < 0) {
			PathFinder.clearDistance();
			return false;
		}
		com.shatteredpixel.shatteredpixeldungeon.world.WorldPathFinder.buildDistanceMapLocal(com.shatteredpixel.shatteredpixeldungeon.Dungeon.level, to, passable, maxDist);
		return true;
	}

	public static int distanceAtWorld(WorldWindowLevel level, int wx, int wy) {
		int local = level.localOf(wx, wy);
		if (local < 0) return Integer.MAX_VALUE;
		return PathFinder.distance[local];
	}
	public static void buildDistanceMapLocal(com.shatteredpixel.shatteredpixeldungeon.levels.Level level,
	                                         int cell, boolean[] passable, int maxDist) {
		if (level instanceof WorldWindowLevel) {
			WorldWindowLevel wl = (WorldWindowLevel) level;
			buildDistanceMapWorld(wl, wl.worldXOf(cell), wl.worldYOf(cell), passable, maxDist);
		} else {
			com.shatteredpixel.shatteredpixeldungeon.world.WorldPathFinder.buildDistanceMapLocal(com.shatteredpixel.shatteredpixeldungeon.Dungeon.level, cell, passable, maxDist);
		}
	}
	public static void buildDistanceMapLocal(com.shatteredpixel.shatteredpixeldungeon.levels.Level level,
	                                         int cell, boolean[] passable) {
		buildDistanceMapLocal(level, cell, passable, Integer.MAX_VALUE);
	}
	/** 跨窗口 A*：碰撞用 passableAtWorld，区块生成由 WorldGenerator 按需提供。 */
	public static ArrayList<int[]> findWorldAStar(WorldWindowLevel level,
	                                              int sx, int sy, int tx, int ty) {
		if (Math.abs(sx - tx) + Math.abs(sy - ty) > 96) return null;
		PriorityQueue<long[]> open = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
		HashMap<Long, Integer> g = new HashMap<>();
		HashMap<Long, Long> from = new HashMap<>();
		long start = key(sx, sy), goal = key(tx, ty);
		open.add(new long[]{ h(sx, sy, tx, ty), start });
		g.put(start, 0);
		int[] dx = {-1, 1, 0, 0, -1, 1, -1, 1};
		int[] dy = {0, 0, -1, 1, -1, -1, 1, 1};
		int expanded = 0;
		while (!open.isEmpty() && expanded++ < 4096) {
			long cur = open.poll()[1];
			if (cur == goal) return reconstruct(level, from, start, goal);
			int cx = (int) (cur >> 32), cy = (int) (long) cur;
			int cg = g.get(cur);
			for (int i = 0; i < 8; i++) {
				int nx = cx + dx[i], ny = cy + dy[i];
				if (!level.passableAtWorld(nx, ny)) continue;
				long nk = key(nx, ny);
				int cost = cg + (i >= 4 ? 14 : 10);
				Integer old = g.get(nk);
				if (old != null && old <= cost) continue;
				g.put(nk, cost);
				from.put(nk, cur);
				open.add(new long[]{ cost + h(nx, ny, tx, ty), nk });
			}
		}
		return null;
	}

	private static ArrayList<int[]> reconstruct(WorldWindowLevel level, HashMap<Long, Long> from, long start, long goal) {
		ArrayList<int[]> rev = new ArrayList<>();
		long cur = goal;
		int guard = 0;
		while (cur != start && guard++ < 4096) {
			int wx = (int) (cur >> 32), wy = (int) (long) cur;
			rev.add(new int[]{ wx, wy });
			Long p = from.get(cur);
			if (p == null) break;
			cur = p;
		}
		ArrayList<int[]> out = new ArrayList<>(rev.size());
		for (int i = rev.size() - 1; i >= 0; i--) out.add(rev.get(i));
		return out;
	}

	private static long key(int x, int y) {
		return ((long) x << 32) | (y & 0xffffffffL);
	}

	private static long h(int x, int y, int tx, int ty) {
		int ax = Math.abs(x - tx), ay = Math.abs(y - ty);
		return 10L * Math.max(ax, ay) + 4L * Math.min(ax, ay);
	}
}