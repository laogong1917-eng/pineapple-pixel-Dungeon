package com.shatteredpixel.shatteredpixeldungeon.world;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Scene;
import com.watabou.noosa.TextureFilm;

/** 世界坐标渲染测试场景；不是正式入口。 */
public class WorldRenderScene extends Scene {

	private ChunkTilemap map;
	private WorldCamera camera = new WorldCamera();
	private int dx, dy;
	private float step;

	@Override
	public void create() {
		super.create();
		Camera.reset();
		Camera.main.zoom(1f);
		map = new ChunkTilemap(com.shatteredpixel.shatteredpixeldungeon.Dungeon.seed);
		map.scale.set(2f);
		map.x = Game.width / 2f - (ChunkTilemap.VIEW_W * 16f);
		map.y = Game.height / 2f - (ChunkTilemap.VIEW_H * 16f);
		add(map);

		Image hero = new Image(Assets.Sprites.WARRIOR);
		hero.frame(new TextureFilm(Assets.Sprites.WARRIOR, 16, 16).get(0));
		hero.scale.set(2f);
		hero.x = Game.width / 2f - 16;
		hero.y = Game.height / 2f - 32;
		add(hero);

		BitmapText hud = new BitmapText(PixelScene.pixelFont);
		hud.text("WORLD (" + camera.tileX() + "," + camera.tileY() + ")");
		hud.x = 8; hud.y = 8;
		add(hud);

		addArrow(0, Game.height * 0.3f, 80, Game.height * 0.4f, -1, 0);
		addArrow(Game.width - 80, Game.height * 0.3f, 80, Game.height * 0.4f, 1, 0);
		addArrow(Game.width * 0.3f, 0, Game.width * 0.4f, 80, 0, -1);
		addArrow(Game.width * 0.3f, Game.height - 80, Game.width * 0.4f, 80, 0, 1);
		map.updateWorld(camera.tileX(), camera.tileY());
	}

	private void addArrow(float x, float y, float w, float h, final int ax, final int ay) {
		PointerArea a = new PointerArea(x, y, w, h) {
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
		if ((dx != 0 || dy != 0) && step >= 0.12f) {
			step = 0;
			camera.centerOn(camera.worldX + dx, camera.worldY + dy);
			map.updateWorld(camera.tileX(), camera.tileY());
		}
	}
}
