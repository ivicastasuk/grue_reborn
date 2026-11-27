package com.isworkshop.gruereborn.darkness;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.network.GrueNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.concurrent.ThreadLocalRandom;

public final class ThreatCueManager {
    private static final String[] UNEASY_CUES = {
            "The darkness feels heavier than it should.",
            "For a moment, you think you hear something behind you.",
            "You should probably find some light."
    };
    private static final String[] WATCHED_CUES = {
            "Something is watching from the dark.",
            "That sound was closer this time.",
            "You are not alone down here."
    };
    private static final String[] HUNTED_CUES = {
            "It knows where you are.",
            "Something moves just beyond the light.",
            "Run toward the light."
    };

    private ThreatCueManager() {
    }

    public static void tick(ServerPlayer player, PlayerDarknessState state, long gameTick) {
        if (!GrueConfig.ambientTextCues() || state.phase() == ThreatPhase.DARK || state.phase() == ThreatPhase.GRUE) {
            return;
        }
        if (!state.isCueDue(gameTick)) {
            return;
        }

        String[] cues = switch (state.phase()) {
            case UNEASY -> UNEASY_CUES;
            case WATCHED -> WATCHED_CUES;
            case HUNTED -> HUNTED_CUES;
            default -> null;
        };
        if (cues == null || cues.length == 0) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        String cue = cues[random.nextInt(cues.length)];

        if (GrueConfig.phaseOverlayEnabled()) {
            GrueNetworking.sendOverlayMessage(player, state.phase(), cue);
        } else {
            player.displayClientMessage(Component.literal(cue), true);
        }

        int interval = random.nextInt(GrueConfig.effectiveCueMinIntervalTicks(), GrueConfig.effectiveCueMaxIntervalTicks() + 1);
        state.scheduleNextCue(gameTick, interval);
    }

    public static void onPhaseChanged(PlayerDarknessState state, long gameTick) {
        if (state.phase() == ThreatPhase.DARK || state.phase() == ThreatPhase.GRUE) {
            state.scheduleNextCue(gameTick, Integer.MAX_VALUE);
            return;
        }

        int interval = ThreadLocalRandom.current().nextInt(20, 61);
        state.scheduleNextCue(gameTick, interval);
    }
}
