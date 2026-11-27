package com.isworkshop.gruereborn.difficulty;

import com.isworkshop.gruereborn.config.GrueConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class MultiplayerPressure {
    private MultiplayerPressure() {
    }

    public static Snapshot around(ServerPlayer target, ServerLevel level) {
        if (!GrueConfig.multiplayerScalingEnabled()) {
            return Snapshot.SOLO;
        }

        double radiusSqr = GrueConfig.multiplayerPressureRadius() * GrueConfig.multiplayerPressureRadius();
        int nearbyAllies = 0;
        for (ServerPlayer other : level.players()) {
            if (other == target || !other.isAlive() || other.isSpectator()) {
                continue;
            }
            if (other.distanceToSqr(target) <= radiusSqr) {
                nearbyAllies++;
            }
        }

        if (nearbyAllies <= 0) {
            return Snapshot.SOLO;
        }

        double speed = Math.min(
                GrueConfig.multiplayerMaxSpeedMultiplier(),
                1.0D + nearbyAllies * GrueConfig.multiplayerSpeedPerExtraPlayer()
        );
        double reposition = Math.max(
                GrueConfig.multiplayerMinRepositionMultiplier(),
                1.0D - nearbyAllies * GrueConfig.multiplayerRepositionReductionPerExtraPlayer()
        );
        return new Snapshot(nearbyAllies, speed, reposition);
    }

    public record Snapshot(int nearbyAllies, double speedMultiplier, double repositionIntervalMultiplier) {
        private static final Snapshot SOLO = new Snapshot(0, 1.0D, 1.0D);
    }
}
