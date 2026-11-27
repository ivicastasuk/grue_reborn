package com.isworkshop.gruereborn.damage;

import com.isworkshop.gruereborn.compat.CompatActions;
import com.isworkshop.gruereborn.GrueReborn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

public final class GrueDamageTypes {
    public static final ResourceKey<DamageType> GRUE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            CompatActions.resourceId(GrueReborn.MOD_ID, "grue")
    );

    private GrueDamageTypes() {
    }
}
