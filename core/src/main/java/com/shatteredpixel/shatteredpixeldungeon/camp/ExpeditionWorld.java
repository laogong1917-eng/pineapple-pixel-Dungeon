package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.tiles.ExpeditionSurface;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.util.Arrays;

/** 在区域地图外围加一圈开阔荒野，让单张地图更像连续大世界。 */
public final class ExpeditionWorld {

	private static final int MARGIN = 26;

	private ExpeditionWorld() {}

	public static void expand(Level level) {
		int entry = level.entrance();
		int oldW = level.width();
		int oldH = level.height();
		int newW = oldW + MARGIN * 2;
		int newH = oldH + MARGIN * 2;

		int[] oldMap = level.map.clone();
		boolean[] oldPass = level.passable.clone();
		boolean[] oldLos = level.losBlocking.clone();
		boolean[] oldFlame = level.flamable.clone();
		boolean[] oldSecret = level.secret.clone();
		boolean[] oldSolid = level.solid.clone();
		boolean[] oldAvoid = level.avoid.clone();
		boolean[] oldWater = level.water.clone();
		boolean[] oldPit = level.pit.clone();
		boolean[] oldOpen = level.openSpace.clone();
		boolean[] oldDisc = level.discoverable == null ? new boolean[oldW * oldH] : level.discoverable.clone();

		level.setSize(newW, newH);
		//旧地图的气体/火焰 Blob 数组长度与扩展后的地图不一致，直接清空
		level.blobs.clear();

		// 外围是无墙荒野，不是地牢石墙
		Arrays.fill(level.map, Terrain.HIGH_GRASS);
		level.discoverable = new boolean[level.length()];
		Arrays.fill(level.discoverable, true);
		for (int i = 0; i < level.length(); i++) {
			level.passable[i] = true;
			level.solid[i] = false;
			level.openSpace[i] = true;
			level.flamable[i] = true;
			level.losBlocking[i] = false;
			level.water[i] = false;
			level.pit[i] = false;
			level.avoid[i] = false;
		}

		for (int y = 0; y < oldH; y++) {
			for (int x = 0; x < oldW; x++) {
				int from = y * oldW + x;
				int to = (y + MARGIN) * newW + (x + MARGIN);
				level.map[to] = oldMap[from];
				level.passable[to] = oldPass[from];
				level.losBlocking[to] = oldLos[from];
				level.flamable[to] = oldFlame[from];
				level.secret[to] = oldSecret[from];
				level.solid[to] = oldSolid[from];
				level.avoid[to] = oldAvoid[from];
				level.water[to] = oldWater[from];
				level.pit[to] = oldPit[from];
				level.openSpace[to] = oldOpen[from];
				level.discoverable[to] = oldDisc[from];
			}
		}

		int offset = MARGIN + MARGIN * newW;
		level.entrance = entry + offset;
		level.exit += offset;
		for (LevelTransition t : level.transitions) {
			t.centerCell += offset;
			t.set(t.left + MARGIN, t.top + MARGIN, t.right + MARGIN, t.bottom + MARGIN);
		}

		for (Mob mob : level.mobs) {
			mob.pos += offset;
		}

		SparseArray<Heap> heaps = new SparseArray<>();
		for (int key : level.heaps.keyArray()) {
			Heap heap = level.heaps.get(key);
			heap.pos += offset;
			heaps.put(heap.pos, heap);
		}
		level.heaps = heaps;

		SparseArray<Plant> plants = new SparseArray<>();
		for (int key : level.plants.keyArray()) {
			plants.put(key + offset, level.plants.get(key));
		}
		level.plants = plants;

		SparseArray<Trap> traps = new SparseArray<>();
		for (int key : level.traps.keyArray()) {
			traps.put(key + offset, level.traps.get(key));
		}
		level.traps = traps;

		decorate(level, oldW, oldH, newW, newH, MARGIN);

		level.color1 = 0x3d5629;
		level.color2 = 0x718b45;
		level.viewDistance = 16;
	}

