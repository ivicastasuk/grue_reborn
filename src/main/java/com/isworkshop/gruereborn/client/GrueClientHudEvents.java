package com.isworkshop.gruereborn.client;

import com.isworkshop.gruereborn.GrueReborn;
import com.isworkshop.gruereborn.client.hud.GrueOverlayRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = GrueReborn.MOD_ID, value = Dist.CLIENT)
public final class GrueClientHudEvents {
    private GrueClientHudEvents() {
    }

    @SubscribeEvent
    public static void renderHud(RenderGuiEvent.Post event) {
        GrueOverlayRenderer.render(event.getGuiGraphics());
    }
}
