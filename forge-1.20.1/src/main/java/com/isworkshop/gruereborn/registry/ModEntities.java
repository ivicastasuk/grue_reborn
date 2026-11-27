package com.isworkshop.gruereborn.registry;

import com.isworkshop.gruereborn.GrueReborn;
import com.isworkshop.gruereborn.entity.GrueEntity;
import com.isworkshop.gruereborn.entity.GrueEntitySpec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GrueReborn.MOD_ID);

    public static final RegistryObject<EntityType<GrueEntity>> GRUE = ENTITY_TYPES.register(
            "grue",
            () -> EntityType.Builder.of(GrueEntity::new, MobCategory.MONSTER)
                    .sized(GrueEntitySpec.WIDTH, GrueEntitySpec.HEIGHT)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(GrueReborn.MOD_ID + ":grue")
    );

    private ModEntities() {
    }

    public static void register(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
        modBus.addListener(ModEntities::registerAttributes);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(
                GRUE.get(),
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 2048.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.0D)
                        .add(Attributes.FOLLOW_RANGE, 64.0D)
                        .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                        .build()
        );
    }
}
