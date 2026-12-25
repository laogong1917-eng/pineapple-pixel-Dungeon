
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.WheelOfMahoraga;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaCastWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaMagicDamage;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaMeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.terraria.TerrariaPhysicalDamage;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Mahoraga-style adaptation.
 * Incoming damage adapts defensively (1% reduction per hit); outgoing damage adapts
 * offensively (1% bonus per hit), separately for each weapon/source.
 */
public class Mahoraga extends Buff {

	public static final int MAX_ADAPTATION = 100;
	private static final int ADAPT_PER_HIT = 5;

	private final HashMap<String, Integer> hit = new HashMap<>();
	private final HashMap<String, String> hitLabels = new HashMap<>();
	private final HashMap<String, Integer> defense = new HashMap<>();
	private final HashMap<String, String> defenseLabels = new HashMap<>();
	private final HashMap<String, Integer> attack = new HashMap<>();
	private final HashMap<String, String> attackLabels = new HashMap<>();
	private final HashMap<String, Integer> equipment = new HashMap<>();
	private final HashMap<String, String> equipmentLabels = new HashMap<>();
	private final HashMap<String, Integer> effects = new HashMap<>();
	private final HashMap<String, String> effectLabels = new HashMap<>();

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	/** Adaptation is active for monsters, and for the hero only while the wheel artifact is equipped. */
	public static boolean isActive(Char ch){
		if (ch == null || !Dungeon.isChallenged(Challenges.MAHORAGA)) return false;
		if (ch == Dungeon.hero) return ch.buff(WheelOfMahoraga.Focus.class) != null;
		return ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY;
	}

	@Override
	public boolean act(){
		if (!target.isAlive()){
			detach();
		} else {
			spend(TICK);
		}
		return true;
	}

	/** Incoming damage: returns the resistance multiplier after updating this hit. */
	public float adapt(Object src){
		if (!isActive(target)) return 1f;
		String key = sourceKey(src);
		defenseLabels.put(key, sourceLabel(src));
		int level = defense.getOrDefault(key, 0);
		if (level < MAX_ADAPTATION){
			level = Math.min(MAX_ADAPTATION, level + ADAPT_PER_HIT);
			defense.put(key, level);
			spinWheel();
			if (level == MAX_ADAPTATION){
				playFullAdaptSound();
				if (target == Dungeon.hero) GLog.p(Messages.get(this, "fully_adapted"));
			}
			if (target == Dungeon.hero) BuffIndicator.refreshHero();
		}
		return 1f - level / 100f;
	}

	/** Outgoing damage: returns the damage multiplier after updating this hit. */
	public float adaptAttack(Object src){
		if (!isActive(target)) return 1f;
		String key = sourceKey(src);
		attackLabels.put(key, sourceLabel(src));
		int level = attack.getOrDefault(key, 0);
		if (level < MAX_ADAPTATION){
			level = Math.min(MAX_ADAPTATION, level + ADAPT_PER_HIT);
			attack.put(key, level);
			spinWheel();
			if (level == MAX_ADAPTATION){
				playFullAdaptSound();
				if (target == Dungeon.hero) GLog.p(Messages.get(this, "fully_adapted_attack"));
			}
			if (target == Dungeon.hero) BuffIndicator.refreshHero();
		}
		return 1f + level / 100f;
	}

	/** Failed attacks (dodged, blocked, or otherwise missed) build accuracy adaptation. */
	public int adaptHit(){
		int level = hitLevel();
		if (!isActive(target)) return level;
		String key = "all";
		hitLabels.put(key, safe(target.name(), specialLabel(target.getClass().getSimpleName())));
		if (level < MAX_ADAPTATION){
			level = Math.min(MAX_ADAPTATION, level + ADAPT_PER_HIT);
			hit.put(key, level);
			spinWheel();
			if (level == MAX_ADAPTATION){
				playFullAdaptSound();
				if (target == Dungeon.hero) GLog.p(Messages.get(this, "fully_adapted_hit"));
			}
			if (target == Dungeon.hero) BuffIndicator.refreshHero();
		}
		return level;
	}

