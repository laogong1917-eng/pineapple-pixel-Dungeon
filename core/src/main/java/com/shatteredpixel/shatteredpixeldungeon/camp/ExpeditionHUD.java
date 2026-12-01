package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;

/** 出击地图左下角的撤离方向提示。 */
public class ExpeditionHUD extends Group {

	private static final String[] DIRS = {"东", "东北", "北", "西北", "西", "西南", "南", "东南"};

	private final RenderedTextBlock text;
	private final ColorBlock bg;
	private float timer = 0;

	public ExpeditionHUD() {
		super();
		camera = PixelScene.uiCamera;

		bg = new ColorBlock(1, 1, 0xB0101010);
		add(bg);

		text = PixelScene.renderTextBlock(7);
		text.hardlight(0xFFE8C878);
		add(text);

		updateText();
	}

	@Override
	public void update() {
		super.update();
		timer += Game.elapsed;
		if (timer >= 0.25f) {
			timer = 0;
			updateText();
		}
	}

	private void updateText() {
		LevelTransition exit = Dungeon.level == null ? null
				: Dungeon.level.getTransition(LevelTransition.Type.REGULAR_EXIT);
		String msg;
		if (exit == null || Dungeon.hero == null) {
			msg = "撤离点：未知";
		} else {
			int w = Dungeon.level.width();
			int dx = exit.cell() % w - Dungeon.hero.pos % w;
			int dy = exit.cell() / w - Dungeon.hero.pos / w;
			int dist = Math.max(Math.abs(dx), Math.abs(dy));
			int dir = (int) Math.round(Math.atan2(-dy, dx) / (Math.PI / 4));
			dir = (dir + 8) % 8;
			msg = "撤离点：" + DIRS[dir] + " · " + dist + " 格";
		}

		text.text(msg);
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		float tx = 8;
		float ty = h - Math.max(70, PixelScene.uiCamera.height * 0.12f);
		text.setPos(tx, ty);
		bg.size(text.width() + 8, text.height() + 4);
		bg.x = tx - 4;
		bg.y = ty - 2;
	}
}
