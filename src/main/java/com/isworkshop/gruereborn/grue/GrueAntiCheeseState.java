package com.isworkshop.gruereborn.grue;

/**
 * Per-hunt, non-persistent telemetry for simple anti-cheese patterns.
 * The state stores only aggregate counters and is reset whenever the hunt ends.
 */
public final class GrueAntiCheeseState {
    private int samples;
    private int lightEdgeCampSamples;
    private int pillarSamples;
    private int confinedSamples;

    public void sample(boolean lightEdgeCamp, boolean pillar, boolean confined) {
        samples++;
        if (lightEdgeCamp) {
            lightEdgeCampSamples++;
        }
        if (pillar) {
            pillarSamples++;
        }
        if (confined) {
            confinedSamples++;
        }
    }

    public boolean hasMinimumSamples(int minimum) {
        return samples >= Math.max(1, minimum);
    }

    public double lightEdgeCampRatio() {
        return ratio(lightEdgeCampSamples, samples);
    }

    public double pillarRatio() {
        return ratio(pillarSamples, samples);
    }

    public double confinedRatio() {
        return ratio(confinedSamples, samples);
    }

    public void reset() {
        samples = 0;
        lightEdgeCampSamples = 0;
        pillarSamples = 0;
        confinedSamples = 0;
    }

    private static double ratio(int numerator, int denominator) {
        return denominator <= 0 ? 0.0D : (double) numerator / (double) denominator;
    }
}
