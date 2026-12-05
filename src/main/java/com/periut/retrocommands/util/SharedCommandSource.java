package com.periut.retrocommands.util;

import com.periut.retroapi.commands.RetroCommandSource;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;

/** Old Retro Commands command source; now a view of RetroAPI's {@link RetroCommandSource}. */
public class SharedCommandSource {
    private final Object actualSource;

    public SharedCommandSource(Object source) {
        this.actualSource = source;
    }

    public void sendFeedback(String feedback) {
        if (actualSource instanceof RetroCommandSource source) source.sendFeedback(feedback);
    }

    public String getName() {
        if (actualSource instanceof RetroCommandSource source) return source.getName();
        return actualSource instanceof PlayerEntity player ? player.name : "unknown";
    }

    public PlayerEntity getPlayer() {
        if (actualSource instanceof RetroCommandSource source) return source.getPlayer();
        return actualSource instanceof PlayerEntity player ? player : null;
    }

    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }
}
