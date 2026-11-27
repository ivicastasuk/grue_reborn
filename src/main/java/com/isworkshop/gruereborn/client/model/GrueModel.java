package com.isworkshop.gruereborn.client.model;

import com.isworkshop.gruereborn.compat.CompatActions;
import com.isworkshop.gruereborn.GrueReborn;
import com.isworkshop.gruereborn.entity.GrueEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Tall, narrow, intentionally unnatural humanoid silhouette for the Grue. */
public final class GrueModel extends HierarchicalModel<GrueEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            CompatActions.resourceId(GrueReborn.MOD_ID, "grue"),
            "main"
    );

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart torso;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public GrueModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.torso = root.getChild("torso");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -5.0F, -4.0F, 8.0F, 10.0F, 8.0F),
                PartPose.offset(0.0F, -17.0F, 0.0F)
        );

        root.addOrReplaceChild(
                "torso",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(-4.0F, -10.0F, -2.0F, 8.0F, 20.0F, 4.0F),
                PartPose.offset(0.0F, -7.0F, 0.0F)
        );

        root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(32, 0)
                        .addBox(-2.0F, -2.0F, -1.5F, 3.0F, 31.0F, 3.0F),
                PartPose.offset(-5.0F, -14.0F, 0.0F)
        );

        root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(44, 0)
                        .mirror()
                        .addBox(-1.0F, -2.0F, -1.5F, 3.0F, 31.0F, 3.0F)
                        .mirror(false),
                PartPose.offset(5.0F, -14.0F, 0.0F)
        );

        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(24, 18)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 21.0F, 3.0F),
                PartPose.offset(-2.0F, 3.0F, 0.0F)
        );

        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(36, 34)
                        .mirror()
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 21.0F, 3.0F)
                        .mirror(false),
                PartPose.offset(2.0F, 3.0F, 0.0F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(
            GrueEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        head.yRot = Mth.clamp(netHeadYaw * Mth.DEG_TO_RAD, -0.75F, 0.75F);
        head.xRot = Mth.clamp(headPitch * Mth.DEG_TO_RAD, -0.55F, 0.55F);

        float apparitionFactor = entity.isApparition() ? 0.35F : 1.0F;
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F) * apparitionFactor;
        float slowCycle = limbSwing * 0.48F;

        rightLeg.xRot = Mth.cos(slowCycle) * 0.48F * walk;
        leftLeg.xRot = Mth.cos(slowCycle + Mth.PI) * 0.48F * walk;
        rightArm.xRot = Mth.cos(slowCycle + Mth.PI) * 0.20F * walk - 0.08F;
        leftArm.xRot = Mth.cos(slowCycle) * 0.20F * walk - 0.08F;

        float idle = Mth.sin(ageInTicks * 0.055F) * 0.018F;
        torso.zRot = idle;
        head.zRot = -idle * 0.55F;
        rightArm.zRot = -0.045F + idle;
        leftArm.zRot = 0.045F + idle;
    }
}
