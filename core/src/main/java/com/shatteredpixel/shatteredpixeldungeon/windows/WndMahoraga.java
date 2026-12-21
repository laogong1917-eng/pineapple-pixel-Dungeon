
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mahoraga;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/** Polished HUD window listing incoming and outgoing adaptation per source. */
public class WndMahoraga extends Window {

	private static final int WIDTH = 172;
	private static final int PADDING = 4;
	private static final int MAX_CONTENT_HEIGHT = 214;
	private static final int SECTION_HEIGHT = 12;
	private static final int BAR_HEIGHT = 3;
	private static final int ROW_GAP = 4;

	private static final int HIT_COLOR = 0xFF88FF88;
	private static final int DEFENSE_COLOR = 0xFFFF4040;
	private static final int ATTACK_COLOR = 0xFFFFB040;
	private static final int EQUIP_COLOR = 0xFF7FD4FF;
	private static final int EFFECT_COLOR = 0xFFC58CFF;
	private static final int HIT_BG = 0x3388FF88;
	private static final int DEFENSE_BG = 0x33FF4040;
	private static final int ATTACK_BG = 0x33FFB040;
	private static final int EQUIP_BG = 0x337FD4FF;
	private static final int EFFECT_BG = 0x33C58CFF;

	public WndMahoraga(Mahoraga buff){
		super();
		build(buff);
	}

	private void build(Mahoraga buff){
		ArrayList<Mahoraga.Entry> hit = buff.hitEntries();
		ArrayList<Mahoraga.Entry> defense = buff.defenseEntries();
		ArrayList<Mahoraga.Entry> attack = buff.attackEntries();
		ArrayList<Mahoraga.Entry> equipment = buff.equipmentEntries();
		ArrayList<Mahoraga.Entry> effects = buff.effectEntries();

		IconTitle title = new IconTitle(new BuffIcon(buff, true), Messages.get(Mahoraga.class, "hub_title"));
		title.setRect(PADDING, 2, WIDTH - 2*PADDING, 0);
		add(title);

		Component content = new Component();
		int contentWidth = WIDTH - 2*PADDING;
		float y = 0;

		RenderedTextBlock summary = PixelScene.renderTextBlock(
				Messages.get(Mahoraga.class, "summary", hit.size(), defense.size(), attack.size(), equipment.size(), effects.size()), 6);
		summary.setHightlighting(false);
		summary.hardlight(0x999999);
		summary.maxWidth(contentWidth);
		summary.setPos(0, y);
		content.add(summary);
		y = summary.bottom() + 4;

		y = addSection(content, y, contentWidth, Messages.get(Mahoraga.class, "hit_header"),
				hit, HIT_COLOR, HIT_BG);
		y += 2;
		y = addSection(content, y, contentWidth, Messages.get(Mahoraga.class, "defense_header"),
				defense, DEFENSE_COLOR, DEFENSE_BG);
		y += 2;
		y = addSection(content, y, contentWidth, Messages.get(Mahoraga.class, "attack_header"),
				attack, ATTACK_COLOR, ATTACK_BG);
		y += 2;
		y = addSection(content, y, contentWidth, Messages.get(Mahoraga.class, "equipment_header"),
				equipment, EQUIP_COLOR, EQUIP_BG);
		y += 2;
		y = addSection(content, y, contentWidth, Messages.get(Mahoraga.class, "effects_header"),
				effects, EFFECT_COLOR, EFFECT_BG);

		content.setRect(0, 0, contentWidth, y);
		float top = title.bottom() + 4f;
		float viewHeight = Math.min(y, MAX_CONTENT_HEIGHT);
		//Resize before creating the scroll pane so its internal camera is set
		//from the final window camera position, not the zero-size initial window.
		resize(WIDTH, (int)Math.ceil(top + viewHeight + PADDING));
		ScrollPane pane = new ScrollPane(content);
		add(pane);
		pane.setRect(PADDING, top, contentWidth, viewHeight);
	}

	private float addSection(Component content, float y, int width, String title,
			ArrayList<Mahoraga.Entry> entries, int color, int background){
		ColorBlock headerBg = new ColorBlock(width, SECTION_HEIGHT, background);
		headerBg.x = 0;
		headerBg.y = y;
		content.add(headerBg);

		RenderedTextBlock header = PixelScene.renderTextBlock(title, 7);
		header.setHightlighting(false);
		header.hardlight(color);
		header.setPos(4, y + (SECTION_HEIGHT - header.height()) / 2f);
		content.add(header);

		RenderedTextBlock count = PixelScene.renderTextBlock(Integer.toString(entries.size()), 6);
		count.setHightlighting(false);
		count.hardlight(0x999999);
		count.setPos(width - 4 - count.width(), y + (SECTION_HEIGHT - count.height()) / 2f);
		content.add(count);

		y += SECTION_HEIGHT + 3;

		if (entries.isEmpty()){
			RenderedTextBlock none = PixelScene.renderTextBlock(Messages.get(Mahoraga.class, "none"), 6);
			none.setHightlighting(false);
			none.hardlight(0x888888);
			none.maxWidth(width - 8);
			none.setPos(4, y);
			content.add(none);
			return none.bottom() + ROW_GAP;
		}

		for (Mahoraga.Entry entry : entries){
			RenderedTextBlock label = PixelScene.renderTextBlock(entry.label, 6);
			label.setHightlighting(false);
			label.hardlight(0xE6E6E6);
			label.maxWidth(width - 38);
			label.setPos(4, y);
			content.add(label);

			RenderedTextBlock percent = PixelScene.renderTextBlock(entry.level + "%", 6);
			percent.setHightlighting(false);
			percent.hardlight(color);
			percent.setPos(width - 4 - percent.width(), y);
			content.add(percent);

			float barY = label.bottom() + 1;
			ColorBlock barBg = new ColorBlock(width - 8, BAR_HEIGHT, 0xCC000000);
			barBg.x = 4;
			barBg.y = barY;
			content.add(barBg);

			ColorBlock barFill = new ColorBlock(Math.max(0f, (width - 8) * (entry.level / 100f)), BAR_HEIGHT, color);
			barFill.x = 4;
			barFill.y = barY;
			content.add(barFill);

			y = barY + BAR_HEIGHT + ROW_GAP;
		}
		return y;
	}
}
