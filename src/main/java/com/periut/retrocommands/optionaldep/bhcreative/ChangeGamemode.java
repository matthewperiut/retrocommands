package com.periut.retrocommands.optionaldep.bhcreative;

import net.minecraft.entity.player.PlayerEntity;

public class ChangeGamemode {
    public static void set(PlayerEntity player, boolean creative) {
        try {
            player.getClass().getMethod("creative_setCreative", boolean.class).invoke(player, creative);
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }
}
