package com.isworkshop.gruereborn.ambience;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.PlayerDarknessState;
import com.isworkshop.gruereborn.darkness.ThreatPhase;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.concurrent.ThreadLocalRandom;

public final class AmbientSoundManager {
    private AmbientSoundManager() {
    }

    public static void tick(ServerPlayer player, ServerLevel level, PlayerDarknessState state, long gameTick) {
        if (!GrueConfig.ambientSounds() || state.phase() == ThreatPhase.DARK || state.phase() == ThreatPhase.GRUE) {
            return;
        }
        if (!state.isAmbientSoundDue(gameTick)) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        SoundProfile profile = chooseProfile(state.phase(), random);
        if (profile == null) {
            return;
        }

        double angle = Math.toRadians(player.getYRot() + 180.0F + random.nextDouble(-75.0D, 75.0D));
        double distance = random.nextDouble(profile.minDistance(), Math.nextUp(profile.maxDistance()));
        double x = player.getX() - Math.sin(angle) * distance;
        double y = player.getY() + random.nextDouble(-1.0D, 1.5D);
        double z = player.getZ() + Math.cos(angle) * distance;

        level.playSound(
                null,
                x,
                y,
                z,
                profile.sound(),
                SoundSource.AMBIENT,
                profile.volume(),
                profile.pitch() + random.nextFloat() * profile.pitchVariance()
        );

        int interval = random.nextInt(
                GrueConfig.effectiveAmbientSoundMinIntervalTicks(),
                GrueConfig.effectiveAmbientSoundMaxIntervalTicks() + 1
        );
        if (state.phase() == ThreatPhase.HUNTED) {
            interval = Math.max(30, (int) Math.round(interval * 0.65D));
        }
        state.scheduleNextAmbientSound(gameTick, interval);
    }

    public static void onPhaseChanged(PlayerDarknessState state, long gameTick) {
        if (state.phase() == ThreatPhase.DARK || state.phase() == ThreatPhase.GRUE) {
            state.scheduleNextAmbientSound(gameTick, Integer.MAX_VALUE);
            return;
        }

        int initialDelay = ThreadLocalRandom.current().nextInt(20, 81);
        state.scheduleNextAmbientSound(gameTick, initialDelay);
    }

    private static SoundProfile chooseProfile(ThreatPhase phase, ThreadLocalRandom random) {
        return switch (phase) {
            case UNEASY -> random.nextBoolean()
                    ? new SoundProfile(SoundEvents.SOUL_SAND_STEP, 0.22F, 0.55F, 0.10F, 5.0D, 9.0D)
                    : new SoundProfile(SoundEvents.ENDERMAN_AMBIENT, 0.18F, 0.45F, 0.08F, 6.0D, 11.0D);
            case WATCHED -> switch (random.nextInt(3)) {
                case 0 -> new SoundProfile(SoundEvents.WARDEN_HEARTBEAT, 0.24F, 0.70F, 0.08F, 5.0D, 10.0D);
                case 1 -> new SoundProfile(SoundEvents.ENDERMAN_STARE, 0.18F, 0.55F, 0.08F, 7.0D, 13.0D);
                default -> new SoundProfile(SoundEvents.SOUL_SAND_STEP, 0.32F, 0.70F, 0.12F, 4.0D, 9.0D);
            };
            case HUNTED -> switch (random.nextInt(4)) {
                case 0 -> new SoundProfile(SoundEvents.WARDEN_HEARTBEAT, 0.34F, 0.78F, 0.10F, 3.0D, 8.0D);
                case 1 -> new SoundProfile(SoundEvents.ENDERMAN_SCREAM, 0.16F, 0.50F, 0.08F, 8.0D, 14.0D);
                case 2 -> new SoundProfile(SoundEvents.WARDEN_STEP, 0.35F, 0.72F, 0.10F, 4.0D, 8.0D);
                default -> new SoundProfile(SoundEvents.SOUL_SAND_STEP, 0.40F, 0.78F, 0.10F, 3.0D, 7.0D);
            };
            default -> null;
        };
    }

    private record SoundProfile(
            SoundEvent sound,
            float volume,
            float pitch,
            float pitchVariance,
            double minDistance,
            double maxDistance
    ) {
    }
}
