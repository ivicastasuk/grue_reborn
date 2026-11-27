package com.isworkshop.gruereborn.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import com.isworkshop.gruereborn.damage.GrueDamageTypes;

/**
 * Minecraft 1.21.1-only runtime actions.
 *
 * <p>This class deliberately contains no reflection or cross-version fallbacks.
 * Grue Reborn now targets Minecraft 1.21.1 exclusively.</p>
 */
public final class CompatActions {
    private CompatActions() {
    }

    public static void killPlayer(ServerPlayer player, ServerLevel level, Entity grue) {
        player.hurt(level.damageSources().source(GrueDamageTypes.GRUE, grue), Float.MAX_VALUE);
    }
}
