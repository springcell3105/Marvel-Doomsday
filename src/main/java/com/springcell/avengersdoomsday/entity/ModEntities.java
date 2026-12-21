package com.springcell.avengersdoomsday.entity;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.entity.EntityType;

public final class ModEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(MarvelDoomsday.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SteveRogersEntity>> STEVE_ROGERS =
            ENTITY_TYPES.registerEntityType("steve_rogers", SteveRogersEntity::new, MobCategory.CREATURE,
                    builder -> builder.sized(0.6F, 1.8F).clientTrackingRange(8));

    private ModEntities() {}
}
