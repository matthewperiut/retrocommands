package com.periut.retroapi.stationapi;

import com.periut.retroapi.compat.StationBridge;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.modificationstation.stationapi.api.registry.ItemRegistry;
import net.modificationstation.stationapi.api.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Stand-in for RetroAPI's StationAPI bridge: same bodies, only the methods commands use. */
public final class StationBridgeImpl implements StationBridge {
	@Override
	public List<String> dimensionIds() {
		return StationDimensionBridge.ids();
	}

	@Override
	public boolean switchDimension(PlayerEntity player, String identifier) {
		return StationDimensionBridge.switchTo(player, identifier);
	}

	@Override
	public String dimensionIdentifier(int serialId) {
		return StationDimensionBridge.identifierOf(serialId);
	}

	@Override
	public List<String> itemIdentifiers() {
		List<String> ids = new ArrayList<>();
		for (Identifier id : ItemRegistry.INSTANCE.getIds()) {
			ids.add(id.namespace.toString() + ":" + id.path);
		}
		return ids;
	}

	@Override
	public int itemId(String identifier) {
		Identifier id = Identifier.tryParse(identifier);
		return id == null ? -1 : ItemRegistry.INSTANCE.getOrEmpty(id).map(item -> item.id).orElse(-1);
	}

	@Override
	public String itemIdentifier(Item item) {
		Identifier id = ItemRegistry.INSTANCE.getId(item);
		return id == null ? null : id.namespace.toString() + ":" + id.path;
	}
}
