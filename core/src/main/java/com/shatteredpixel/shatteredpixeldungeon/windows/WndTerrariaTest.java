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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.TestMode;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.WeaponPrefix;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.BladeOfGrass;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.CopperShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.FieryGreatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.IceBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.NightsEdge;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.Starfury;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerraBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.WoodenSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaCatalog;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaMeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaCastCatalog;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaCastWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.function.Supplier;

/**
 * Test-mode weapon picker. Has melee / ranged / magic tabs; clicking an entry adds it to the pack.
 */
public class WndTerrariaTest extends Window {

	private static final int WIDTH = 162;
	private static final int HEIGHT = 210;

	private String category = "melee";

	private int level = 0;
	private boolean withPrefix = true;

	private RedButton meleeBtn, rangedBtn, magicBtn;
	private RedButton levelBtn;
	private RedButton prefixBtn;
	private ScrollingListPane list;

	public WndTerrariaTest(){
		super();
		resize(WIDTH, HEIGHT);

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.setPos((WIDTH - title.width()) / 2f, 2);
		add(title);

		RedButton close = new RedButton(Messages.get(this, "close"), 6){
			@Override
			protected void onClick(){
				hide();
			}
		};
		close.setRect(WIDTH - 28, 2, 26, 14);
		add(close);

		meleeBtn = new RedButton("", 6){
			@Override
			protected void onClick(){
				switchCategory("melee");
			}
		};
		meleeBtn.setRect(0, 18, 54, 14);
		add(meleeBtn);

		rangedBtn = new RedButton("", 6){
			@Override
			protected void onClick(){
				switchCategory("ranged");
			}
		};
		rangedBtn.setRect(54, 18, 54, 14);
		add(rangedBtn);

		magicBtn = new RedButton("", 6){
			@Override
			protected void onClick(){
				switchCategory("magic");
			}
		};
		magicBtn.setRect(108, 18, 54, 14);
		add(magicBtn);
		updateCategoryButtons();

		levelBtn = new RedButton("", 6){
			@Override
			protected void onClick(){
				level = (level + 3) % 12;
				updateLevel();
			}
		};
		levelBtn.setRect(0, 34, 79, 14);
		add(levelBtn);
		updateLevel();

		prefixBtn = new RedButton("", 6){
			@Override
			protected void onClick(){
				withPrefix = !withPrefix;
				updatePrefix();
			}
		};
		prefixBtn.setRect(81, 34, 81, 14);
		add(prefixBtn);
		updatePrefix();

		RedButton supplies = new RedButton(Messages.get(this, "supplies"), 6){
			@Override
			protected void onClick(){
				TestMode.grantSupplies();
				GLog.p(Messages.get(WndTerrariaTest.class, "supplies_got"));
			}
		};
		supplies.setRect(0, 50, WIDTH, 14);
		add(supplies);

		list = new ScrollingListPane();
		add(list);
		list.setRect(0, 66, WIDTH, HEIGHT - 66);
		populate();
	}

	private void updateLevel(){
		levelBtn.text(Messages.get(this, "level_btn", level));
	}

	private void switchCategory(String c){
		category = c;
		populate();
		list.scrollTo(0, 0);
	}

	private void updateCategoryButtons(){
		meleeBtn.text(Messages.get(this, "cat_melee") + ("melee".equals(category) ? " *" : ""));
		rangedBtn.text(Messages.get(this, "cat_ranged") + ("ranged".equals(category) ? " *" : ""));
		magicBtn.text(Messages.get(this, "cat_magic") + ("magic".equals(category) ? " *" : ""));
	}

	private void updatePrefix(){
		prefixBtn.text(Messages.get(this, withPrefix ? "prefix_on" : "prefix_off"));
	}

	private void populate(){
		list.clear();
		updateCategoryButtons();

		if ("melee".equals(category)){
			list.addTitle(Messages.get(this, "manual"));
			addEntry(new WoodenSword(), WoodenSword::new);
			addEntry(new CopperShortsword(), CopperShortsword::new);
			addEntry(new BladeOfGrass(), BladeOfGrass::new);
			addEntry(new IceBlade(), IceBlade::new);
			addEntry(new Starfury(), Starfury::new);
			addEntry(new FieryGreatsword(), FieryGreatsword::new);
			addEntry(new NightsEdge(), NightsEdge::new);
			addEntry(new TerraBlade(), TerraBlade::new);

			for (int tier = 1; tier <= 5; tier++){
				boolean titleAdded = false;
				for (TerrariaCatalog.Def def : TerrariaCatalog.ALL){
					if (def.tier != tier) continue;
					if (!titleAdded){
						list.addTitle(Messages.get(this, "tier", tier));
						titleAdded = true;
					}
					TerrariaMeleeWeapon sample = new TerrariaMeleeWeapon(def);
					addEntry(sample, () -> new TerrariaMeleeWeapon(def));
				}
			}
		} else {
			for (int tier = 1; tier <= 5; tier++){
				boolean titleAdded = false;
				for (TerrariaCastCatalog.Def def : TerrariaCastCatalog.ALL){
					if (!def.kind.equals(category) || def.tier != tier) continue;
					if (!titleAdded){
						list.addTitle(Messages.get(this, category + "_tier", tier));
						titleAdded = true;
					}
					TerrariaCastWeapon sample = new TerrariaCastWeapon(def);
					addEntry(sample, () -> new TerrariaCastWeapon(def));
				}
			}
		}
	}

	private void addEntry(MeleeWeapon sample, Supplier<MeleeWeapon> factory){
		String label = sample.name() + "  T" + sample.tier;
		list.addItem(new WeaponItem(new ItemSprite(sample), label, factory));
	}

	private class WeaponItem extends ScrollingListPane.ListItem {

		private final Supplier<MeleeWeapon> factory;

		WeaponItem(ItemSprite icon, String label, Supplier<MeleeWeapon> factory){
			super(icon, label);
			this.factory = factory;
		}

		@Override
		public boolean onClick(float x, float y){
			if (x < this.x || x >= this.x + width() || y < this.y || y >= this.y + height()){
				return false;
			}
			MeleeWeapon weapon = factory.get();
			weapon.level(level);
			if (withPrefix){
				weapon.prefix = WeaponPrefix.random(!(weapon instanceof TerrariaCastWeapon));
			}
			if (!weapon.collect() && Dungeon.level != null && Dungeon.hero != null){
				Dungeon.level.drop(weapon, Dungeon.hero.pos).sprite.drop();
			}
			GLog.p(Messages.get(WndTerrariaTest.this, "got", weapon.name()));
			return true;
		}
	}
}