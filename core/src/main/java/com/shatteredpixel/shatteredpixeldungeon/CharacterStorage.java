package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Minimal prototype of a character record that is independent from a world save.
 * The hero bundle is stored under characters/ and excludes world-local coordinates,
 * previous position and transient buffs. Inventory, equipment, class, level,
 * talents, sub-class and armor ability are kept.
 */
public final class CharacterStorage {

    private static final String DIR = "characters/";
    private static final String HERO = "hero";
    private static final String VERSION = "version";
    private static final String ID = "id";

    private CharacterStorage(){}

    public static String save(Hero hero) throws IOException {
        if (hero == null) throw new IOException("no hero");
        String id = Long.toString(System.currentTimeMillis());
        while (FileUtils.fileExists(file(id))){
            id = id + "x";
        }
        save(hero, id);
        return id;
    }

    public static void save(Hero hero, String id) throws IOException {
        if (hero == null) throw new IOException("no hero");
        Bundle heroBundle = new Bundle();
        hero.storeInBundle(heroBundle);
        //World-local state must not travel with the character.
        heroBundle.remove("pos");
        heroBundle.remove("prev_pos");
        heroBundle.remove("worldX");
        heroBundle.remove("worldY");
        heroBundle.put("buffs", new ArrayList<Bundlable>());

        Bundle file = new Bundle();
        file.put(VERSION, Game.versionCode);
        file.put(ID, id);
        file.put(HERO, heroBundle);
        FileUtils.getFileHandle("characters").mkdirs();
        FileUtils.bundleToFile(file(id), file);
    }

    public static Hero load(String id) throws IOException {
        Bundle file = FileUtils.bundleFromFile(file(id));
        Bundle heroBundle = file.getBundle(HERO);
        Hero hero = new Hero();
        hero.restoreFromBundle(heroBundle);
        hero.pos = -1;
        return hero;
    }

    public static boolean exists(String id){
        return FileUtils.fileExists(file(id));
    }

    public static String file(String id){
        return DIR + "character-" + id + ".dat";
    }
}