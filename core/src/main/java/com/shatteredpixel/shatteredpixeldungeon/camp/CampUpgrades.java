package com.shatteredpixel.shatteredpixeldungeon.camp;

import com.watabou.utils.Bundle;

/** 营地设施的升级等级，随主存档保存。 */
public final class CampUpgrades {

	public static final int MAX = 3;

	public static int stash = 0;
	public static int well = 0;
	public static int garden = 0;

	private CampUpgrades() {}

	public static void reset() {
		stash = well = garden = 0;
	}

	public static int stashCapacity() {
		return 20 + stash * 10;
	}

	public static int wellHeal() {
		return 5 + well * 5;
	}

	public static int gardenYield() {
		return 1 + garden;
	}

	public static int stashCost() {
		return 1000 + stash * 1000;
	}

	public static int wellCost() {
		return 800 + well * 800;
	}

	public static int gardenCost() {
		return 800 + garden * 800;
	}

	private static final String STASH = "camp_stash";
	private static final String WELL = "camp_well";
	private static final String GARDEN = "camp_garden";

	public static void store(Bundle bundle) {
		bundle.put(STASH, stash);
		bundle.put(WELL, well);
		bundle.put(GARDEN, garden);
	}

	public static void restore(Bundle bundle) {
		stash = bundle.getInt(STASH);
		well = bundle.getInt(WELL);
		garden = bundle.getInt(GARDEN);
	}
}
