package com.isworkshop.gruereborn.grue;

/**
 * Per-hunt, non-persistent telemetry used to adapt Grue behaviour to the
 * current player. No data is written to disk and all counters are reset when
 * the hunt ends.
 */
public final class GrueAdaptationState {
    private static final double MOVEMENT_EPSILON_SQR = 0.0016D;
    private static final double STRAIGHT_DIRECTION_DOT = 0.94D;

    private int samples;
    private int torchSamples;
    private int watchedSamples;
    private int movingSamples;
    private int comparableMovementSamples;
    private int straightMovementSamples;
    private double previousMoveX;
    private double previousMoveZ;
    private boolean hasPreviousMovement;

    public void sample(boolean holdingTorch, boolean watched, double moveX, double moveZ) {
        samples++;
        if (holdingTorch) {
            torchSamples++;
        }
        if (watched) {
            watchedSamples++;
        }

        double speedSqr = moveX * moveX + moveZ * moveZ;
        if (speedSqr < MOVEMENT_EPSILON_SQR) {
            hasPreviousMovement = false;
            return;
        }

        movingSamples++;
        double length = Math.sqrt(speedSqr);
        double normalizedX = moveX / length;
        double normalizedZ = moveZ / length;

        if (hasPreviousMovement) {
            comparableMovementSamples++;
            double dot = normalizedX * previousMoveX + normalizedZ * previousMoveZ;
            if (dot >= STRAIGHT_DIRECTION_DOT) {
                straightMovementSamples++;
            }
        }

        previousMoveX = normalizedX;
        previousMoveZ = normalizedZ;
        hasPreviousMovement = true;
    }

    public boolean hasMinimumSamples(int minimum) {
        return samples >= Math.max(1, minimum);
    }

    public double torchRatio() {
        return ratio(torchSamples, samples);
    }

    public double watchedRatio() {
        return ratio(watchedSamples, samples);
    }

    public double straightMovementRatio() {
        return ratio(straightMovementSamples, comparableMovementSamples);
    }

    public boolean hasMeaningfulMovement() {
        return movingSamples >= 8 && comparableMovementSamples >= 6;
    }

    public int samples() {
        return samples;
    }

    public void reset() {
        samples = 0;
        torchSamples = 0;
        watchedSamples = 0;
        movingSamples = 0;
        comparableMovementSamples = 0;
        straightMovementSamples = 0;
        previousMoveX = 0.0D;
        previousMoveZ = 0.0D;
        hasPreviousMovement = false;
    }

    private static double ratio(int numerator, int denominator) {
        return denominator <= 0 ? 0.0D : (double) numerator / (double) denominator;
    }
}
