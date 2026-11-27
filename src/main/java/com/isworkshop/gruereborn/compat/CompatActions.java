package com.isworkshop.gruereborn.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import com.isworkshop.gruereborn.damage.GrueDamageTypes;

/** Minecraft 1.21.1 implementation of operations that differ between game versions. */
public final class CompatActions {
    private CompatActions() {
    }

    public static ResourceLocation resourceId(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    public static void killPlayer(ServerPlayer player, ServerLevel level, Entity grue) {
        player.hurt(level.damageSources().source(GrueDamageTypes.GRUE, grue), Float.MAX_VALUE);
    }
}