	public int hitLevel(){
		return hit.getOrDefault("all", 0);
	}

	public static boolean hitFullyAdapted(Char attacker){
		if (attacker == null || !isActive(attacker)) return false;
		Mahoraga buff = attacker.buff(Mahoraga.class);
		return buff != null && buff.hitLevel() >= MAX_ADAPTATION;
	}

	public static void onMiss(Char attacker){
		if (attacker == null || !isActive(attacker)) return;
		Mahoraga buff = attacker.buff(Mahoraga.class);
		if (buff == null) buff = Buff.affect(attacker, Mahoraga.class);
		if (buff != null) buff.adaptHit();
	}

	private void spinWheel(){
		if (target != null && target.sprite != null){
			target.sprite.spinMahoragaWheel();
		}
	}

	private void playFullAdaptSound(){
		if (target != null && target.sprite != null && target.sprite.visible){
			Sample.INSTANCE.play(Assets.Sounds.MAHORAGA_ADAPT, 1f, 0.95f);
		}
	}

	@Override
	public int icon(){
		return isActive(target) ? BuffIndicator.MAHORAGA : BuffIndicator.NONE;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc") + "\n\n" + details();
	}

	public String details(){
		StringBuilder sb = new StringBuilder();
		sb.append(Messages.get(this, "hit_header")).append('\n')
				.append(section(hit, hitLabels));
		sb.append("\n\n").append(Messages.get(this, "defense_header")).append('\n')
				.append(section(defense, defenseLabels));
		sb.append("\n\n").append(Messages.get(this, "attack_header")).append('\n')
				.append(section(attack, attackLabels));
		sb.append("\n\n").append(Messages.get(this, "equipment_header")).append('\n')
				.append(section(equipment, equipmentLabels));
		sb.append("\n\n").append(Messages.get(this, "effects_header")).append('\n')
				.append(section(effects, effectLabels));
		return sb.toString();
	}

	public static class Entry {
		public final String key;
		public final String label;
		public final int level;

		Entry(String key, String label, int level){
			this.key = key;
			this.label = label;
			this.level = level;
		}
	}

	public ArrayList<Entry> hitEntries(){
		return entries(hit, hitLabels);
	}

	public ArrayList<Entry> defenseEntries(){
		return entries(defense, defenseLabels);
	}

	public ArrayList<Entry> attackEntries(){
		return entries(attack, attackLabels);
	}

	public ArrayList<Entry> equipmentEntries(){
		return entries(equipment, equipmentLabels);
	}

	/** True once this staff/wand has reached 100% attack adaptation. */
	public static boolean isAttackFullyAdapted(Char ch, Item weapon){
		if (ch == null || weapon == null || !isActive(ch)) return false;
		Mahoraga buff = ch.buff(Mahoraga.class);
		if (buff == null) return false;
		String key;
		if (weapon instanceof TerrariaCastWeapon && ((TerrariaCastWeapon)weapon).isMagic()){
			key = TerrariaMagicDamage.class.getName() + ":" + ((TerrariaCastWeapon)weapon).weaponKey();
		} else {
			key = weapon.getClass().getName();
		}
		return buff.attack.getOrDefault(key, 0) >= MAX_ADAPTATION;
	}

	public ArrayList<Entry> effectEntries(){
		return entries(effects, effectLabels);
	}

	public int effectLevel(Class<?> effectClass){
		return effects.getOrDefault(effectKey(effectClass), 0);
	}

	public int effectLevel(Buff effect){
		return effectLevel(effect.getClass());
	}

	/** Adapts to a negative status effect and returns its new adaptation percentage. */
	public int adaptEffect(Buff effect){
		if (!isActive(target)) return effectLevel(effect);
		return adaptEffect(effectKey(effect.getClass()),
				safe(effect.name(), specialLabel(effect.getClass().getSimpleName())));
	}

