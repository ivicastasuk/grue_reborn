package com.isworkshop.gruereborn.damage;

import com.isworkshop.gruereborn.config.GrueConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DeathMessageType;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.common.damagesource.IDeathMessageProvider;

public final class GrueDeathMessageTypes {
    public static final IDeathMessageProvider GRUE_MESSAGE_PROVIDER = (entity, lastEntry, significantFall) ->
            Component.literal(GrueConfig.randomDeathMessage(entity.getName().getString()));

    @SuppressWarnings("unused") // Referenced by META-INF/enumextensions.json.
    public static final EnumProxy<DeathMessageType> GRUE_MESSAGE_TYPE = new EnumProxy<>(
            DeathMessageType.class,
            "grue_reborn:grue",
            GRUE_MESSAGE_PROVIDER
    );

    private GrueDeathMessageTypes() {
    }
}
