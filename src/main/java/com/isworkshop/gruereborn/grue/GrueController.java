package com.isworkshop.gruereborn.grue;

import com.isworkshop.gruereborn.compat.CompatActions;
import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.PlayerDarknessState;
import com.isworkshop.gruereborn.entity.GrueEntity;
import com.isworkshop.gruereborn.registry.ModEntities;
import com.isworkshop.gruereborn.visual.GrueVisualEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class GrueController {
    private static final int SPAWN_ATTEMPTS = 16;

    private GrueController() {
    }

    public static void tick(ServerPlayer player, ServerLevel level, PlayerDarknessState state) {
        GrueEntity grue = findTrackedGrue(player, state);

        if (grue != null && grue.level() != level) {
            discard(state, grue);
            grue = null;
        }

        if (grue == null) {
            state.clearGrueEntityId();
            grue = trySpawn(player, level);
            if (grue == null) {
                return;
            }
            state.setGrueEntityId(grue.getUUID());
            GrueHuntBehavior.onSpawn(state, level.getGameTime());
        }

        grue.setInvulnerable(true);
        grue.setTarget(null);

        if (state.isCaptureActive()) {
            GrueVisualEffects.tickReal(level, grue);
            if (GrueCaptureSequence.tick(player, level, grue, state, level.getGameTime())) {
                discard(state, grue);
            }
            return;
        }

        boolean watched = GrueHuntBehavior.tick(player, level, grue, state, level.getGameTime());
        GrueVisualEffects.tickReal(level, grue);

        double effectiveKillDistance = GrueHuntBehavior.antiCheesePressureActive(state)
                ? Math.max(
                        GrueConfig.killDistance(),
                        Math.min(8.0D, GrueConfig.antiCheesePressureReach() * GrueConfig.difficultyAntiCheesePressureMultiplier())
                )
                : GrueConfig.killDistance();
        double killDistanceSqr = effectiveKillDistance * effectiveKillDistance;
        if (!watched && grue.distanceToSqr(player) <= killDistanceSqr && grue.hasLineOfSight(player)) {
            if (!GrueCaptureSequence.tryBegin(player, level, grue, state, level.getGameTime())) {
                CompatActions.killPlayer(player, level, grue);
                discard(state, grue);
            }
        }
    }

    public static void discardTracked(ServerPlayer player, PlayerDarknessState state) {
        GrueEntity grue = findTrackedGrue(player, state);
        if (grue != null) {
            discard(state, grue);
        } else {
            state.clearGrueEntityId();
        }
    }

    private static GrueEntity findTrackedGrue(ServerPlayer player, PlayerDarknessState state) {
        if (state.grueEntityId() == null || player.getServer() == null) {
            return null;
        }

        for (ServerLevel serverLevel : player.getServer().getAllLevels()) {
            Entity entity = serverLevel.getEntity(state.grueEntityId());
            if (entity instanceof GrueEntity grue && !grue.isApparition()) {
                return grue;
            }
        }
        return null;
    }

    private static GrueEntity trySpawn(ServerPlayer player, ServerLevel level) {
        BlockPos position = GrueSpawnPositions.findBehindPlayer(
                player,
                level,
                GrueConfig.spawnMinDistance(),
                GrueConfig.spawnMaxDistance(),
                SPAWN_ATTEMPTS,
                65.0D
        );
        if (position == null) {
            return null;
        }

        GrueEntity grue = new GrueEntity(ModEntities.GRUE.get(), level);
        grue.setPos(position.getX() + 0.5D, position.getY(), position.getZ() + 0.5D);
        grue.setCustomName(Component.literal("Grue"));
        grue.setCustomNameVisible(false);
        grue.setApparition(false);
        grue.setInvulnerable(true);
        grue.setNoAi(true);
        grue.setPersistenceRequired();
        grue.setSilent(true);
        grue.setTarget(null);

        if (!level.noCollision(grue, grue.getBoundingBox())) {
            return null;
        }

        level.addFreshEntity(grue);
        return grue;
    }

    private static void discard(PlayerDarknessState state, GrueEntity grue) {
        if (grue.level() instanceof ServerLevel serverLevel) {
            GrueVisualEffects.dissolve(serverLevel, grue);
        }
        grue.discard();
        state.clearGrueEntityId();
        GrueCaptureSequence.cancel(state);
    }
}
