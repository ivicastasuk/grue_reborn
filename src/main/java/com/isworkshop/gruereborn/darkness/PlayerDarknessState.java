package com.isworkshop.gruereborn.darkness;

import com.isworkshop.gruereborn.grue.GrueAdaptationState;
import com.isworkshop.gruereborn.grue.GrueAntiCheeseState;
import com.isworkshop.gruereborn.grue.GrueHuntProfile;

import java.util.UUID;

public final class PlayerDarknessState {
    private int darknessTicks;
    private ThreatPhase phase = ThreatPhase.DARK;
    private UUID grueEntityId;
    private UUID manifestationEntityId;
    private long manifestationExpiresGameTick;
    private long nextManifestationGameTick;
    private long nextCueGameTick;
    private long nextAmbientSoundGameTick;
    private long nextGrueRepositionGameTick;
    private long captureStartedGameTick = -1L;
    private GrueHuntProfile grueHuntProfile;
    private final GrueAdaptationState grueAdaptationState = new GrueAdaptationState();
    private final GrueAntiCheeseState grueAntiCheeseState = new GrueAntiCheeseState();

    public int darknessTicks() {
        return darknessTicks;
    }

    public void addDarknessTicks(int ticks) {
        darknessTicks = Math.max(0, darknessTicks + Math.max(0, ticks));
    }

    public void reduceDarknessTicks(int ticks) {
        darknessTicks = Math.max(0, darknessTicks - Math.max(0, ticks));
    }

    public ThreatPhase phase() {
        return phase;
    }

    public ThreatPhase updatePhase() {
        ThreatPhase previous = phase;
        phase = ThreatPhase.fromDarknessTicks(darknessTicks);
        return previous;
    }

    public UUID grueEntityId() {
        return grueEntityId;
    }

    public void setGrueEntityId(UUID grueEntityId) {
        this.grueEntityId = grueEntityId;
    }

    public void clearGrueEntityId() {
        grueEntityId = null;
        grueHuntProfile = null;
        grueAdaptationState.reset();
        grueAntiCheeseState.reset();
    }

    public GrueHuntProfile grueHuntProfile() {
        return grueHuntProfile;
    }

    public void setGrueHuntProfile(GrueHuntProfile grueHuntProfile) {
        this.grueHuntProfile = grueHuntProfile;
    }


    public GrueAdaptationState grueAdaptationState() {
        return grueAdaptationState;
    }

    public GrueAntiCheeseState grueAntiCheeseState() {
        return grueAntiCheeseState;
    }

    public UUID manifestationEntityId() {
        return manifestationEntityId;
    }

    public void setManifestationEntityId(UUID manifestationEntityId, long expiresGameTick) {
        this.manifestationEntityId = manifestationEntityId;
        this.manifestationExpiresGameTick = Math.max(0L, expiresGameTick);
    }

    public void clearManifestationEntityId() {
        manifestationEntityId = null;
        manifestationExpiresGameTick = 0L;
    }

    public boolean manifestationExpired(long gameTick) {
        return manifestationEntityId != null && gameTick >= manifestationExpiresGameTick;
    }

    public long nextManifestationGameTick() {
        return nextManifestationGameTick;
    }

    public void scheduleNextManifestation(long gameTick, int delayTicks) {
        nextManifestationGameTick = Math.max(gameTick, 0L) + Math.max(delayTicks, 0);
    }

    public boolean isManifestationDue(long gameTick) {
        return gameTick >= nextManifestationGameTick;
    }

    public long nextCueGameTick() {
        return nextCueGameTick;
    }

    public void scheduleNextCue(long gameTick, int delayTicks) {
        nextCueGameTick = Math.max(gameTick, 0L) + Math.max(delayTicks, 0);
    }

    public boolean isCueDue(long gameTick) {
        return gameTick >= nextCueGameTick;
    }

    public void scheduleNextAmbientSound(long gameTick, int delayTicks) {
        nextAmbientSoundGameTick = Math.max(gameTick, 0L) + Math.max(delayTicks, 0);
    }

    public boolean isAmbientSoundDue(long gameTick) {
        return gameTick >= nextAmbientSoundGameTick;
    }

    public void scheduleNextGrueReposition(long gameTick, int delayTicks) {
        nextGrueRepositionGameTick = Math.max(gameTick, 0L) + Math.max(delayTicks, 0);
    }

    public boolean isGrueRepositionDue(long gameTick) {
        return gameTick >= nextGrueRepositionGameTick;
    }

    public boolean isCaptureActive() {
        return captureStartedGameTick >= 0L;
    }

    public long captureStartedGameTick() {
        return captureStartedGameTick;
    }

    public void beginCapture(long gameTick) {
        captureStartedGameTick = Math.max(0L, gameTick);
    }

    public void clearCapture() {
        captureStartedGameTick = -1L;
    }
}
