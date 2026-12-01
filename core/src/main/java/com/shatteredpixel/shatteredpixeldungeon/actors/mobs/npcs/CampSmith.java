package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Random;

/** 营地铁匠：拆解装备换金属碎片，或用碎片锻造随机装备。 */
public class CampSmith extends CampNPC {

	{
		spriteClass = BlacksmithSprite.class;
	}

	@Override
	public String name() {
		return "铁匠";
	}

	@Override
	protected void openWindow() {
		GameScene.show(new WndOptions("铁匠", "拆解装备可得金属碎片。\n3 块碎片 + 50 金币可锻造一件装备。",
				"拆解装备", "合成装备（3碎片+50金）", "离开") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					chooseDismantle();
				} else if (index == 1) {
					synthesize();
				}
			}
		});
	}

	private void chooseDismantle() {
		GameScene.show(new WndBag(Dungeon.hero.belongings.backpack, new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return "选择要拆解的武器或护甲";
			}

			@Override
			public boolean itemSelectable(Item item) {
				return item instanceof Weapon || item instanceof Armor;
			}

			@Override
			public void onSelect(Item item) {
				if (item != null) {
					dismantle(item);
				}
			}
		}));
	}

	private void dismantle(Item item) {
		if (item == null) return;
		Item removed = item.detach(Dungeon.hero.belongings.backpack);
		if (removed == null) return;

		int shards = Math.max(1, 1 + removed.level() / 2);
		MetalShard shard = new MetalShard();
		shard.quantity(shards);
		shard.collect();
		GLog.h("你拆解了 " + removed.name() + "，得到 " + shards + " 块金属碎片。");
	}

	private void synthesize() {
		MetalShard shards = Dungeon.hero.belongings.getItem(MetalShard.class);
		int have = shards == null ? 0 : shards.quantity();
		if (have < 3) {
			GLog.w("金属碎片不够，需要 3 块。");
			return;
		}
		if (Dungeon.gold < 50) {
			GLog.w("金币不够，需要 50 金币。");
			return;
		}

		shards.quantity(have - 3);
		if (shards.quantity() <= 0) {
			shards.detach(Dungeon.hero.belongings.backpack);
		}
		Dungeon.gold -= 50;

		Item result = Random.Int(2) == 0 ? Generator.randomWeapon(0) : Generator.randomArmor(0);
		result.collect();
		GLog.h("铁匠锻出了一件 " + result.name() + "。");
	}
}
