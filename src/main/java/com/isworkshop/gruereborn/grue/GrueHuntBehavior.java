package com.isworkshop.gruereborn.grue;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.PlayerDarknessState;
import com.isworkshop.gruereborn.difficulty.MultiplayerPressure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.isworkshop.gruereborn.entity.GrueEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

final class GrueHuntBehavior {
    private static final int REPOSITION_ATTEMPTS = 12;

    private GrueHuntBehavior() {
    }

    static boolean tick(
            ServerPlayer player,
            ServerLevel level,
            GrueEntity grue,
            PlayerDarknessState state,
            long gameTick
    ) {
        GrueHuntProfile profile = ensureProfile(state);
        grue.getNavigation().stop();
        grue.setDeltaMovement(Vec3.ZERO);

        boolean watched = GrueConfig.gazeFreezeEnabled() && isGrueObserved(player, level, grue);
        boolean holdingTorch = isHoldingTorch(player);
        Vec3 playerMotion = player.getDeltaMovement();
        sampleAdaptation(state, holdingTorch, watched, playerMotion);
        sampleAntiCheese(state, player, level, playerMotion);

        AntiCheeseSnapshot antiCheese = antiCheeseSnapshot(state);
        if (watched && !antiCheese.active()) {
            facePlayer(grue, player);
            return true;
        }

        AdaptationSnapshot adaptation = adaptationSnapshot(state);
        MultiplayerPressure.Snapshot multiplayerPressure = MultiplayerPressure.around(player, level);
        double distance = Math.sqrt(grue.distanceToSqr(player));
        double rushDistance = GrueConfig.rushDistance() * rushDistanceMultiplier(profile);

        if (distance > rushDistance && state.isGrueRepositionDue(gameTick)) {
            repositionForPlayerPattern(player, level, grue, adaptation, antiCheese, playerMotion);
            scheduleNextReposition(state, gameTick, profile, adaptation, antiCheese, holdingTorch, multiplayerPressure);
            facePlayer(grue, player);
            return false;
        }

        double baseStep = distance <= rushDistance
                ? GrueConfig.rushStepDistance()
                : GrueConfig.stalkStepDistance();
        double step = baseStep
                * speedMultiplier(profile)
                * GrueConfig.difficultySpeedMultiplier()
                * multiplayerPressure.speedMultiplier()
                * adaptiveSpeedMultiplier(adaptation, holdingTorch)
                * antiCheeseSpeedMultiplier(antiCheese);

        if (tryStepTowardPlayer(player, level, grue, step)) {
            facePlayer(grue, player);
            return false;
        }

        if (state.isGrueRepositionDue(gameTick)) {
            repositionForPlayerPattern(player, level, grue, adaptation, antiCheese, playerMotion);
            scheduleNextReposition(state, gameTick, profile, adaptation, antiCheese, holdingTorch, multiplayerPressure);
        }
        return false;
    }

    static void onSpawn(PlayerDarknessState state, long gameTick) {
        GrueHuntProfile profile = ensureProfile(state);
        state.grueAdaptationState().reset();
        state.grueAntiCheeseState().reset();
        scheduleNextReposition(state, gameTick, profile, AdaptationSnapshot.NONE, AntiCheeseSnapshot.NONE, false, new MultiplayerPressure.Snapshot(0, 1.0D, 1.0D));
    }

    private static void sampleAdaptation(
            PlayerDarknessState state,
            boolean holdingTorch,
            boolean watched,
            Vec3 playerMotion
    ) {
        if (!GrueConfig.adaptiveHuntEnabled()) {
            return;
        }
        state.grueAdaptationState().sample(holdingTorch, watched, playerMotion.x, playerMotion.z);
    }


    private static void sampleAntiCheese(
            PlayerDarknessState state,
            ServerPlayer player,
            ServerLevel level,
            Vec3 playerMotion
    ) {
        if (!GrueConfig.antiCheeseEnabled()) {
            return;
        }

        BlockPos feet = player.blockPosition();
        double horizontalSpeedSqr = playerMotion.x * playerMotion.x + playerMotion.z * playerMotion.z;
        boolean stationary = horizontalSpeedSqr < 0.0025D;
        int blockLight = level.getBrightness(LightLayer.BLOCK, feet);
        boolean lightEdgeCamp = stationary
                && blockLight > GrueConfig.triggerLightLevel()
                && blockLight < GrueConfig.safeLightLevel();
        boolean pillar = stationary && isOneByOnePillar(level, feet);
        boolean confined = stationary && countWalkableHorizontalExits(level, feet) <= 1;
        state.grueAntiCheeseState().sample(lightEdgeCamp, pillar, confined);
    }

