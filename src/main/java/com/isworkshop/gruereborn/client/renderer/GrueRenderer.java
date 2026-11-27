package com.isworkshop.gruereborn.client.renderer;

import com.isworkshop.gruereborn.compat.CompatActions;
import com.isworkshop.gruereborn.GrueReborn;
import com.isworkshop.gruereborn.client.model.GrueModel;
import com.isworkshop.gruereborn.entity.GrueEntity;
import com.isworkshop.gruereborn.entity.GrueEntitySpec;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class GrueRenderer extends MobRenderer<GrueEntity, GrueModel> {
    private static final ResourceLocation TEXTURE = CompatActions.resourceId(
            GrueReborn.MOD_ID,
            "textures/entity/grue.png"
    );

    public GrueRenderer(EntityRendererProvider.Context context) {
        super(context, new GrueModel(context.bakeLayer(GrueModel.LAYER_LOCATION)), GrueEntitySpec.SHADOW_RADIUS);
    }

    @Override
    public ResourceLocation getTextureLocation(GrueEntity entity) {
        return TEXTURE;
    }
}
