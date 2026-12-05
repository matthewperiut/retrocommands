package com.periut.retroapi.commands.argument;

import com.periut.retroapi.text.Translations;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityRegistry;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Human-readable entity names, of the sort modern Minecraft shows in {@code Summoned new Creeper}.
 *
 * <p>The item counterpart is {@link ItemNames}. Beta's lang file has no {@code entity.} keys, so:
 *
 * <ol>
 *   <li>{@link #translationKey a translation}, if a player or mod author supplied one;</li>
 *   <li>the identifier, spelled out: {@code zombie_pigman} becomes "Zombie Pigman", a modded
 *       {@code mymod:big_dog} becomes "Big Dog". This needs no lang file, so a dedicated server
 *       never comes up empty.</li>
 * </ol>
 *
 * <p><b>Writing your own.</b> The key is modern's {@code entity.<namespace>.<path>}, built from the
 * identifier rather than beta's CamelCase word: {@code entity.minecraft.zombie_pigman=Zombie Pigman}
 * renames the vanilla mob, {@code entity.mymod.big_dog=Rex} a modded one. Mod lang files are loaded
 * by {@code LangLoader} from {@code assets/<modid>/lang/en_US.lang}.
 */
public final class EntityNames {
    private EntityNames() {
    }

    /**
     * The name to show for a beta {@code EntityRegistry} id, e.g. {@code PrimedTnt} to "TNT"'s
     * translation or, failing that, "Tnt".
     */
    public static String displayName(final String betaId) {
        if (betaId == null || betaId.isEmpty()) {
            return "Entity";
        }

        final String translated = Translations.find(translationKey(betaId));
        if (translated != null) {
            return translated;
        }
        return ItemNames.spellOut(pathOf(betaId));
    }

    /**
     * The name to show for one entity in the world. A player is named by their own name, as modern
     * does and as beta's own messages do; anything else is named by its type.
     */
    public static String displayName(final Entity entity) {
        if (entity == null) {
            return "Entity";
        }
        if (entity instanceof PlayerEntity player) {
            return player.name;
        }
        return displayName(EntityRegistry.getId(entity));
    }

    /**
     * The lang key that names an entity: {@code entity.minecraft.creeper}, {@code entity.mymod.big_dog}.
     *
     * <p>Modern's shape, built from the identifier - so the key stays put when beta's own word for the
     * mob does not match it ({@code PigZombie} is {@code entity.minecraft.zombie_pigman}).
     */
    public static String translationKey(final String betaId) {
        final String vanilla = VanillaEntityIds.nameOf(betaId);
        if (vanilla != null) {
            return "entity." + VanillaEntityIds.NAMESPACE + "." + vanilla;
        }
        // A modded id is already an identifier, so its namespace is the one to key on. Anything with
        // no namespace at all is a beta word this table does not know - a mod that wrote straight into
        // EntityRegistry - and minecraft: is the only sensible namespace left for it.
        final int separator = betaId.indexOf(':');
        return separator < 0
            ? "entity." + VanillaEntityIds.NAMESPACE + "." + betaId
            : "entity." + betaId.substring(0, separator) + "." + betaId.substring(separator + 1);
    }

    /** The identifier path a name is spelled out from - {@code mymod:big_dog} to {@code big_dog}. */
    private static String pathOf(final String betaId) {
        final String vanilla = VanillaEntityIds.nameOf(betaId);
        if (vanilla != null) {
            return vanilla;
        }
        final int separator = betaId.indexOf(':');
        return separator < 0 ? betaId : betaId.substring(separator + 1);
    }
}
