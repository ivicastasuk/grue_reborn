package com.isworkshop.gruereborn;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.event.GrueGameEvents;
import com.isworkshop.gruereborn.network.GrueNetworking;
import com.isworkshop.gruereborn.registry.ModEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@Mod(GrueReborn.MOD_ID)
public final class GrueReborn {
    public static final String MOD_ID = "grue_reborn";

    public GrueReborn(IEventBus modBus) {
        ModEntities.register(modBus);
        modBus.addListener(GrueNetworking::registerPayloads);
        GrueConfig.load();

        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> GrueGameEvents.onPlayerTick(event.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> GrueGameEvents.onPlayerLoggedOut(event.getEntity()));
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> GrueGameEvents.onServerStopping(event.getServer()));
    }
}
