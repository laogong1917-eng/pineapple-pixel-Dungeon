package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;

/**
 * 开放世界的运行层：Level 仍然是一张固定大小的窗口，但窗口会随着
 * 英雄靠近边缘而整体平移。平移是一次纯粹的坐标重标号：
 * 地形、怪物、物品、迷雾和英雄本地格坐标一起偏移，
 * 渲染线程再把地图、精灵和相机同时平移同样的像素，
 * 所以画面上不会出现换页或传送。
 */
public class WorldWindowLevel extends Level {

	public static final int W = 192, H = 192;
	//靠近边缘多少格开始平移（镜头拉近后，这个距离必须大于屏幕能看到的半径）
	public static final int MARGIN = 56;
	//每次平移多少格
	public static final int SHIFT = 64;

	private long seed;
	private WorldGenerator generator;
	private ChunkCache cache;
	private int[] decor;

	//窗口左上角对应的世界坐标
	private int worldX, worldY;
	//渲染层使用的原点：只有视觉平移提交后才更新，避免逻辑先移、相机后移造成瞬移
	private int visualWorldX, visualWorldY;

	//正在平移时不要重入
	private boolean rebasing = false;
	public final WorldVisited worldSeen = new WorldVisited();

	private static long worldKey(int wx, int wy) {
		return ((long) wx << 32) | (wy & 0xffffffffL);
	}

	public WorldWindowLevel(long seed) {
		init(seed);
	}

	//存档反序列化需要无参构造；真正的 seed 从 bundle 里恢复
	public WorldWindowLevel() {
		init(0L);
	}

	private void init(long seed) {
		this.seed = seed;
		this.generator = new WorldGenerator(seed);
		this.cache = new ChunkCache(generator, 64);
		this.decor = new int[W * H];
		viewDistance = 20;
	}

	@Override
	protected boolean build() {
		setSize(W, H);
		worldX = -W / 2;
		worldY = -H / 2;
		visualWorldX = worldX;
		visualWorldY = worldY;
		fillWindow();
		buildFlagMaps();

		int spawn = findSpawn();
		carveSpawn(spawn);
		buildFlagMaps();

		if (Dungeon.hero != null) Dungeon.hero.viewDistance = 20;
		entrance = spawn;
		exit = spawn;
		transitions.add(new LevelTransition(this, spawn, LevelTransition.Type.REGULAR_ENTRANCE));
		return true;
	}

