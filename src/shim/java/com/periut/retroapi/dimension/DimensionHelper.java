package com.periut.retroapi.dimension;

import com.periut.retroapi.RetroAPI;
import com.periut.retroapi.compat.StationBridges;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.dimension.PortalForcer;

/**
 * Stand-in. RetroAPI moves players between dimensions itself; Retro Commands on its own never could,
 * and still leaves it to StationAPI when that is installed.
 */
public final class DimensionHelper {
	private DimensionHelper() {}

	public static void switchToDimensionId(PlayerEntity player, int target, double scale, PortalForcer travelAgent) {
		if (player.dimensionId == target) return;
		if (FabricLoader.getInstance().isModLoaded("stationapi")) {
			String identifier = StationBridges.get().dimensionIdentifier(target);
			if (identifier != null && StationBridges.get().switchDimension(player, identifier)) return;
		}
		RetroAPI.LOGGER.warn("Changing dimension by command needs RetroAPI or StationAPI installed");
	}
}
