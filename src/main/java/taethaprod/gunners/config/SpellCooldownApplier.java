package taethaprod.gunners.config;

import net.minecraft.util.Identifier;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.SpellRegistry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Patches Spell Engine registry at server start to inject cooldowns from our config,
 * so the client sees correct cooldown_duration and renders the bar.
 */
public class SpellCooldownApplier {
    private static final Identifier PISTOL = new Identifier("gunners", "pistol");
    private static final Identifier SNIPER = new Identifier("gunners", "sniper_rifle");
    private static final Identifier ANCHOR = new Identifier("gunners", "anchor");
    private static final Identifier ANCHOR_TELEPORT = new Identifier("gunners", "anchor_teleport");

    public static void applyServer() {
        Map<Identifier, ?> spells = getRegistryMap();
        if (spells == null) return;
        applyInternal(spells);
    }

    public static void applyClient() {
        Map<Identifier, ?> spells = getRegistryMap();
        if (spells == null) return;
        applyInternal(spells);
    }

    @SuppressWarnings("unchecked")
    private static Map<Identifier, ?> getRegistryMap() {
        try {
            Field spellsField = SpellRegistry.class.getDeclaredField("spells");
            spellsField.setAccessible(true);
            return (Map<Identifier, ?>) spellsField.get(null);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void applyInternal(Map<Identifier, ?> spells) {
        var cfg = GunnersConfig.INSTANCE.guns;
        setCooldown(spells, PISTOL, cfg.pistol.spellCooldownSeconds);
        setCooldown(spells, SNIPER, cfg.sniper.spellCooldownSeconds);
        var anchor = GunnersConfig.INSTANCE.anchor;
        setCooldown(spells, ANCHOR, anchor.mainCooldownSeconds);
        setCooldown(spells, ANCHOR_TELEPORT, anchor.teleportCooldownSeconds);
    }

    private static void setCooldown(Map<Identifier, ?> spells, Identifier id, int seconds) {
        Object entry = spells.get(id);
        Spell spell = extractSpell(entry);
        if (spell == null) return;
        if (spell.cost != null) {
            spell.cost.cooldown_duration = seconds;
        }
    }

    /**
     * Spell Engine switched to storing SpellEntry objects in the registry map.
     * Handle both direct Spell and SpellEntry via reflection without depending
     * on internal classes.
     */
    private static Spell extractSpell(Object entry) {
        if (entry == null) return null;
        if (entry instanceof Spell spell) {
            return spell;
        }
        Class<?> cls = entry.getClass();
        // Try public field "spell"
        try {
            Field f = cls.getDeclaredField("spell");
            f.setAccessible(true);
            Object val = f.get(entry);
            if (val instanceof Spell s) return s;
        } catch (Exception ignored) {
        }
        // Try getter getSpell()
        try {
            Method m = cls.getMethod("getSpell");
            Object val = m.invoke(entry);
            if (val instanceof Spell s) return s;
        } catch (Exception ignored) {
        }
        return null;
    }
}