	private void fillWindow() {
		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				int i = y * W + x;
				int wx = worldX + x, wy = worldY + y;
				int t;
				if (x == 0 || y == 0 || x == W - 1 || y == H - 1) {
					t = Terrain.WALL;
				} else {
					t = generator.terrainAt(wx, wy);
				}
				map[i] = t;
				decor[i] = t == Terrain.GRASS ? decorFor(wx, wy) : -1;
			}
		}
	}

	//和 WorldGenerator.decorAt 同一套哈希，但只算草地的装饰
	private int decorFor(int wx, int wy) {
		long h = WorldNoise.mix(seed ^ 0x5EED5EEDL
				^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
		int r = (int) (h & 0xFF);
		return r < 34 ? 4 : r < 42 ? 5 : -1;
	}

	private int findSpawn() {
		int cx = W / 2, cy = H / 2;
		int best = cy * W + cx;
		double bestScore = Double.MAX_VALUE;
		for (int y = 6; y < H - 6; y++) {
			for (int x = 6; x < W - 6; x++) {
				int c = y * W + x;
				if (map[c] != Terrain.GRASS) {
					continue;
				}
				double d = (x - cx) * (x - cx) + (y - cy) * (y - cy);
				//优先出生在离水边不远、能第一眼看到岸线的地方
				boolean nearWater = false;
				for (int dy = -5; dy <= 5 && !nearWater; dy++) {
					for (int dx = -5; dx <= 5; dx++) {
						int t = map[(y + dy) * W + (x + dx)];
						if (t == Terrain.WATER || t == Terrain.DEEP_WATER) {
							nearWater = true;
							break;
						}
					}
				}
				double score = d - (nearWater ? 2600 : 0);
				if (score < bestScore) {
					bestScore = score;
					best = c;
				}
			}
		}
		return best;
	}

	private void carveSpawn(int cell) {
		int cx = cell % W, cy = cell / W;
		boolean dry = map[cell] != Terrain.WATER && map[cell] != Terrain.DEEP_WATER;
		for (int y = cy - 2; y <= cy + 2; y++) {
			for (int x = cx - 2; x <= cx + 2; x++) {
				if (x <= 0 || y <= 0 || x >= W - 1 || y >= H - 1) continue;
				int c = y * W + x;
				if (!dry || map[c] == Terrain.WALL) {
					map[c] = Terrain.GRASS;
					decor[c] = -1;
				}
			}
		}
	}

	/** 调试/渲染用：当前窗口某格在世界里的位置。 */
	public int worldX() {
		return worldX;
	}

	/** 本地 cell 下标 → 世界坐标。 */
	public int worldXOf(int cell) {
		return worldX + Math.floorMod(cell, W);
	}

	public int worldYOf(int cell) {
		return worldY + Math.floorDiv(cell, W);
	}

	/** 世界坐标 → 本地下标；不在当前窗口时返回 -1。 */
	public int localOf(int wx, int wy) {
		int lx = wx - worldX, ly = wy - worldY;
		if (lx < 0 || ly < 0 || lx >= W || ly >= H) return -1;
		return ly * W + lx;
	}

	public boolean containsWorld(int wx, int wy) {
		return localOf(wx, wy) >= 0;
	}

	/** 世界坐标碰撞查询：窗口内用实时数组，窗口外用生成器判定。 */
	public boolean passableAtWorld(int wx, int wy) {
		int local = localOf(wx, wy);
		if (local >= 0) return passable[local];
		int t = terrainAtCached(wx, wy);
		return (Terrain.flags[t] & Terrain.PASSABLE) != 0;
	}

	public boolean solidAtWorld(int wx, int wy) {
		int local = localOf(wx, wy);
		if (local >= 0) return solid[local];
		int t = terrainAtCached(wx, wy);
		return (Terrain.flags[t] & Terrain.SOLID) != 0;
	}

	public boolean losBlockingAtWorld(int wx, int wy) {
		int local = localOf(wx, wy);
		if (local >= 0) return losBlocking[local];
		int t = terrainAtCached(wx, wy);
		return (Terrain.flags[t] & Terrain.LOS_BLOCKING) != 0;
	}

	public int visualWorldX() {
		return visualWorldX;
	}

	public int visualWorldY() {
		return visualWorldY;
	}

	/** 在渲染线程把相机/精灵平移提交后调用，让视口层和逻辑原点重新对齐。 */
	public void syncVisualOrigin() {
		visualWorldX = worldX;
		visualWorldY = worldY;
	}

	public int worldY() {
		return worldY;
	}

	public int worldXAt(int cell) {
		return worldX + cell % W;
	}

	public int worldYAt(int cell) {
		return worldY + cell / W;
	}

	/** 图集里的视觉编号：0 草、1 水、2 沙、3 石墙、4 树、5 花。 */
	public int visualAt(int pos) {
		if (pos < 0 || pos >= map.length) return 3;
		//窗口最外圈只是运行时挡板，画成水面，不要露出灰色石墙
		int x = pos % W, y = pos / W;
		if (x == 0 || y == 0 || x == W - 1 || y == H - 1) return 1;
		switch (map[pos]) {
			case Terrain.WATER:
			case Terrain.DEEP_WATER:
				return 1;
			case Terrain.WALL:
			case Terrain.WALL_DECO:
			case Terrain.CHASM:
				return 3;
			case Terrain.EMPTY:
			case Terrain.EMPTY_SP:
			case Terrain.EMPTY_DECO:
				return 2;
			case Terrain.GRASS:
			case Terrain.HIGH_GRASS:
			case Terrain.FURROWED_GRASS:
				return decor[pos] >= 0 ? decor[pos] : 0;
			default:
				return 0;
		}
	}

	@Override
	protected void createMobs() {
		int center = (H / 2) * W + W / 2;
		for (int i = 0; i < 10; i++) {
			int c = Random.Int(length());
			if (!passable[c] || water[c] || c == entrance) continue;
			if (Math.abs(c % W - center % W) + Math.abs(c / W - center / W) > 48) continue;
			Rat r = new Rat();
			r.pos = c;
			mobs.add(r);
		}
	}

	@Override
	protected void createItems() {
		int center = (H / 2) * W + W / 2;
		for (int i = 0; i < 10; i++) {
			int c = Random.Int(length());
			if (!passable[c] || water[c] || c == entrance) continue;
			if (Math.abs(c % W - center % W) + Math.abs(c / W - center / W) > 36) continue;
			if (heaps.get(c) != null) continue;
			Heap h = new Heap();
			h.pos = c;
			h.drop(i % 3 == 0 ? new PotionOfHealing() : new Gold(Random.Int(5, 20)));
			heaps.put(c, h);
		}
	}

	/**
	 * 每次英雄行动后调用。靠近窗口边缘时整体平移窗口。
	 * 只在英雄行动线程里调用，避免和渲染线程抢地图数组。
	 */
	public void afterHeroAction() {
		if (rebasing || com.watabou.noosa.Game.switchingScene() || Dungeon.hero == null || Dungeon.level != this) return;
		clampHero();
		int hx = Dungeon.hero.pos % W;
		int hy = Dungeon.hero.pos / W;
		int dx = hx < MARGIN ? -SHIFT : hx >= W - MARGIN ? SHIFT : 0;
		int dy = hy < MARGIN ? -SHIFT : hy >= H - MARGIN ? SHIFT : 0;
		if (dx == 0 && dy == 0) {
			computeWorldFov(false);
			return;
		}
		rebasing = true;
		try {
			rebase(dx, dy);
		} catch (Throwable t) {
			com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.reportException(t);
			clampHero();
		} finally {
			rebasing = false;
		}
	}

	//任何情况下英雄都不允许落在窗口外圈或越界，否则视野扫描会让 Actor 线程崩溃
	private void clampHero() {
		int p = Dungeon.hero.pos;
		if (p < W + 1 || p >= length() - W - 1) {
			Dungeon.hero.pos = (H / 2) * W + W / 2;
		}
	}

	/** 自己算 20 格圆形 FOV，并记录 visited；FogOfWar 只负责画。 */
	public void computeWorldFov(boolean full) {
		java.util.Arrays.fill(heroFOV, false);
		if (Dungeon.hero == null) return;
		Dungeon.hero.viewDistance = 20;
		int hx = Dungeon.hero.pos % W, hy = Dungeon.hero.pos / W;
		int r2 = 20 * 20;
		for (int y = Math.max(1, hy - 20); y <= Math.min(H - 2, hy + 20); y++) {
			for (int x = Math.max(1, hx - 20); x <= Math.min(W - 2, hx + 20); x++) {
				int dx = x - hx, dy = y - hy;
				if (dx * dx + dy * dy > r2) continue;
				if (!lineOfSight(hx, hy, x, y)) continue;
				int c = y * W + x;
				heroFOV[c] = true;
				visited[c] = true;
				worldSeen.mark(worldX + x, worldY + y);
			}
		}
		GameScene.markWorldFogDirty(full);
	}

	/** 世界坐标 Bresenham 视线：途中碰到 LOS_BLOCKING 格就不可见。 */
	private boolean lineOfSight(int x0, int y0, int x1, int y1) {
		int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
		int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
		int err = dx - dy;
		int x = x0, y = y0;
		while (x != x1 || y != y1) {
			int e2 = 2 * err;
			if (e2 > -dy) { err -= dy; x += sx; }
			if (e2 < dx) { err += dx; y += sy; }
			if (x == x1 && y == y1) return true;
			if (losBlockingAtWorld(worldX + x, worldY + y)) return false;
		}
		return true;
	}

	private void rebase(int dx, int dy) {		worldX += dx;
		worldY += dy;
		fillWindow();
		buildFlagMaps();

		//旧窗口的 (x,y) 在新窗口里是 (x-dx, y-dy)
		int shift = -dx - dy * W;

		shiftInto(visited, dx, dy);
		shiftInto(mapped, dx, dy);
		shiftInto(heroFOV, dx, dy);
		for (int yy = 0; yy < H; yy++) {
			for (int xx = 0; xx < W; xx++) {
				if (worldSeen.contains(worldX + xx, worldY + yy)) visited[yy * W + xx] = true;
			}
		}
		if (discoverable != null) shiftInto(discoverable, dx, dy);

		Hero liveHero = Dungeon.hero;
		liveHero.shiftWorldCell(shift);
		clampHero();
		shiftAction(liveHero.curAction, shift);
		shiftAction(liveHero.lastAction, shift);

		ArrayList<Mob> escaped = new ArrayList<>();
		for (Mob m : new ArrayList<>(mobs)) {
			m.shiftWorldCell(shift);
			m.refreshWorldTarget();
			if (m.pos < 0 || m.pos >= length()
					|| m.pos % W <= 0 || m.pos % W >= W - 1
					|| m.pos / W <= 0 || m.pos / W >= H - 1) {
				mobs.remove(m);
				escaped.add(m);
			}
		}

		SparseArray<Heap> moved = new SparseArray<>();
		for (Heap h : heaps.valueList()) {
			int nx = h.pos % W - dx, ny = h.pos / W - dy;
			if (nx > 0 && ny > 0 && nx < W - 1 && ny < H - 1) {
				h.pos += shift;
				moved.put(h.pos, h);
			}
		}
		heaps = moved;

		//窗口外的火、烟、陷阱和临时目标没有稳定的世界坐标，直接清掉
		blobs.clear();
		plants.clear();
		traps.clear();

		entrance = (H / 2) * W + W / 2;
		exit = entrance;
		//世界没有楼梯；只保留一个跟着窗口中心走的入口标记，存档/读档位置才不会漂
		transitions.clear();
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

		computeWorldFov(true);

		GameScene.worldRebase(this, dx, dy, escaped);
	}

	private void shiftAction(HeroAction action, int shift) {
		if (action == null) return;
		if (action instanceof HeroAction.Interact || action instanceof HeroAction.Attack) return;
		action.dst += shift;
	}

	//原地平移：雾纹理持有这些数组的引用，换新数组会让它画到旧数据上
	private void shiftInto(boolean[] cells, int dx, int dy) {
		boolean[] copy = cells.clone();
		java.util.Arrays.fill(cells, false);
		for (int y = 0; y < H; y++) {
			int ny = y - dy;
			if (ny < 0 || ny >= H) continue;
			for (int x = 0; x < W; x++) {
				int nx = x - dx;
				if (nx < 0 || nx >= W) continue;
				cells[ny * W + nx] = copy[y * W + x];
			}
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.CHUNK_TILES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public Group addVisuals() {
		return super.addVisuals();
	}

	private static final String WORLD_X = "worldX";
	private static final String WORLD_Y = "worldY";
	private static final String WORLD_SEED = "worldSeed";
	private static final String ENTRANCE = "entranceCell";
	private static final String WORLD_SEEN = "worldSeen";
	private static final String WORLD_VISITED = "worldVisitedChunks";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(WORLD_SEED, seed);
		bundle.put(WORLD_X, worldX);
		bundle.put(WORLD_Y, worldY);
		bundle.put(ENTRANCE, entrance);
		bundle.put(WORLD_VISITED, worldSeen.serialize());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		init(bundle.getLong(WORLD_SEED));
		worldX = bundle.getInt(WORLD_X);
		worldY = bundle.getInt(WORLD_Y);
		visualWorldX = worldX;
		visualWorldY = worldY;
		if (bundle.contains(ENTRANCE)) entrance = bundle.getInt(ENTRANCE);
		if (bundle.contains(WORLD_SEEN)) {
			worldSeen.load(bundle.getLongArray(WORLD_SEEN));
		}
		rebuildDecor();
	}

	private void rebuildDecor() {
		int w = width(), h = height();
		if (decor == null || decor.length != w * h) {
			decor = new int[w * h];
		}
		int n = Math.min(w * h, map.length);
		for (int i = 0; i < n; i++) {
			decor[i] = map[i] == Terrain.GRASS
					? decorFor(worldX + i % w, worldY + i / w) : -1;
		}
	}
	private int terrainAtCached(int wx, int wy) {
		Chunk c = cache.get(Math.floorDiv(wx, Chunk.SIZE), Math.floorDiv(wy, Chunk.SIZE));
		return c.get(Math.floorMod(wx, Chunk.SIZE), Math.floorMod(wy, Chunk.SIZE));
	}
}