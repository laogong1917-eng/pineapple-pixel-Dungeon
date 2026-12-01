package com.shatteredpixel.shatteredpixeldungeon.world;

/** 世界坐标相机：不再使用 Level 本地格坐标。 */
public class WorldCamera {
	public float worldX, worldY;
	public float zoom = 1f;

	public void centerOn(float x, float y) {
		worldX = x;
		worldY = y;
	}

	public int tileX() { return (int)Math.floor(worldX); }
	public int tileY() { return (int)Math.floor(worldY); }
}
