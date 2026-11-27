package com.isworkshop.gruereborn.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Runtime entity for both the real Grue and short-lived apparitions.
 *
 * <p>All hunting decisions remain server-authoritative in GrueHuntBehavior.
 * This entity deliberately has no vanilla goals so Minecraft AI can never
 * interfere with the stalking rules.</p>
 */
public final class GrueEntity extends Monster {
    private static final EntityDataAccessor<Boolean> APPARITION = SynchedEntityData.defineId(
            GrueEntity.class,
            EntityDataSerializers.BOOLEAN
    );

    public GrueEntity(EntityType<? extends GrueEntity> entityType, Level level) {
        super(entityType, level);
        setNoAi(true);
        setPersistenceRequired();
        setSilent(true);
        setInvulnerable(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(APPARITION, false);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return GrueEntitySpec.EYE_HEIGHT;
    }

    @Override
    protected void registerGoals() {
        // Intentionally empty. GrueHuntBehavior owns all locomotion and targeting.
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    public boolean isApparition() {
        return entityData.get(APPARITION);
    }

    public void setApparition(boolean apparition) {
        entityData.set(APPARITION, apparition);
    }
}
