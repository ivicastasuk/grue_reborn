package com.isworkshop.gruereborn.network;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.darkness.ThreatPhase;

import java.util.Locale;

final class GrueOverlaySettings {
    private GrueOverlaySettings() {
    }

    static String encode(ThreatPhase phase) {
        int severity = switch (phase) {
            case UNEASY -> 1;
            case WATCHED -> 2;
            case HUNTED -> 3;
            case GRUE -> 4;
            case DARK -> 0;
        };

        return String.format(
                Locale.ROOT,
                "%d,%d,%d,%d,%.3f,%.3f,%d,%06X,%d",
                severity,
                GrueConfig.overlayDurationTicks(),
                GrueConfig.overlayFadeInTicks(),
                GrueConfig.overlayFadeOutTicks(),
                GrueConfig.overlayScale(),
                GrueConfig.overlayShakeStrength(),
                GrueConfig.overlayVerticalOffset(),
                GrueConfig.overlayTextColor(),
                GrueConfig.overlayPanelAlpha()
        );
    }
}
