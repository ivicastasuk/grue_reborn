package com.isworkshop.gruereborn.client;

import com.isworkshop.gruereborn.GrueReborn;
import com.isworkshop.gruereborn.client.hud.GrueOverlayRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderGuiEvent;

@Mod.EventBusSubscriber(modid = GrueReborn.MOD_ID, value = Dist.CLIENT)
public final class GrueClientHudEvents {
    private GrueClientHudEvents() {
    }

    @SubscribeEvent
    public static void renderHud(RenderGuiEvent.Post event) {
        GrueOverlayRenderer.render(event.getGuiGraphics());
    }
}
