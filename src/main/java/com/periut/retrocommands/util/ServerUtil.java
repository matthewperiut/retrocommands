package com.periut.retrocommands.util;

import com.periut.retroapi.commands.dimension.BareTravelAgent;
import com.periut.retroapi.dimension.DimensionHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;

import java.util.logging.Logger;

/**
 * Old Retro Commands server helpers; as before, only for code that runs on a dedicated server.
 * ponytail: tpa(), teleportPlayerToPos() and the informPlayer*() packet senders belonged to the old
 * command implementations and are not carried over; add them back if a mod turns out to call them.
 */
public class ServerUtil {
    public static Logger LOGGER = Logger.getLogger("Minecraft");

    public static MinecraftServer getServer() {
        return (MinecraftServer) FabricLoader.getInstance().getGameInstance();
    }

    public static PlayerManager getConnectionManager() {
        return getServer().playerManager;
    }

    public static void sendFeedbackAndLog(String user, String message) {
        String str = user + ": " + message;
        getConnectionManager().broadcast("§7(" + str + ")");
        LOGGER.info(str);
    }

    public static String appendEnd(int start, String[] parameters) {
        StringBuilder joined = new StringBuilder();
        for (int i = start; i < parameters.length; i++) {
            joined.append(parameters[i]).append(" ");
        }
        return joined.toString();
    }

    public static boolean isOp(String name) {
        return getConnectionManager().isOperator(name);
    }

    public static void serverTeleport(PlayerEntity p, double x, double y, double z) {
        ((ServerPlayerEntity) p).networkHandler.teleport(x, y, z, p.yaw, p.pitch);
    }

    public static void teleportToPlayer(SharedCommandSource source, PlayerEntity player, String targetName) {
        PlayerEntity target = getConnectionManager().getPlayer(targetName);
        if (target == null) {
            source.sendFeedback("Can't find user " + targetName + ". No tp.");
            return;
        }
        DimensionHelper.switchToDimensionId(player, target.dimensionId, 1, new BareTravelAgent());
        serverTeleport(player, target.x, target.y, target.z);
        source.sendFeedback("Teleporting " + player.name + " to " + targetName + ".");
    }

    public static void teleportPlayerToPlayer(SharedCommandSource source, String playerName, String targetName) {
        PlayerEntity player = getConnectionManager().getPlayer(playerName);
        if (player == null) {
            source.sendFeedback("Can't find user " + playerName + ". No tp.");
            return;
        }
        teleportToPlayer(source, player, targetName);
    }
}
