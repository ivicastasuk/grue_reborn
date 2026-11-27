package com.isworkshop.gruereborn.compat;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.damage.GrueDamageTypes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Minecraft 1.20.1 implementation of operations that differ between game versions. */
public final class CompatActions {
    private CompatActions() {
    }

    public static ResourceLocation resourceId(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static void killPlayer(ServerPlayer player, ServerLevel level, Entity grue) {
        Holder<DamageType> damageType = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(GrueDamageTypes.GRUE);
        player.hurt(new DamageSource(damageType, grue) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity victim) {
                return Component.literal(GrueConfig.randomDeathMessage(victim.getName().getString()));
            }
        }, Float.MAX_VALUE);
    }
}
