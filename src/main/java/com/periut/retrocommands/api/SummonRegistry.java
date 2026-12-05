package com.periut.retrocommands.api;

import com.periut.retroapi.mixin.entity.EntityRegistryAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/** Old Retro Commands hook for a custom {@code /summon} factory; RetroAPI's {@code /summon} asks it first. */
public class SummonRegistry {
    private static final Map<Class<? extends Entity>, SummonCommand> entityFactories = new HashMap<>();

    /** {@code param_desc} described the extra parameters in the old help text; RetroAPI's /summon has none. */
    public static void add(Class<? extends Entity> entity, SummonCommand cmd, String param_desc) {
        entityFactories.put(entity, cmd);
    }

    public static Entity create(Class<? extends Entity> entityClass, World level, PosParse pos, String[] param) {
        SummonCommand entityConstructor = entityFactories.get(entityClass);
        return entityConstructor == null ? null : entityConstructor.create(level, pos, param);
    }

    /** For RetroAPI's {@code /summon}: the registered factory for a vanilla entity id, or null. */
    public static Entity create(String entityId, World world, double x, double y, double z) {
        if (entityFactories.isEmpty()) return null;
        Class<? extends Entity> entityClass = EntityRegistryAccessor.retroapi$getIdToClass().get(entityId);
        // Old factories were handed the command line split on spaces; there are no extra parameters now.
        return entityClass == null ? null : create(entityClass, world, new PosParse(x, y, z), new String[] {"summon", entityId});
    }
}