    private static AntiCheeseSnapshot antiCheeseSnapshot(PlayerDarknessState state) {
        if (!GrueConfig.antiCheeseEnabled()) {
            return AntiCheeseSnapshot.NONE;
        }

        GrueAntiCheeseState telemetry = state.grueAntiCheeseState();
        if (!telemetry.hasMinimumSamples(GrueConfig.antiCheeseMinSamples())) {
            return AntiCheeseSnapshot.NONE;
        }

        return new AntiCheeseSnapshot(
                telemetry.lightEdgeCampRatio() >= GrueConfig.lightEdgeCampRatio(),
                telemetry.pillarRatio() >= GrueConfig.pillarRatio(),
                telemetry.confinedRatio() >= GrueConfig.confinedRatio()
        );
    }

    static boolean antiCheesePressureActive(PlayerDarknessState state) {
        return antiCheeseSnapshot(state).active();
    }

    private static double antiCheeseSpeedMultiplier(AntiCheeseSnapshot snapshot) {
        return snapshot.active() ? GrueConfig.antiCheeseSpeedMultiplier() : 1.0D;
    }

    private static boolean isOneByOnePillar(ServerLevel level, BlockPos feet) {
        if (level.isEmptyBlock(feet.below())) {
            return false;
        }

        int unsupportedNeighbors = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                BlockPos neighborSupport = feet.offset(dx, -1, dz);
                if (level.isEmptyBlock(neighborSupport)) {
                    unsupportedNeighbors++;
                }
            }
        }
        return unsupportedNeighbors >= 7;
    }

    private static int countWalkableHorizontalExits(ServerLevel level, BlockPos feet) {
        int exits = 0;
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] direction : directions) {
            BlockPos candidate = feet.offset(direction[0], 0, direction[1]);
            if (isBodySpaceClear(level, candidate)) {
                exits++;
            }
        }
        return exits;
    }

    private static AdaptationSnapshot adaptationSnapshot(PlayerDarknessState state) {
        if (!GrueConfig.adaptiveHuntEnabled()) {
            return AdaptationSnapshot.NONE;
        }

        GrueAdaptationState telemetry = state.grueAdaptationState();
        if (!telemetry.hasMinimumSamples(GrueConfig.adaptationMinSamples())) {
            return AdaptationSnapshot.NONE;
        }

        boolean torchAware = telemetry.torchRatio() >= GrueConfig.torchAwarenessRatio();
        boolean lookBackAware = telemetry.watchedRatio() >= GrueConfig.lookBackAwarenessRatio();
        boolean straightRunner = telemetry.hasMeaningfulMovement()
                && telemetry.straightMovementRatio() >= GrueConfig.straightEscapeRatio();
        return new AdaptationSnapshot(torchAware, lookBackAware, straightRunner);
    }

    private static double adaptiveSpeedMultiplier(AdaptationSnapshot adaptation, boolean holdingTorch) {
        if (!adaptation.torchAware()) {
            return 1.0D;
        }
        return holdingTorch
                ? GrueConfig.torchPatienceSpeedMultiplier()
                : GrueConfig.torchReleaseSpeedMultiplier();
    }

    private static void repositionForPlayerPattern(
            ServerPlayer player,
            ServerLevel level,
            GrueEntity grue,
            AdaptationSnapshot adaptation,
            AntiCheeseSnapshot antiCheese,
            Vec3 playerMotion
    ) {
        BlockPos position = null;

        if (antiCheese.pillar() || antiCheese.confined()) {
            position = GrueSpawnPositions.findSideOfPlayer(
                    player,
                    level,
                    GrueConfig.repositionMinDistance(),
                    GrueConfig.repositionMaxDistance(),
                    REPOSITION_ATTEMPTS,
                    GrueConfig.antiCheeseSideBiasDegrees()
            );
        }

        if (position == null && adaptation.straightRunner()) {
            position = GrueSpawnPositions.findMovementIntercept(
                    player,
                    level,
                    playerMotion.x,
                    playerMotion.z,
                    GrueConfig.interceptLeadDistance(),
                    GrueConfig.interceptLateralDistance(),
                    REPOSITION_ATTEMPTS
            );
        }

        if (position == null && adaptation.lookBackAware()) {
            position = GrueSpawnPositions.findSideOfPlayer(
                    player,
                    level,
                    GrueConfig.repositionMinDistance(),
                    GrueConfig.repositionMaxDistance(),
                    REPOSITION_ATTEMPTS,
                    GrueConfig.sideRepositionYawSpreadDegrees()
            );
        }

        if (position == null) {
            position = GrueSpawnPositions.findBehindPlayer(
                    player,
                    level,
                    GrueConfig.repositionMinDistance(),
                    GrueConfig.repositionMaxDistance(),
                    REPOSITION_ATTEMPTS,
                    50.0D
            );
        }

        teleportIfClear(level, grue, position);
    }

    private static void teleportIfClear(ServerLevel level, GrueEntity grue, BlockPos position) {
        if (position == null) {
            return;
        }

        double oldX = grue.getX();
        double oldY = grue.getY();
        double oldZ = grue.getZ();
        grue.setPos(position.getX() + 0.5D, position.getY(), position.getZ() + 0.5D);
        if (!level.noCollision(grue, grue.getBoundingBox())) {
            grue.setPos(oldX, oldY, oldZ);
        }
    }

    private static boolean isHoldingTorch(ServerPlayer player) {
        return isTorch(player.getMainHandItem()) || isTorch(player.getOffhandItem());
    }

    private static boolean isTorch(ItemStack stack) {
        return stack.is(Items.TORCH)
                || stack.is(Items.SOUL_TORCH)
                || stack.is(Items.REDSTONE_TORCH);
    }

    private static GrueHuntProfile ensureProfile(PlayerDarknessState state) {
        GrueHuntProfile current = state.grueHuntProfile();
        if (current != null) {
            return current;
        }

        GrueHuntProfile selected = GrueConfig.behaviorProfilesEnabled()
                ? GrueHuntProfile.randomWeighted(
                        GrueConfig.stalkerWeight(),
                        GrueConfig.hunterWeight(),
                        GrueConfig.watcherWeight()
                )
                : GrueHuntProfile.STALKER;
        state.setGrueHuntProfile(selected);
        return selected;
    }

    private static double speedMultiplier(GrueHuntProfile profile) {
        return switch (profile) {
            case STALKER -> GrueConfig.stalkerSpeedMultiplier();
            case HUNTER -> GrueConfig.hunterSpeedMultiplier();
            case WATCHER -> GrueConfig.watcherSpeedMultiplier();
        };
    }

    private static double rushDistanceMultiplier(GrueHuntProfile profile) {
        return switch (profile) {
            case STALKER -> GrueConfig.stalkerRushDistanceMultiplier();
            case HUNTER -> GrueConfig.hunterRushDistanceMultiplier();
            case WATCHER -> GrueConfig.watcherRushDistanceMultiplier();
        };
    }

    private static double repositionIntervalMultiplier(GrueHuntProfile profile) {
        return switch (profile) {
            case STALKER -> GrueConfig.stalkerRepositionIntervalMultiplier();
            case HUNTER -> GrueConfig.hunterRepositionIntervalMultiplier();
            case WATCHER -> GrueConfig.watcherRepositionIntervalMultiplier();
        };
    }

    private static boolean isGrueObserved(ServerPlayer target, ServerLevel level, GrueEntity grue) {
        if (isPlayerLookingAtGrue(target, grue)) {
            return true;
        }
        if (!GrueConfig.effectiveMultiplayerAlliesCanFreezeGrue()) {
            return false;
        }
        double radiusSqr = GrueConfig.multiplayerPressureRadius() * GrueConfig.multiplayerPressureRadius();
        for (ServerPlayer other : level.players()) {
            if (other == target || !other.isAlive() || other.isSpectator()) {
                continue;
            }
            if (other.distanceToSqr(target) <= radiusSqr && isPlayerLookingAtGrue(other, grue)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPlayerLookingAtGrue(ServerPlayer player, GrueEntity grue) {
        Vec3 eye = player.getEyePosition();
        Vec3 target = grue.getBoundingBox().getCenter();
        Vec3 toGrue = target.subtract(eye);
        double lengthSqr = toGrue.lengthSqr();
        if (lengthSqr < 1.0E-6D) {
            return true;
        }

        double dot = player.getLookAngle().normalize().dot(toGrue.normalize());
        return dot >= GrueConfig.gazeFreezeDotThreshold() && player.hasLineOfSight(grue);
    }

    private static boolean tryStepTowardPlayer(
            ServerPlayer player,
            ServerLevel level,
            GrueEntity grue,
            double requestedStep
    ) {
        Vec3 current = grue.position();
        Vec3 horizontal = new Vec3(
                player.getX() - current.x,
                0.0D,
                player.getZ() - current.z
        );

        double horizontalDistance = horizontal.length();
        if (horizontalDistance < 0.05D || requestedStep <= 0.0D) {
            return false;
        }

        double step = Math.min(requestedStep, horizontalDistance);
        Vec3 movement = horizontal.normalize().scale(step);

        double candidateX = current.x + movement.x;
        double candidateZ = current.z + movement.z;
        BlockPos candidateBlock = BlockPos.containing(candidateX, current.y, candidateZ);

        for (int yOffset = -1; yOffset <= 1; yOffset++) {
            BlockPos position = candidateBlock.offset(0, yOffset, 0);

            if (!isBodySpaceClear(level, position)) {
                continue;
            }

            double oldX = grue.getX();
            double oldY = grue.getY();
            double oldZ = grue.getZ();

            grue.setPos(candidateX, position.getY(), candidateZ);

            if (level.noCollision(grue, grue.getBoundingBox())) {
                return true;
            }

            grue.setPos(oldX, oldY, oldZ);
        }

        return false;
    }

    private static boolean isBodySpaceClear(ServerLevel level, BlockPos position) {
        return level.isEmptyBlock(position)
                && level.isEmptyBlock(position.above())
                && level.isEmptyBlock(position.above(2))
                && !level.isEmptyBlock(position.below());
    }

    private static void facePlayer(GrueEntity grue, ServerPlayer player) {
        double x = player.getX() - grue.getX();
        double z = player.getZ() - grue.getZ();
        float yaw = (float) (Math.toDegrees(Math.atan2(z, x)) - 90.0D);
        grue.setYRot(yaw);
        grue.setYHeadRot(yaw);
    }

    private static void scheduleNextReposition(
            PlayerDarknessState state,
            long gameTick,
            GrueHuntProfile profile,
            AdaptationSnapshot adaptation,
            AntiCheeseSnapshot antiCheese,
            boolean holdingTorch,
            MultiplayerPressure.Snapshot multiplayerPressure
    ) {
        double adaptationMultiplier = 1.0D;
        if (adaptation.lookBackAware()) {
            adaptationMultiplier *= GrueConfig.lookBackRepositionIntervalMultiplier();
        }
        if (adaptation.straightRunner()) {
            adaptationMultiplier *= GrueConfig.straightRunnerRepositionIntervalMultiplier();
        }
        if (adaptation.torchAware() && holdingTorch) {
            adaptationMultiplier *= 1.35D;
        }
        if (antiCheese.active()) {
            adaptationMultiplier *= GrueConfig.antiCheeseRepositionIntervalMultiplier();
        }

        double multiplier = repositionIntervalMultiplier(profile)
                * GrueConfig.difficultyRepositionIntervalMultiplier()
                * multiplayerPressure.repositionIntervalMultiplier()
                * adaptationMultiplier;
        int min = scaledInterval(GrueConfig.repositionMinIntervalTicks(), multiplier);
        int max = Math.max(min, scaledInterval(GrueConfig.repositionMaxIntervalTicks(), multiplier));
        int delay = min == max ? min : ThreadLocalRandom.current().nextInt(min, max + 1);
        state.scheduleNextGrueReposition(gameTick, delay);
    }

    private static int scaledInterval(int ticks, double multiplier) {
        return Math.max(1, (int) Math.round(ticks * multiplier));
    }

    private record AdaptationSnapshot(boolean torchAware, boolean lookBackAware, boolean straightRunner) {
        private static final AdaptationSnapshot NONE = new AdaptationSnapshot(false, false, false);
    }

    private record AntiCheeseSnapshot(boolean lightEdgeCamp, boolean pillar, boolean confined) {
        private static final AntiCheeseSnapshot NONE = new AntiCheeseSnapshot(false, false, false);

        private boolean active() {
            return lightEdgeCamp || pillar || confined;
        }
    }
}
