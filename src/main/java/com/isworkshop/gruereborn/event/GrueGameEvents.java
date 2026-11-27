package com.isworkshop.gruereborn.event;

import com.isworkshop.gruereborn.ambience.AmbientSoundManager;
import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.PlayerDarknessState;
import com.isworkshop.gruereborn.darkness.ThreatCueManager;
import com.isworkshop.gruereborn.darkness.ThreatPhase;
import com.isworkshop.gruereborn.grue.GrueController;
import com.isworkshop.gruereborn.grue.ManifestationController;
import com.isworkshop.gruereborn.network.GrueNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class GrueGameEvents {
    private static final int SAMPLE_INTERVAL_TICKS = 10;
    private static final int HUNTER_UPDATE_INTERVAL_TICKS = 2;
    private static final int SAFE_DECAY_PER_SAMPLE = 40;
    private static final Map<UUID, PlayerDarknessState> STATES = new ConcurrentHashMap<>();

    private GrueGameEvents() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        UUID playerId = player.getUUID();
        if (!isEligible(player) || !GrueConfig.canActivateAt(level.dimension().location(), player.getY())) {
            PlayerDarknessState state = STATES.remove(playerId);
            if (state != null) {
                cleanupPlayerThreat(player, state);
                if (GrueConfig.phaseOverlayEnabled()) {
                    GrueNetworking.sendOverlayClear(player);
                } else if (state.phase() != ThreatPhase.DARK && GrueConfig.showPhaseWarnings()) {
                    player.displayClientMessage(Component.empty(), true);
                }
            }
            return;
        }

        PlayerDarknessState state = STATES.computeIfAbsent(playerId, ignored -> new PlayerDarknessState());
        long gameTick = level.getGameTime();

        if (state.phase() == ThreatPhase.GRUE && gameTick % HUNTER_UPDATE_INTERVAL_TICKS == 0L) {
            int currentLight = level.getMaxLocalRawBrightness(player.blockPosition());
            if (currentLight >= GrueConfig.safeLightLevel()) {
                cleanupPlayerThreat(player, state);
            } else {
                GrueController.tick(player, level, state);
            }
        }

        if (gameTick % SAMPLE_INTERVAL_TICKS != 0L) {
            return;
        }

        int lightLevel = level.getMaxLocalRawBrightness(player.blockPosition());

        if (lightLevel <= GrueConfig.triggerLightLevel()) {
            state.addDarknessTicks(SAMPLE_INTERVAL_TICKS);
            ThreatPhase previousPhase = state.updatePhase();
            if (previousPhase != state.phase()) {
                onPhaseChanged(player, state, previousPhase, gameTick);
            }

            ThreatCueManager.tick(player, state, gameTick);
            AmbientSoundManager.tick(player, level, state, gameTick);
            ManifestationController.tick(player, level, state, gameTick);

            if (state.phase() == ThreatPhase.GRUE) {
                ManifestationController.discardTracked(player, state);
            }
            return;
        }

        if (lightLevel >= GrueConfig.safeLightLevel()) {
            boolean hadActiveThreat = state.phase() != ThreatPhase.DARK
                    || state.grueEntityId() != null
                    || state.manifestationEntityId() != null;

            cleanupPlayerThreat(player, state);

            if (hadActiveThreat && GrueConfig.phaseOverlayEnabled()) {
                GrueNetworking.sendOverlayClear(player);
            }

            state.reduceDarknessTicks(SAFE_DECAY_PER_SAMPLE);
            state.updatePhase();
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        PlayerDarknessState state = STATES.remove(player.getUUID());
        if (state != null) {
            cleanupPlayerThreat(player, state);
        }
    }


    public static void onServerStopping(ServerStoppingEvent event) {
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            PlayerDarknessState state = STATES.get(player.getUUID());
            if (state != null) {
                cleanupPlayerThreat(player, state);
            }
        }
        STATES.clear();
    }

    private static boolean isEligible(ServerPlayer player) {
        if (!player.isAlive()) {
            return false;
        }
        if (!GrueConfig.affectSpectators() && player.isSpectator()) {
            return false;
        }
        return GrueConfig.affectCreativePlayers() || !player.isCreative();
    }

    private static void cleanupPlayerThreat(ServerPlayer player, PlayerDarknessState state) {
        ManifestationController.discardTracked(player, state);
        GrueController.discardTracked(player, state);
    }

    private static void onPhaseChanged(
            ServerPlayer player,
            PlayerDarknessState state,
            ThreatPhase previousPhase,
            long gameTick
    ) {
        ThreatCueManager.onPhaseChanged(state, gameTick);
        AmbientSoundManager.onPhaseChanged(state, gameTick);
        ManifestationController.onPhaseChanged(state, gameTick);
        notifyPhaseChange(player, previousPhase, state.phase());
    }

    private static void notifyPhaseChange(ServerPlayer player, ThreatPhase previous, ThreatPhase current) {
        if (!GrueConfig.showPhaseWarnings() || previous == current || current.ordinal() < previous.ordinal()) {
            return;
        }

        if (GrueConfig.phaseOverlayEnabled()) {
            GrueNetworking.sendPhaseOverlay(player, current);
            return;
        }

        Component message = switch (current) {
            case UNEASY -> Component.literal("You feel uneasy in the darkness.");
            case WATCHED -> Component.literal("You feel like something is watching you.");
            case HUNTED -> Component.literal("Something is moving in the dark.");
            case GRUE -> Component.literal("It is here.");
            default -> null;
        };

        if (message != null) {
            player.displayClientMessage(message, true);
        }
    }
}