	private static void decorate(Level level, int oldW, int oldH, int newW, int newH, int margin) {
		int entry = level.entrance();

		// 野草地、灌木和土斑，打散规整感
		for (int i = 0; i < 55; i++) {
			int cx = Random.IntRange(2, newW - 3);
			int cy = Random.IntRange(2, newH - 3);
			if (insideOld(cx, cy, oldW, oldH, margin)) continue;
			if (level.distance(entry, cy * newW + cx) < 7) continue;
			int r = Random.IntRange(1, 3);
			for (int y = cy - r; y <= cy + r; y++) {
				for (int x = cx - r; x <= cx + r; x++) {
					if (x < 1 || y < 1 || x >= newW - 1 || y >= newH - 1) continue;
					if ((x-cx)*(x-cx) + (y-cy)*(y-cy) > r*r) continue;
					if (insideOld(x, y, oldW, oldH, margin)) continue;
					int cell = y * newW + x;
					if (cell == entry) continue;
					if (Random.Int(3) == 0) {
						set(level, cell, Terrain.EMPTY);
					} else {
						set(level, cell, Terrain.HIGH_GRASS);
					}
				}
			}
		}

		// 小水塘
		for (int i = 0; i < 4; i++) {
			int cx = Random.IntRange(5, newW - 6);
			int cy = Random.IntRange(5, newH - 6);
			if (insideOld(cx, cy, oldW, oldH, margin)) continue;
			int r = Random.IntRange(2, 4);
			for (int y = cy - r; y <= cy + r; y++) {
				for (int x = cx - r; x <= cx + r; x++) {
					if (x < 1 || y < 1 || x >= newW - 1 || y >= newH - 1) continue;
					if ((x-cx)*(x-cx) + (y-cy)*(y-cy) > r*r) continue;
					if (insideOld(x, y, oldW, oldH, margin)) continue;
					set(level, y * newW + x, Terrain.WATER);
				}
			}
		}

		// 荒野废墟：破损石墙 + 室内地面 + 偶尔的物资
		int placed = 0;
		for (int attempt = 0; attempt < 80 && placed < 10; attempt++) {
			int w = Random.IntRange(5, 10);
			int h = Random.IntRange(4, 8);
			int x = Random.IntRange(2, newW - w - 3);
			int y = Random.IntRange(2, newH - h - 3);
			if (overlapsOld(x, y, w, h, oldW, oldH, margin)) continue;
			if (insideOld(x + w / 2, y + h / 2, oldW, oldH, margin)) continue;
			if (level.distance(entry, (y + h / 2) * newW + (x + w / 2)) < 12) continue;

			boolean roofed = Random.Int(2) == 0;
			for (int yy = y; yy < y + h; yy++) {
				for (int xx = x; xx < x + w; xx++) {
					boolean edge = xx == x || yy == y || xx == x + w - 1 || yy == y + h - 1;
					if (edge) {
						// 破损处留缺口，不要一个全新的方盒子
						if (Random.Int(5) != 0) {
							set(level, yy * newW + xx, Terrain.WALL);
						}
					} else {
						set(level, yy * newW + xx, roofed ? ExpeditionSurface.ROOF : Terrain.EMPTY);
					}
				}
			}

			// 门洞
			int doorSide = Random.Int(4);
			int doorX = x + Random.IntRange(1, w - 2);
			int doorY = y + Random.IntRange(1, h - 2);
			if (doorSide == 0) doorY = y;
			else if (doorSide == 1) doorY = y + h - 1;
			else if (doorSide == 2) doorX = x;
			else doorX = x + w - 1;
			set(level, doorY * newW + doorX, Terrain.DOOR);

			if (Random.Int(2) == 0) {
				Item item = Generator.random();
				if (item != null) {
					int lootCell = roofed ? doorY * newW + doorX : (y + h / 2) * newW + (x + w / 2);
					level.drop(item, lootCell);
				}
			}
			placed++;
		}

		placeLandmark(level, oldW, oldH, newW, newH, margin);
	}

