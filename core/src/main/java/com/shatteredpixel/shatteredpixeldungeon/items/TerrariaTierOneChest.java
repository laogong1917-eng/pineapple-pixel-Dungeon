
package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaTierOneLoot;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/** Starter chest kept in the backpack. Opening it grants one random Tier 1 Terraria weapon. */
public class TerrariaTierOneChest extends Item {

	public static final String AC_OPEN = "OPEN";

	{
		image = ItemSpriteSheet.CHEST;
		defaultAction = AC_OPEN;
		unique = true;
	}

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_OPEN);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero){
		if (AC_OPEN.equals(action)){
			return Messages.get(this, "open");
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action){
		super.execute(hero, action);
		if (!AC_OPEN.equals(action)) return;

		Item reward = TerrariaTierOneLoot.randomEquipment();
		if (reward == null) return;

		detach(hero.belongings.backpack);
		if (!reward.collect() && Dungeon.level != null){
			Dungeon.level.drop(reward, hero.pos).sprite.drop();
		}
		GLog.p(Messages.get(this, "opened", reward.name()));
		updateQuickslot();
		hero.spendAndNext(1f);
	}
}