	private int adaptEffect(String key, String label){
		effectLabels.put(key, label);
		int level = effects.getOrDefault(key, 0);
		if (level < MAX_ADAPTATION){
			level = Math.min(MAX_ADAPTATION, level + ADAPT_PER_HIT);
			effects.put(key, level);
			spinWheel();
			if (level == MAX_ADAPTATION){
				playFullAdaptSound();
				if (target == Dungeon.hero) GLog.p(Messages.get(this, "fully_adapted_effect"));
			}
			if (target == Dungeon.hero) BuffIndicator.refreshHero();
		}
		return level;
	}

	public static float effectDurationFactor(Char target, Class<?> effectClass){
		if (target == null || !isActive(target)) return 1f;
		Mahoraga buff = target.buff(Mahoraga.class);
		if (buff == null) return 1f;
		return 1f - buff.effectLevel(effectClass) / 100f;
	}

	public static int adaptKnockback(Char target){
		if (target == null || !isActive(target)) return 0;
		Mahoraga buff = target.buff(Mahoraga.class);
		if (buff == null) buff = Buff.affect(target, Mahoraga.class);
		if (buff == null) return 100;
		return buff.adaptEffect("effect:knockback", Messages.get(Mahoraga.class, "effect_knockback"));
	}

	private String effectKey(Class<?> effectClass){
		return "effect:" + effectClass.getName();
	}

	/** Equipment adaptation is capped at 100%; the item's STR requirement becomes 0 at that point. */
	public int equipmentLevel(Item item){
		if (item == null) return 0;
		return equipment.getOrDefault(equipmentKey(item), 0);
	}

	public void adaptEquipment(Item item){
		if (item == null || !isActive(target)) return;
		String key = equipmentKey(item);
		equipmentLabels.put(key, equipmentLabel(item));
		int level = equipment.getOrDefault(key, 0);
		if (level < MAX_ADAPTATION){
			level = Math.min(MAX_ADAPTATION, level + ADAPT_PER_HIT);
			equipment.put(key, level);
			spinWheel();
			if (level == MAX_ADAPTATION){
				playFullAdaptSound();
				if (target == Dungeon.hero) GLog.p(Messages.get(this, "fully_adapted_equipment"));
			}
			if (target == Dungeon.hero) BuffIndicator.refreshHero();
		}
	}

	public static int strengthRequirement(Item item, int base){
		if (item == null || Dungeon.hero == null || !isActive(Dungeon.hero)) return base;
		Mahoraga buff = Dungeon.hero.buff(Mahoraga.class);
		if (buff == null) return base;
		return buff.equipmentLevel(item) >= MAX_ADAPTATION ? 0 : base;
	}

	private String equipmentKey(Item item){
		String key = "equip:" + item.getClass().getName();
		if (item instanceof TerrariaMeleeWeapon){
			key += ":" + ((TerrariaMeleeWeapon)item).weaponKey();
		} else if (item instanceof TerrariaCastWeapon){
			key += ":" + ((TerrariaCastWeapon)item).weaponKey();
		}
		return key;
	}

	private String equipmentLabel(Item item){
		return safe(item.name(), Messages.get(this, "src_item"));
	}

	private ArrayList<Entry> entries(HashMap<String, Integer> levels, HashMap<String, String> labels){
		ArrayList<String> keys = new ArrayList<>(levels.keySet());
		keys.sort((a, b) -> {
			int byLevel = Integer.compare(levels.get(b), levels.get(a));
			return byLevel != 0 ? byLevel : labels.getOrDefault(a, a).compareToIgnoreCase(labels.getOrDefault(b, b));
		});
		ArrayList<Entry> entries = new ArrayList<>();
		for (String key : keys){
			entries.add(new Entry(key, labels.getOrDefault(key, key), levels.get(key)));
		}
		return entries;
	}

	private String section(HashMap<String, Integer> levels, HashMap<String, String> labels){
		ArrayList<Entry> entries = entries(levels, labels);
		if (entries.isEmpty()) return Messages.get(this, "none");
		StringBuilder sb = new StringBuilder();
		for (Entry entry : entries){
			if (sb.length() > 0) sb.append('\n');
			sb.append(entry.label).append(": ").append(entry.level).append('%');
		}
		return sb.toString();
	}

