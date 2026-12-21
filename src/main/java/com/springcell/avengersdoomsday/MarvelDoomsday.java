package com.springcell.avengersdoomsday;

import com.mojang.logging.LogUtils;
import com.springcell.avengersdoomsday.entity.DoombotEntity;
import com.springcell.avengersdoomsday.entity.ModEntities;
import com.springcell.avengersdoomsday.entity.SteveRogersEntity;
import com.springcell.avengersdoomsday.item.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slf4j.Logger;

@Mod(MarvelDoomsday.MOD_ID)
public final class MarvelDoomsday {
    public static final String MOD_ID = "avengers_doomsday";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MarvelDoomsday(IEventBus modEventBus) {
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::registerEntityAttributes);
        LOGGER.info("Marvel: Doomsday has been loaded. The multiverse is assembling...");
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        AttributeSupplier steveAttributes = LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .build();
        event.put(ModEntities.STEVE_ROGERS.get(), steveAttributes);

        AttributeSupplier doombotAttributes = LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .build();
        event.put(ModEntities.DOOMBOT.get(), doombotAttributes);
    }
}