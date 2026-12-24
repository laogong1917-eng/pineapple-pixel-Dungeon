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

/** HUD buttons for accessory-granted active abilities. */
public class AccessoryAbilityButton extends Tag {

	public enum Kind { JUMP, DASH, MIRROR }

	private final Kind kind;
	private ItemSprite icon;
	private BitmapText count;
	private int lastCount = -1;
	private boolean lastReady = false;

	public AccessoryAbilityButton( Kind kind ){
		super(0x7C9BB8);
		this.kind = kind;
		//createChildren() runs during super(), before kind is assigned, so the icon is added afterwards.
		icon = new ItemSprite(iconIndex());
		add(icon);
		setSize(SIZE, SIZE);
		visible = false;
		layout();
	}

	private int iconIndex(){
		switch (kind){
			case JUMP: return ItemSpriteSheet.TERRARIA_ACCESSORY_START + 8; // Shiny Red Balloon
			case DASH: return ItemSpriteSheet.TERRARIA_ACCESSORY_START + 45; // Shield of Cthulhu
			default:   return ItemSpriteSheet.TERRARIA_ACCESSORY_START + 64; // Magic Mirror
		}
	}

	@Override
	protected void createChildren(){
		super.createChildren();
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

	private boolean available(){
		switch (kind){
			case JUMP:   return TerrariaAccessory.jumpAbility();
			case DASH:   return TerrariaAccessory.dashAbility();
			default:     return TerrariaAccessory.mirrorAbility();
		}
	}

	private float cooldown(){
		switch (kind){
			case JUMP:   return TerrariaAccessory.jumpCooldown();
			case DASH:   return 0f;
			default:     return TerrariaAccessory.mirrorCooldown();
		}
	}

	public void refresh(){
		if (count == null) return;

		visible = available();
		if (!visible) return;

		int remain = (int)Math.ceil(cooldown());
		boolean ready = remain <= 0;

		if (remain != lastCount){
			lastCount = remain;
			count.visible = remain > 0;
			if (remain > 0){
				count.text(Integer.toString(remain));
				count.measure();
			}
			layout();
		}

		if (ready != lastReady){
			lastReady = ready;
			setColor(ready ? 0x00C8FF : 0x7C9BB8);
		}
	}

	@Override
	protected void onClick(){
		super.onClick();
		if (Dungeon.hero == null || !Dungeon.hero.ready) return;

		switch (kind){
			case JUMP:   TerrariaAccessory.startJump(); break;
			case DASH:   TerrariaAccessory.startDash(); break;
			default:     TerrariaAccessory.useMirror(); break;
		}
		refresh();
	}

	@Override
	protected String hoverText(){
		if (Dungeon.hero == null) return null;
		int remain = (int)Math.ceil(cooldown());
		switch (kind){
			case JUMP:
				return remain > 0
						? Messages.get("items.terrariaaccessory.jump_cooldown", remain)
						: Messages.get("items.terrariaaccessory.jump_hover");
			case DASH:
				return Messages.get("items.terrariaaccessory.dash_hover");
			default:
				return remain > 0
						? Messages.get("items.terrariaaccessory.mirror_cooldown", remain)
						: Messages.get("items.terrariaaccessory.mirror_hover");
		}
	}
}
