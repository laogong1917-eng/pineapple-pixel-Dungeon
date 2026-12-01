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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.camp.CampWeather;
import com.shatteredpixel.shatteredpixeldungeon.camp.WorldTime;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

/**
 * 营地里的常驻居民：不会移动、不会受伤，靠近后点击就能交谈。
 */
public abstract class CampNPC extends NPC {

	{
		alignment = Alignment.NEUTRAL;
		state = PASSIVE;
	}

	protected int dayPost = -1;
	protected int nightPost = -1;

	public void setPosts(int day, int night) {
		dayPost = day;
		nightPost = night;
	}

	protected abstract void openWindow();

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
					openWindow();
				}
			}
		});
		return true;
	}

	private int targetPost = -1;

	public void updateSchedule() {
		boolean night = WorldTime.phase() == WorldTime.Phase.NIGHT
				|| WorldTime.phase() == WorldTime.Phase.DUSK;
		boolean bad = CampWeather.isRain() || CampWeather.isSnow() || CampWeather.isStorm();
		targetPost = (night || bad) ? nightPost : dayPost;
	}

	private void ensureFov() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView(this, fieldOfView);
	}

	@Override
	protected boolean act() {
		updateSchedule();

		// 一步步走到岗位，不再瞬移
		if (targetPost >= 0 && targetPost != pos) {
			ensureFov();
			int oldPos = pos;
			if (getCloser(targetPost)) {
				spend(1 / speed());
				return moveSprite(oldPos, pos);
			}
		}

		if (sprite != null) {
			int target = (Dungeon.hero != null && Dungeon.hero.isAlive()) ? Dungeon.hero.pos : -1;
			if (target < 0) {
				for (Mob m : Dungeon.level.mobs) {
					if (m != this && m.isAlive()) {
						target = m.pos;
						break;
					}
				}
			}
			if (target >= 0) {
				sprite.turnTo(pos, target);
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public void damage(int dmg, Object src) {
		//营地居民不会被战斗波及
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}
}
