package com.shatteredpixel.shatteredpixeldungeon.world;

import com.watabou.noosa.Game;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Scene;

/** 可走的区块世界：玩家居中、相机缩放、碰撞、HUD。 */
public class WorldChunkScene extends Scene {

	private ChunkView view;
	private WorldGenerator gen;
	private ColorBlock player;
	private BitmapText hud;
	private int px, py;
	private int dx, dy;
	private float step;

	@Override
	public void create() {
		super.create();
		Camera.reset();
		Camera.main.zoom(1f);

		gen = new WorldGenerator(com.shatteredpixel.shatteredpixeldungeon.Dungeon.seed);
		view = new ChunkView(com.shatteredpixel.shatteredpixeldungeon.Dungeon.seed);
		float s = Math.max(Game.width / (ChunkView.VIEW_W * 16f),
				Game.height / (ChunkView.VIEW_H * 16f));
		view.scale.set(s);
		view.x = (Game.width - ChunkView.VIEW_W * 16f * s) / 2f;
		view.y = (Game.height - ChunkView.VIEW_H * 16f * s) / 2f;
		add(view);

		String tex = Assets.Sprites.WARRIOR;
		HeroClass hc = GamesInProgress.selectedClass;
		if (hc == HeroClass.MAGE) tex = Assets.Sprites.MAGE;
		else if (hc == HeroClass.ROGUE) tex = Assets.Sprites.ROGUE;
		else if (hc == HeroClass.HUNTRESS) tex = Assets.Sprites.HUNTRESS;
		else if (hc == HeroClass.DUELIST) tex = Assets.Sprites.DUELIST;
		MovieClip hero = new MovieClip(tex);
		TextureFilm film = new TextureFilm(tex, 16, 16);
		MovieClip.Animation anim = new MovieClip.Animation(8, true);
		anim.frames(film, new Integer[]{0,1,2,3});
		hero.play(anim);
		hero.scale.set(2f);
		hero.x = Game.width / 2f - 16;
		hero.y = Game.height / 2f - 32;
		add(hero);
		hud = new BitmapText(PixelScene.pixelFont);
		hud.text("HP 20/20   (" + px + ", " + py + ")");
		hud.x = 12;
		hud.y = 12;
		add(hud);

		addArrow(0, Game.height * 0.3f, 100, Game.height * 0.4f, -1, 0);
		addArrow(Game.width - 100, Game.height * 0.3f, 100, Game.height * 0.4f, 1, 0);
		addArrow(Game.width * 0.3f, 0, Game.width * 0.4f, 90, 0, -1);
		addArrow(Game.width * 0.3f, Game.height - 90, Game.width * 0.4f, 90, 0, 1);
	}

	private void addArrow(float x, float y, float w, float h, final int ax, final int ay) {
		ColorBlock c = new ColorBlock(w, h, 0x44ffffff);
		c.x = x;
		c.y = y;
		add(c);
		PointerArea a = new PointerArea(c) {
			@Override protected void onPointerDown(com.watabou.input.PointerEvent e) { dx = ax; dy = ay; }
			@Override protected void onPointerUp(com.watabou.input.PointerEvent e) { dx = 0; dy = 0; }
		};
		a.blockLevel = PointerArea.NEVER_BLOCK;
		add(a);
	}

	@Override
	public void update() {
		super.update();
		step += Game.elapsed;
		if ((dx != 0 || dy != 0) && step >= 0.14f) {
			step = 0;
			int nx = px + dx, ny = py + dy;
			int t = gen.terrainAt(nx, ny);
			if (t != Terrain.WALL && t != Terrain.WATER) {
				px = nx;
				py = ny;
				view.setCenter(px, py);
				hud.text("HP 20/20   (" + px + ", " + py + ")");
			}
		}
	}
}
