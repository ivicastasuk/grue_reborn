package com.isworkshop.gruereborn.darkness;

import com.isworkshop.gruereborn.config.GrueConfig;

public enum ThreatPhase {
    DARK,
    UNEASY,
    WATCHED,
    HUNTED,
    GRUE;

    public static ThreatPhase fromDarknessTicks(int darknessTicks) {
        if (darknessTicks >= GrueConfig.effectiveSpawnDelayTicks()) {
            return GRUE;
        }
        if (darknessTicks >= GrueConfig.effectiveHuntedDelayTicks()) {
            return HUNTED;
        }
        if (darknessTicks >= GrueConfig.effectiveWatchedDelayTicks()) {
            return WATCHED;
        }
        if (darknessTicks >= GrueConfig.effectiveUneasyDelayTicks()) {
            return UNEASY;
        }
        return DARK;
    }
}