	public static String status(Char ch){
		Mahoraga buff = ch.buff(Mahoraga.class);
		if (buff == null) return "";
		return "\n\n" + Messages.get(Mahoraga.class, "status_header") + "\n" + buff.details();
	}

	private String sourceLabel(Object src){
		if (src == null) return Messages.get(this, "src_other");

		if (src instanceof Class){
			Class<?> cls = (Class<?>)src;
			String msg = safe(Messages.get(cls, "name"), null);
			if (msg != null) return msg;
			return specialLabel(cls.getSimpleName());
		}

		if (src instanceof TerrariaMagicDamage){
			String weapon = ((TerrariaMagicDamage) src).weaponKey;
			String name = terrariaName(weapon);
			if (name != null) return name;
		} else if (src instanceof TerrariaPhysicalDamage){
			String weapon = ((TerrariaPhysicalDamage) src).weaponKey;
			String name = terrariaName(weapon);
			if (name != null) return name;
		} else if (src instanceof TerrariaCastWeapon){
			String name = safe(((TerrariaCastWeapon) src).name(), null);
			if (name == null) name = terrariaName(((TerrariaCastWeapon) src).weaponKey());
			if (name != null) return name;
		} else if (src instanceof TerrariaMeleeWeapon){
			String name = safe(((TerrariaMeleeWeapon) src).name(), null);
			if (name == null) name = terrariaName(((TerrariaMeleeWeapon) src).weaponKey());
			if (name != null) return name;
		} else if (src instanceof Char){
			String name = safe(((Char) src).name(), Messages.get(this, "src_character"));
			if (src instanceof Hero){
				KindOfWeapon weapon = ((Hero) src).belongings.attackingWeapon();
				if (weapon != null){
					String weaponName = safe(weapon.name(), Messages.get(this, "src_item"));
					name += " (" + weaponName + ")";
				}
			}
			return name;
		} else if (src instanceof Item){
			String name = safe(((Item) src).name(), null);
			if (name != null) return name;
		} else if (src instanceof Buff){
			String name = safe(((Buff) src).name(), null);
			if (name != null) return name;
		} else if (src instanceof Trap){
			String name = safe(((Trap) src).name(), null);
			if (name != null) return name;
		}

		//Blobs have localized names; everything else falls back to our own
		//localized source table rather than a raw Java class name.
		if (src instanceof Blob){
			String blobName = safe(Messages.get(src.getClass(), "name"), null);
			if (blobName != null) return blobName;
		}
		return specialLabel(src.getClass().getSimpleName());
	}

	private String specialLabel(String simpleName){
		if (simpleName != null && !simpleName.isEmpty()){
			String label = safe(Messages.get(this, "src_" + simpleName.toLowerCase(java.util.Locale.ROOT)), null);
			if (label != null) return label;
		}
		return Messages.get(this, "src_other");
	}

	private String terrariaName(String key){
		if (key == null) return null;
		String name = safe(Messages.get("items.weapon.cast." + key + ".name"), null);
		if (name == null) name = safe(Messages.get("items.weapon.terraria." + key + ".name"), null);
		return name;
	}

	private String safe(String message, String fallback){
		if (message == null || message.isEmpty() || message.startsWith("!!!")) return fallback;
		return message;
	}

	private String sourceKey(Object src){
		if (src == null) return "unknown";
		String key = src instanceof Class ? ((Class<?>)src).getName() : src.getClass().getName();
		if (src instanceof TerrariaMagicDamage){
			String weapon = ((TerrariaMagicDamage) src).weaponKey;
			if (weapon != null) key += ":" + weapon;
		} else if (src instanceof TerrariaPhysicalDamage){
			String weapon = ((TerrariaPhysicalDamage) src).weaponKey;
			if (weapon != null) key += ":" + weapon;
		} else if (src instanceof TerrariaCastWeapon){
			String weapon = ((TerrariaCastWeapon) src).weaponKey();
			if (weapon != null) key += ":" + weapon;
		} else if (src instanceof TerrariaMeleeWeapon){
			String weapon = ((TerrariaMeleeWeapon) src).weaponKey();
			if (weapon != null) key += ":" + weapon;
		} else if (src instanceof Hero){
			KindOfWeapon weapon = ((Hero) src).belongings.attackingWeapon();
			if (weapon != null){
				key += ":" + weapon.getClass().getName();
				if (weapon instanceof TerrariaMeleeWeapon){
					key += ":" + ((TerrariaMeleeWeapon) weapon).weaponKey();
				} else if (weapon instanceof TerrariaCastWeapon){
					key += ":" + ((TerrariaCastWeapon) weapon).weaponKey();
				}
			}
		}
		return key;
	}

