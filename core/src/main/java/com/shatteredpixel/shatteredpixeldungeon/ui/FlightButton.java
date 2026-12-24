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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.accessories.TerrariaAccessory;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.BitmapText;

/** Separate HUD button that toggles Terraria-style levitation flight. */
public class FlightButton extends Tag {

	private ItemSprite icon;
	private BitmapText count;
	private int lastLeft = -1;
	private boolean lastActive = false;

	public FlightButton(){
		super(0x7C9BB8);
		setSize(SIZE, SIZE);
		visible = false;
	}

	@Override
	protected void createChildren(){
		super.createChildren();
		icon = new ItemSprite(ItemSpriteSheet.TERRARIA_ACCESSORY_START + 7);
		add(icon);
		count = new BitmapText("", PixelScene.pixelFont);
		count.hardlight(0xFFFFFF);
		add(count);
	}

	@Override
	protected void layout(){
		super.layout();

		if (icon != null){
			icon.x = x + (width - icon.width()) / 2f;
			icon.y = y + (height - icon.height()) / 2f;
			PixelScene.align(icon);
		}

		if (count != null){
			count.x = x + width - count.width() - 1;
			count.y = y + height - count.baseLine() - 1;
			PixelScene.align(count);
		}
	}

	public void refresh(){
		if (count == null) return;
		if (Dungeon.hero == null || Dungeon.hero.belongings == null){
			visible = false;
			return;
		}

		int max = TerrariaAccessory.flightTurns();
		TerrariaAccessory.FlightFuel fuel = Dungeon.hero.buff(TerrariaAccessory.FlightFuel.class);
		int left = fuel == null ? max : fuel.turnsLeft;
		boolean active = fuel != null && fuel.active;
		visible = max > 0 && left > 0;

		if (!visible) return;

		if (left != lastLeft){
			count.text(Integer.toString(left));
			count.measure();
			lastLeft = left;
			layout();
		}

		if (active != lastActive){
			lastActive = active;
			setColor(active ? 0x00C8FF : 0x7C9BB8);
		}
	}

	@Override
	protected void onClick(){
		super.onClick();
		if (Dungeon.hero != null && Dungeon.hero.ready){
			TerrariaAccessory.toggleFlight(Dungeon.hero);
			refresh();
		}
	}

	@Override
	protected String hoverText(){
		if (Dungeon.hero == null) return null;
		TerrariaAccessory.FlightFuel fuel = Dungeon.hero.buff(TerrariaAccessory.FlightFuel.class);
		int left = fuel == null ? TerrariaAccessory.flightTurns() : fuel.turnsLeft;
		if (left <= 0) return null;
		boolean active = fuel != null && fuel.active;
		return Messages.get("items.terrariaaccessory." + (active ? "flight_on" : "flight_off"), left);
	}
}
