package com.isworkshop.gruereborn.grue;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.PlayerDarknessState;
import com.isworkshop.gruereborn.darkness.ThreatPhase;
import com.isworkshop.gruereborn.entity.GrueEntity;
import com.isworkshop.gruereborn.registry.ModEntities;
import com.isworkshop.gruereborn.visual.GrueVisualEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

import java.util.concurrent.ThreadLocalRandom;

public final class ManifestationController {
    private static final int SPAWN_ATTEMPTS = 12;

    private ManifestationController() {
    }

    public static void tick(ServerPlayer player, ServerLevel level, PlayerDarknessState state, long gameTick) {
        GrueEntity manifestation = findTracked(player, state);
        if (manifestation != null) {
            GrueVisualEffects.tickManifestation((ServerLevel) manifestation.level(), manifestation);
            if (state.manifestationExpired(gameTick) || state.phase() == ThreatPhase.GRUE) {
                discard(state, manifestation);
            }
            return;
        }

        if (state.manifestationEntityId() != null) {
            state.clearManifestationEntityId();
        }

        if (!GrueConfig.manifestations()
                || (state.phase() != ThreatPhase.WATCHED && state.phase() != ThreatPhase.HUNTED)
                || !state.isManifestationDue(gameTick)) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        double chance = state.phase() == ThreatPhase.HUNTED ? 0.72D : 0.42D;
        if (random.nextDouble() > chance) {
            scheduleNext(state, gameTick, random);
            return;
        }

        BlockPos position = GrueSpawnPositions.findBehindPlayer(
                player,
                level,
                GrueConfig.manifestationMinDistance(),
                GrueConfig.manifestationMaxDistance(),
                SPAWN_ATTEMPTS,
                55.0D
        );
        if (position == null) {
            scheduleNext(state, gameTick, random);
            return;
        }

        GrueEntity apparition = new GrueEntity(ModEntities.GRUE.get(), level);
        apparition.setPos(position.getX() + 0.5D, position.getY(), position.getZ() + 0.5D);
        apparition.setApparition(true);
        apparition.setInvulnerable(true);
        apparition.setNoAi(true);
        apparition.setPersistenceRequired();
        apparition.setSilent(true);
        apparition.setTarget(null);
        facePlayer(apparition, player);

        if (!level.noCollision(apparition, apparition.getBoundingBox())) {
            scheduleNext(state, gameTick, random);
            return;
        }

        level.addFreshEntity(apparition);
        int duration = random.nextInt(
                GrueConfig.manifestationMinDurationTicks(),
                GrueConfig.manifestationMaxDurationTicks() + 1
        );
        state.setManifestationEntityId(apparition.getUUID(), gameTick + duration);
        scheduleNext(state, gameTick, random);

        level.playSound(
                null,
                apparition.getX(),
                apparition.getY(),
                apparition.getZ(),
                SoundEvents.ENDERMAN_STARE,
                SoundSource.AMBIENT,
                0.22F,
                0.58F + random.nextFloat() * 0.08F
        );
    }

    public static void onPhaseChanged(PlayerDarknessState state, long gameTick) {
        if (state.phase() == ThreatPhase.WATCHED || state.phase() == ThreatPhase.HUNTED) {
            int initialDelay = ThreadLocalRandom.current().nextInt(50, 121);
            state.scheduleNextManifestation(gameTick, initialDelay);
        } else {
            state.scheduleNextManifestation(gameTick, Integer.MAX_VALUE);
        }
    }

    public static void discardTracked(ServerPlayer player, PlayerDarknessState state) {
        GrueEntity manifestation = findTracked(player, state);
        if (manifestation != null) {
            discard(state, manifestation);
        } else {
            state.clearManifestationEntityId();
        }
    }

    private static GrueEntity findTracked(ServerPlayer player, PlayerDarknessState state) {
        if (state.manifestationEntityId() == null || player.getServer() == null) {
            return null;
        }

        for (ServerLevel serverLevel : player.getServer().getAllLevels()) {
            Entity entity = serverLevel.getEntity(state.manifestationEntityId());
            if (entity instanceof GrueEntity grue && grue.isApparition()) {
                return grue;
            }
        }
        return null;
    }

    private static void scheduleNext(PlayerDarknessState state, long gameTick, ThreadLocalRandom random) {
        int interval = random.nextInt(
                GrueConfig.effectiveManifestationMinIntervalTicks(),
                GrueConfig.effectiveManifestationMaxIntervalTicks() + 1
        );
        if (state.phase() == ThreatPhase.HUNTED) {
            interval = Math.max(50, (int) Math.round(interval * 0.70D));
        }
        state.scheduleNextManifestation(gameTick, interval);
    }

    private static void facePlayer(GrueEntity apparition, ServerPlayer player) {
        double dx = player.getX() - apparition.getX();
        double dz = player.getZ() - apparition.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        apparition.setYRot(yaw);
        apparition.setYHeadRot(yaw);
        apparition.setYBodyRot(yaw);
    }

    private static void discard(PlayerDarknessState state, GrueEntity manifestation) {
        if (manifestation.level() instanceof ServerLevel serverLevel) {
            GrueVisualEffects.dissolve(serverLevel, manifestation);
        }
        manifestation.discard();
        state.clearManifestationEntityId();
    }
}