	private static final String HIT_KEYS = "adapt_hit_keys";
	private static final String HIT_LEVELS = "adapt_hit_levels";
	private static final String HIT_LABELS = "adapt_hit_labels";
	private static final String DEF_KEYS = "adapt_def_keys";
	private static final String DEF_LEVELS = "adapt_def_levels";
	private static final String DEF_LABELS = "adapt_def_labels";
	private static final String ATK_KEYS = "adapt_atk_keys";
	private static final String ATK_LEVELS = "adapt_atk_levels";
	private static final String ATK_LABELS = "adapt_atk_labels";
	private static final String EQUIP_KEYS = "adapt_equip_keys";
	private static final String EQUIP_LEVELS = "adapt_equip_levels";
	private static final String EQUIP_LABELS = "adapt_equip_labels";
	private static final String EFFECT_KEYS = "adapt_effect_keys";
	private static final String EFFECT_LEVELS = "adapt_effect_levels";
	private static final String EFFECT_LABELS = "adapt_effect_labels";

	private void storeMap(Bundle bundle, String keysKey, String levelsKey, String labelsKey,
			HashMap<String, Integer> levels, HashMap<String, String> labels){
		String[] keys = levels.keySet().toArray(new String[0]);
		int[] values = new int[keys.length];
		String[] names = new String[keys.length];
		for (int i = 0; i < keys.length; i++){
			values[i] = levels.get(keys[i]);
			names[i] = labels.getOrDefault(keys[i], keys[i]);
		}
		bundle.put(keysKey, keys);
		bundle.put(levelsKey, values);
		bundle.put(labelsKey, names);
	}

	private void restoreMap(Bundle bundle, String keysKey, String levelsKey, String labelsKey,
			HashMap<String, Integer> levels, HashMap<String, String> labels){
		String[] keys = bundle.getStringArray(keysKey);
		int[] values = bundle.getIntArray(levelsKey);
		String[] names = bundle.getStringArray(labelsKey);
		if (keys != null && values != null){
			for (int i = 0; i < Math.min(keys.length, values.length); i++){
				levels.put(keys[i], values[i]);
				if (names != null && i < names.length) labels.put(keys[i], names[i]);
			}
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		storeMap(bundle, HIT_KEYS, HIT_LEVELS, HIT_LABELS, hit, hitLabels);
		storeMap(bundle, DEF_KEYS, DEF_LEVELS, DEF_LABELS, defense, defenseLabels);
		storeMap(bundle, ATK_KEYS, ATK_LEVELS, ATK_LABELS, attack, attackLabels);
		storeMap(bundle, EQUIP_KEYS, EQUIP_LEVELS, EQUIP_LABELS, equipment, equipmentLabels);
		storeMap(bundle, EFFECT_KEYS, EFFECT_LEVELS, EFFECT_LABELS, effects, effectLabels);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		restoreMap(bundle, HIT_KEYS, HIT_LEVELS, HIT_LABELS, hit, hitLabels);
		restoreMap(bundle, DEF_KEYS, DEF_LEVELS, DEF_LABELS, defense, defenseLabels);
		restoreMap(bundle, ATK_KEYS, ATK_LEVELS, ATK_LABELS, attack, attackLabels);
		restoreMap(bundle, EQUIP_KEYS, EQUIP_LEVELS, EQUIP_LABELS, equipment, equipmentLabels);
		restoreMap(bundle, EFFECT_KEYS, EFFECT_LEVELS, EFFECT_LABELS, effects, effectLabels);
	}
}
