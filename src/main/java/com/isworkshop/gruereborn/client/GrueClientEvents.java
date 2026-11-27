package com.isworkshop.gruereborn.client;

import com.isworkshop.gruereborn.GrueReborn;
import com.isworkshop.gruereborn.client.model.GrueModel;
import com.isworkshop.gruereborn.client.renderer.GrueRenderer;
import com.isworkshop.gruereborn.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = GrueReborn.MOD_ID, value = Dist.CLIENT)
public final class GrueClientEvents {
    private GrueClientEvents() {
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GrueModel.LAYER_LOCATION, GrueModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GRUE.get(), GrueRenderer::new);
    }
}