	private static void placeLandmark(Level level, int oldW, int oldH, int newW, int newH, int margin) {
		int entry = level.entrance();
		for (int attempt = 0; attempt < 50; attempt++) {
			int w = 14, h = 10;
			int x = Random.IntRange(3, newW - w - 4);
			int y = Random.IntRange(3, newH - h - 4);
			if (overlapsOld(x, y, w, h, oldW, oldH, margin)) continue;
			int cx = (x + w / 2);
			int cy = (y + h / 2);
			if (level.distance(entry, cy * newW + cx) < 18) continue;

			for (int yy = y; yy < y + h; yy++) {
				for (int xx = x; xx < x + w; xx++) {
					boolean edge = xx == x || yy == y || xx == x + w - 1 || yy == y + h - 1;
					set(level, yy * newW + xx, edge ? Terrain.WALL : ExpeditionSurface.ROOF);
				}
			}

			int doorY = y + h - 1;
			int doorX = x + w / 2;
			set(level, doorY * newW + doorX, Terrain.DOOR);
			drawRoad(level, entry, doorY * newW + doorX);

			if (Random.Int(2) == 0) {
				Item item = Generator.random();
				if (item != null) level.drop(item, doorY * newW + doorX);
			}
			return;
		}
	}

	public static void connectRoads(Level level) {
		if (level == null) return;
		drawRoad(level, level.entrance, level.exit);
	}

	private static void drawRoad(Level level, int from, int to) {
		int w = level.width();
		int x0 = from % w, y0 = from / w;
		int x1 = to % w, y1 = to / w;
		int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
		if (steps <= 0) return;
		for (int i = 0; i <= steps; i++) {
			float t = i / (float) steps;
			int x = Math.round(x0 + (x1 - x0) * t);
			int y = Math.round(y0 + (y1 - y0) * t);
			int sway = (int) Math.round(Math.sin(i / 5.5f) * 1.5f);
			for (int oy = -1; oy <= 1; oy++) {
				for (int ox = -1; ox <= 1; ox++) {
					int xx = x + ox + sway;
					int yy = y + oy;
					if (xx < 2 || yy < 2 || xx >= level.width() - 2 || yy >= level.height() - 2) continue;
					int cell = yy * w + xx;
					int t0 = level.map[cell];
					if (t0 == Terrain.GRASS || t0 == Terrain.HIGH_GRASS
							|| t0 == Terrain.EMPTY || t0 == Terrain.EMPTY_SP) {
						set(level, cell, Terrain.EMPTY);
					}
				}
			}
		}
	}

	private static boolean insideOld(int x, int y, int oldW, int oldH, int margin) {
		return x >= margin && x < margin + oldW && y >= margin && y < margin + oldH;
	}

	private static boolean overlapsOld(int x, int y, int w, int h, int oldW, int oldH, int margin) {
		return x < margin + oldW && x + w > margin && y < margin + oldH && y + h > margin;
	}

	private static void set(Level level, int cell, int terrain) {
		if (cell < 0 || cell >= level.length()) return;
		level.map[cell] = terrain;
		boolean roof = terrain == ExpeditionSurface.ROOF;
		boolean passable = !roof && (terrain == Terrain.GRASS || terrain == Terrain.EMPTY
				|| terrain == Terrain.HIGH_GRASS || terrain == Terrain.DOOR
				|| terrain == Terrain.OPEN_DOOR);
		boolean wall = roof || terrain == Terrain.WALL || terrain == Terrain.WALL_DECO;
		level.passable[cell] = passable;
		level.solid[cell] = wall;
		level.openSpace[cell] = !wall;
		level.losBlocking[cell] = wall;
		level.flamable[cell] = terrain != Terrain.WATER;
		level.water[cell] = terrain == Terrain.WATER;
		level.pit[cell] = false;
		level.avoid[cell] = false;
	}
}
