package com.isworkshop.gruereborn.grue;

import java.util.concurrent.ThreadLocalRandom;

public enum GrueHuntProfile {
    STALKER,
    HUNTER,
    WATCHER;

    public static GrueHuntProfile randomWeighted(int stalkerWeight, int hunterWeight, int watcherWeight) {
        int safeStalker = Math.max(0, stalkerWeight);
        int safeHunter = Math.max(0, hunterWeight);
        int safeWatcher = Math.max(0, watcherWeight);
        int total = safeStalker + safeHunter + safeWatcher;

        if (total <= 0) {
            return STALKER;
        }

        int roll = ThreadLocalRandom.current().nextInt(total);
        if (roll < safeStalker) {
            return STALKER;
        }
        roll -= safeStalker;
        if (roll < safeHunter) {
            return HUNTER;
        }
        return WATCHER;
    }
}
