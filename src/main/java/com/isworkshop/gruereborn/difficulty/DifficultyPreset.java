package com.isworkshop.gruereborn.difficulty;

import java.util.Locale;

public enum DifficultyPreset {
    CASUAL(1.35D, 0.78D, 1.30D, 1.25D, 1.20D, 0.90D),
    CLASSIC(1.00D, 1.00D, 1.00D, 1.00D, 1.00D, 1.00D),
    HORROR(0.82D, 1.14D, 0.82D, 0.82D, 0.90D, 1.08D),
    NIGHTMARE(0.68D, 1.32D, 0.65D, 0.68D, 0.78D, 1.18D),
    CUSTOM(1.00D, 1.00D, 1.00D, 1.00D, 1.00D, 1.00D);

    private final double phaseDelayMultiplier;
    private final double speedMultiplier;
    private final double repositionIntervalMultiplier;
    private final double ambienceIntervalMultiplier;
    private final double captureDelayMultiplier;
    private final double antiCheesePressureMultiplier;

    DifficultyPreset(
            double phaseDelayMultiplier,
            double speedMultiplier,
            double repositionIntervalMultiplier,
            double ambienceIntervalMultiplier,
            double captureDelayMultiplier,
            double antiCheesePressureMultiplier
    ) {
        this.phaseDelayMultiplier = phaseDelayMultiplier;
        this.speedMultiplier = speedMultiplier;
        this.repositionIntervalMultiplier = repositionIntervalMultiplier;
        this.ambienceIntervalMultiplier = ambienceIntervalMultiplier;
        this.captureDelayMultiplier = captureDelayMultiplier;
        this.antiCheesePressureMultiplier = antiCheesePressureMultiplier;
    }

    public static DifficultyPreset parse(String value) {
        if (value == null || value.isBlank()) {
            return CLASSIC;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return CLASSIC;
        }
    }

    public int scalePhaseDelay(int ticks) {
        return scaleTicks(ticks, phaseDelayMultiplier);
    }

    public double speedMultiplier() {
        return speedMultiplier;
    }

    public double repositionIntervalMultiplier() {
        return repositionIntervalMultiplier;
    }

    public int scaleAmbienceInterval(int ticks) {
        return scaleTicks(ticks, ambienceIntervalMultiplier);
    }

    public int scaleCaptureDelay(int ticks) {
        return scaleTicks(ticks, captureDelayMultiplier);
    }

    public double antiCheesePressureMultiplier() {
        return antiCheesePressureMultiplier;
    }

    private static int scaleTicks(int ticks, double multiplier) {
        return Math.max(1, (int) Math.round(ticks * multiplier));
    }
}
