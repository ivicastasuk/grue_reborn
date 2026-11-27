package com.isworkshop.gruereborn;

import com.isworkshop.gruereborn.config.GrueConfig;
import com.isworkshop.gruereborn.event.GrueGameEvents;
import com.isworkshop.gruereborn.network.GrueNetworking;
import com.isworkshop.gruereborn.registry.ModEntities;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GrueReborn.MOD_ID)
public final class GrueReborn {
    public static final String MOD_ID = "grue_reborn";

    public GrueReborn(FMLJavaModLoadingContext context) {
        ModEntities.register(context.getModEventBus());
        GrueNetworking.register();
        GrueConfig.load();

        MinecraftForge.EVENT_BUS.addListener((TickEvent.PlayerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                GrueGameEvents.onPlayerTick(event.player);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> GrueGameEvents.onPlayerLoggedOut(event.getEntity()));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> GrueGameEvents.onServerStopping(event.getServer()));
    }
}
