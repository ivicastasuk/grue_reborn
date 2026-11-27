package com.isworkshop.gruereborn;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.event.GrueGameEvents;
import com.isworkshop.gruereborn.network.GrueNetworking;
import com.isworkshop.gruereborn.registry.ModEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(GrueReborn.MOD_ID)
public final class GrueReborn {
    public static final String MOD_ID = "grue_reborn";

    public GrueReborn(IEventBus modBus) {
        ModEntities.register(modBus);
        modBus.addListener(GrueNetworking::registerPayloads);
        GrueConfig.load();

        NeoForge.EVENT_BUS.addListener(GrueGameEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GrueGameEvents::onPlayerLoggedOut);
        NeoForge.EVENT_BUS.addListener(GrueGameEvents::onServerStopping);
    }
}
