package com.isworkshop.gruereborn.grue;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.concurrent.ThreadLocalRandom;

final class GrueSpawnPositions {
    private static final int VERTICAL_SEARCH_RADIUS = 3;

    private GrueSpawnPositions() {
    }

    static BlockPos findBehindPlayer(
            ServerPlayer player,
            ServerLevel level,
            double minDistance,
            double maxDistance,
            int attempts,
            double yawSpreadDegrees
    ) {
        return findRelativeToYaw(
                player,
                level,
                player.getYRot() + 180.0D,
                minDistance,
                maxDistance,
                attempts,
                yawSpreadDegrees
        );
    }

    static BlockPos findSideOfPlayer(
            ServerPlayer player,
            ServerLevel level,
            double minDistance,
            double maxDistance,
            int attempts,
            double yawSpreadDegrees
    ) {
        double sideYaw = player.getYRot() + (ThreadLocalRandom.current().nextBoolean() ? 90.0D : -90.0D);
        return findRelativeToYaw(
                player,
                level,
                sideYaw,
                minDistance,
                maxDistance,
                attempts,
                yawSpreadDegrees
        );
    }

    static BlockPos findMovementIntercept(
            ServerPlayer player,
            ServerLevel level,
            double movementX,
            double movementZ,
            double leadDistance,
            double lateralDistance,
            int attempts
    ) {
        double movementLength = Math.hypot(movementX, movementZ);
        if (movementLength < 0.02D) {
            return null;
        }

        double directionX = movementX / movementLength;
        double directionZ = movementZ / movementLength;
        double rightX = -directionZ;
        double rightZ = directionX;
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int attempt = 0; attempt < attempts; attempt++) {
            double lead = random.nextDouble(leadDistance * 0.75D, Math.nextUp(leadDistance * 1.25D));
            double lateral = random.nextDouble(-lateralDistance, Math.nextUp(lateralDistance));
            double x = player.getX() + directionX * lead + rightX * lateral;
            double z = player.getZ() + directionZ * lead + rightZ * lateral;

            BlockPos position = findVerticalSpawn(level, x, player.getY(), z);
            if (position != null) {
                return position;
            }
        }
        return null;
    }

    private static BlockPos findRelativeToYaw(
            ServerPlayer player,
            ServerLevel level,
            double baseYawDegrees,
            double minDistance,
            double maxDistance,
            int attempts,
            double yawSpreadDegrees
    ) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int attempt = 0; attempt < attempts; attempt++) {
            double distance = random.nextDouble(minDistance, Math.nextUp(maxDistance));
            double angle = Math.toRadians(baseYawDegrees + random.nextDouble(-yawSpreadDegrees, yawSpreadDegrees));
            double x = player.getX() - Math.sin(angle) * distance;
            double z = player.getZ() + Math.cos(angle) * distance;

            BlockPos position = findVerticalSpawn(level, x, player.getY(), z);
            if (position != null) {
                return position;
            }
        }

        return null;
    }

    private static BlockPos findVerticalSpawn(ServerLevel level, double x, double y, double z) {
        for (int yOffset = -VERTICAL_SEARCH_RADIUS; yOffset <= VERTICAL_SEARCH_RADIUS; yOffset++) {
            BlockPos position = BlockPos.containing(x, y + yOffset, z);
            if (isSpawnable(level, position)) {
                return position;
            }
        }
        return null;
    }

    private static boolean isSpawnable(ServerLevel level, BlockPos position) {
        return level.isEmptyBlock(position)
                && level.isEmptyBlock(position.above())
                && level.isEmptyBlock(position.above(2))
                && !level.isEmptyBlock(position.below());
    }
}
