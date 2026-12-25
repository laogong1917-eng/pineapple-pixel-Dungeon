package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;

/**
 * Experimental one-way move of the current character into a new world.
 *
 * The current world is saved with its hero removed and moved under worlds/.
 * The character is written to characters/ and read back into a freshly initialized
 * world. The old world is intentionally not reachable from the current UI yet; this
 * is the minimal prototype for verifying that a character can travel without copying.
 */
public final class WorldTransfer {

    private static final String WORLDS = "worlds/";
    private static final String HERO = "hero";

    private WorldTransfer(){}

    /** @return the new world's seed. */
    public static long carryToNewWorld() throws IOException {
        Hero oldHero = Dungeon.hero;
        if (oldHero == null || !oldHero.isAlive()){
            throw new IOException("No living character to carry.");
        }
        int slot = GamesInProgress.curSlot;
        if (slot <= 0){
            throw new IOException("No active game slot.");
        }

        //1. Persist the character independently and strip world-local state.
        String characterId = CharacterStorage.save(oldHero);

        //2. Save the old world, remove its hero, then archive it outside the game list.
        Dungeon.saveAll();
        Bundle worldBundle = FileUtils.bundleFromFile(GamesInProgress.gameFile(slot));
        worldBundle.remove(HERO);
        worldBundle.put("character_absent", true);
        worldBundle.put("character_id", characterId);
        FileUtils.bundleToFile(GamesInProgress.gameFile(slot), worldBundle);

        String archive = WORLDS + "world-" + slot + "-" + System.currentTimeMillis();
        FileUtils.getFileHandle("worlds").mkdirs();
        FileUtils.getFileHandle(GamesInProgress.gameFolder(slot))
                .moveTo(FileUtils.getFileHandle(archive));
        GamesInProgress.delete(slot);

        //3. Start a new world with a fresh seed, then read the character into it.
        long oldSeed = Dungeon.seed;
        long newSeed;
        do {
            newSeed = DungeonSeed.randomSeed();
        } while (newSeed == oldSeed);

        Dungeon.seed = newSeed;
        Dungeon.customSeedText = "";
        Dungeon.daily = false;
        Dungeon.dailyReplay = false;
        SPDSettings.customSeed("");
        GamesInProgress.selectedClass = oldHero.heroClass;
        GamesInProgress.randomizedClass = false;
        GamesInProgress.curSlot = slot;

        Dungeon.init();
        Dungeon.level = null;
        Hero carried = CharacterStorage.load(characterId);
        carried.live();
        Dungeon.hero = carried;

        Dungeon.level = Dungeon.newLevel();
        Dungeon.switchLevel(Dungeon.level, -1);

        return newSeed;
    }
}