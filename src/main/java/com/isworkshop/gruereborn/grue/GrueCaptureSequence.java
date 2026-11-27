package com.isworkshop.gruereborn.grue;

import com.isworkshop.gruereborn.compat.CompatActions;
import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.PlayerDarknessState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import com.isworkshop.gruereborn.entity.GrueEntity;
import net.minecraft.world.phys.Vec3;

/** Short server-authoritative horror payoff before a lethal Grue capture. */
final class GrueCaptureSequence {
    private GrueCaptureSequence() {
    }

    static boolean tryBegin(ServerPlayer player, ServerLevel level, GrueEntity grue, PlayerDarknessState state, long gameTick) {
        if (!GrueConfig.captureSequenceEnabled()) {
            return false;
        }
        state.beginCapture(gameTick);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, GrueConfig.captureDarknessTicks(), 0, false, false, false));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT,
                SoundSource.HOSTILE, 1.1F, 0.55F);
        return true;
    }

    static boolean tick(ServerPlayer player, ServerLevel level, GrueEntity grue, PlayerDarknessState state, long gameTick) {
        if (!state.isCaptureActive()) {
            return false;
        }

        long elapsed = Math.max(0L, gameTick - state.captureStartedGameTick());
        grue.getNavigation().stop();
        grue.setDeltaMovement(Vec3.ZERO);

        if (elapsed == GrueConfig.captureWhisperTick()) {
            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.ENDERMAN_SCREAM,
                    SoundSource.HOSTILE, 0.35F, 0.38F);
        }
        if (elapsed >= GrueConfig.effectiveCaptureKillDelayTicks()) {
            CompatActions.killPlayer(player, level, grue);
            state.clearCapture();
            return true;
        }
        return false;
    }

    static void cancel(PlayerDarknessState state) {
        state.clearCapture();
    }
}
