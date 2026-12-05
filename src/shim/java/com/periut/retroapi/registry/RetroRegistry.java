package com.periut.retroapi.registry;

import com.periut.retroapi.entity.EntityRegistration;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

import java.util.List;

/** Stand-in: without RetroAPI nothing is registered through it, so every lookup comes back empty. */
public final class RetroRegistry {
	private RetroRegistry() {}

	public static List<BlockRegistration> getBlocks() {
		return List.of();
	}

	public static BlockRegistration getBlockRegistration(Block block) {
		return null;
	}

	public static ItemRegistration getItemRegistration(Item item) {
		return null;
	}

	public static Item getItemByStringId(String id) {
		return null;
	}

	public static Block getBlockByStringId(String id) {
		return null;
	}

	public static List<String> getItemIdentifierStrings() {
		return List.of();
	}

	public static EntityRegistration getEntityByStringId(String id) {
		return null;
	}
}
