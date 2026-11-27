package com.isworkshop.gruereborn.visual;

import com.isworkshop.gruereborn.config.GrueConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Server-side atmospheric particle layer used around the custom Grue model.
 *
 * <p>The model itself is rendered client-side. These particles add unstable
 * shadow wisps, flickering eyes and the dissolve effect without affecting
 * authoritative gameplay.</p>
 */
public final class GrueVisualEffects {
    private static final double EYE_HALF_SPACING = 0.13D;
    private static final double EYE_FORWARD_OFFSET = 0.31D;

    private GrueVisualEffects() {
    }

    public static void tickReal(ServerLevel level, Entity entity) {
        if (!GrueConfig.shadowVisuals()) {
            entity.setInvisible(false);
            return;
        }

        entity.setInvisible(false);
        renderShadowBody(level, entity, GrueConfig.realParticleDensity(), false);
        if (GrueConfig.glowingEyes()) {
            renderEyes(level, entity);
        }
    }

    public static void tickManifestation(ServerLevel level, Entity entity) {
        if (!GrueConfig.shadowVisuals()) {
            entity.setInvisible(false);
            return;
        }

        entity.setInvisible(false);
        renderShadowBody(level, entity, GrueConfig.manifestationParticleDensity(), true);
        if (GrueConfig.glowingEyes()) {
            renderEyes(level, entity);
        }
    }

    public static void dissolve(ServerLevel level, Entity entity) {
        if (!GrueConfig.shadowVisuals()) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        int count = GrueConfig.dissolveParticleCount();
        for (int i = 0; i < count; i++) {
            double y = entity.getY() + random.nextDouble(0.1D, 2.8D);
            double radius = random.nextDouble(0.05D, 0.55D);
            double angle = random.nextDouble(0.0D, Math.PI * 2.0D);
            double x = entity.getX() + Math.cos(angle) * radius;
            double z = entity.getZ() + Math.sin(angle) * radius;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 1, 0.03D, 0.05D, 0.03D, 0.01D);
            if ((i & 3) == 0) {
                level.sendParticles(ParticleTypes.ASH, x, y, z, 1, 0.02D, 0.04D, 0.02D, 0.005D);
            }
        }
    }

    private static void renderShadowBody(ServerLevel level, Entity entity, int density, boolean apparition) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        BlockPos position = entity.blockPosition();
        int light = level.getMaxLocalRawBrightness(position);
        double lightFactor = Math.max(0.25D, 1.0D - (light / 15.0D));
        int particles = Math.max(3, (int) Math.round(density * lightFactor));

        for (int i = 0; i < particles; i++) {
            double normalizedHeight = random.nextDouble();
            double y = entity.getY() + 0.08D + normalizedHeight * 2.82D;

            // Narrow at head/legs, slightly broader through chest and shoulders.
            double torsoCurve = Math.sin(normalizedHeight * Math.PI);
            double radius = 0.08D + torsoCurve * (apparition ? 0.30D : 0.38D);
            double angle = random.nextDouble(0.0D, Math.PI * 2.0D);
            double x = entity.getX() + Math.cos(angle) * random.nextDouble(0.0D, radius);
            double z = entity.getZ() + Math.sin(angle) * random.nextDouble(0.0D, radius);

            if (random.nextDouble() < 0.72D) {
                level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.015D, 0.025D, 0.015D, 0.001D);
            } else {
                level.sendParticles(ParticleTypes.ASH, x, y, z, 1, 0.02D, 0.03D, 0.02D, 0.002D);
            }
        }

        // Long arm-like wisps either side of the torso.
        if (random.nextBoolean()) {
            renderArmWisp(level, entity, -1.0D, apparition);
        }
        if (random.nextBoolean()) {
            renderArmWisp(level, entity, 1.0D, apparition);
        }
    }

    private static void renderArmWisp(ServerLevel level, Entity entity, double side, boolean apparition) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double yaw = Math.toRadians(entity.getYRot());
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);
        double reach = apparition ? 0.44D : 0.56D;

        double x = entity.getX() + rightX * side * reach + random.nextDouble(-0.05D, 0.05D);
        double y = entity.getY() + random.nextDouble(0.65D, 1.75D);
        double z = entity.getZ() + rightZ * side * reach + random.nextDouble(-0.05D, 0.05D);
        level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.02D, 0.05D, 0.02D, 0.002D);
    }

    private static void renderEyes(ServerLevel level, Entity entity) {
        // Emit only intermittently so the eyes flicker rather than looking like lamps.
        if ((level.getGameTime() & 1L) != 0L) {
            return;
        }

        double yaw = Math.toRadians(entity.getYRot());
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);

        double baseX = entity.getX() + forwardX * EYE_FORWARD_OFFSET;
        double baseZ = entity.getZ() + forwardZ * EYE_FORWARD_OFFSET;
        double y = entity.getEyeY() - 0.02D;

        level.sendParticles(
                ParticleTypes.END_ROD,
                baseX + rightX * EYE_HALF_SPACING,
                y,
                baseZ + rightZ * EYE_HALF_SPACING,
                1,
                0.0D,
                0.0D,
                0.0D,
                0.0D
        );
        level.sendParticles(
                ParticleTypes.END_ROD,
                baseX - rightX * EYE_HALF_SPACING,
                y,
                baseZ - rightZ * EYE_HALF_SPACING,
                1,
                0.0D,
                0.0D,
                0.0D,
                0.0D
        );
    }
}
