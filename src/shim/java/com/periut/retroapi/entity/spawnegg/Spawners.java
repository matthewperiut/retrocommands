package com.periut.retroapi.entity.spawnegg;

import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.world.World;

/** Stand-in: RetroAPI's version also syncs the change to clients; vanilla spawners need no more than this. */
public final class Spawners {
	private Spawners() {}

	public static boolean setMob(World world, int x, int y, int z, String entityId) {
		if (world == null || entityId == null || entityId.isEmpty()
			|| !(world.getBlockEntity(x, y, z) instanceof MobSpawnerBlockEntity spawner)) {
			return false;
		}
		spawner.setSpawnedEntityId(entityId);
		return true;
	}
}
