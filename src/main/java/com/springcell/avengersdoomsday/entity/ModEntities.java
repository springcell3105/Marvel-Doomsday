package com.springcell.avengersdoomsday.entity;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(MarvelDoomsday.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SteveRogersEntity>> STEVE_ROGERS =
            ENTITY_TYPES.registerEntityType("steve_rogers", SteveRogersEntity::new, MobCategory.CREATURE,
                    builder -> builder.sized(0.6F, 1.8F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<DoombotEntity>> DOOMBOT =
            ENTITY_TYPES.registerEntityType("doombot", DoombotEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.6F, 1.95F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<DoctorDoomEntity>> DOCTOR_DOOM =
            ENTITY_TYPES.registerEntityType("doctor_doom", DoctorDoomEntity::new, MobCategory.CREATURE,
                    builder -> builder.sized(0.6F, 1.95F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<SamWilsonEntity>> SAM_WILSON =
            ENTITY_TYPES.registerEntityType("sam_wilson", SamWilsonEntity::new, MobCategory.CREATURE,
                    builder -> builder.sized(0.6F, 1.8F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<ThorEntity>> THOR =
            ENTITY_TYPES.registerEntityType("thor", ThorEntity::new, MobCategory.CREATURE,
                    builder -> builder.sized(0.6F, 1.95F).clientTrackingRange(8));

    private ModEntities() {}
}
