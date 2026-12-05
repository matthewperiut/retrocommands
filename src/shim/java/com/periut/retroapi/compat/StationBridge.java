package com.periut.retroapi.compat;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;

import java.util.List;

/** Stand-in: the part of RetroAPI's StationAPI seam that commands use. */
public interface StationBridge {
	List<String> dimensionIds();

	boolean switchDimension(PlayerEntity player, String identifier);

	String dimensionIdentifier(int serialId);

	List<String> itemIdentifiers();

	int itemId(String identifier);

	String itemIdentifier(Item item);
}
