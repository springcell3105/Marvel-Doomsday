package com.springcell.avengersdoomsday;

import com.mojang.logging.LogUtils;
import com.springcell.avengersdoomsday.entity.ModEntities;
import com.springcell.avengersdoomsday.entity.SteveRogersEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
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
        modEventBus.addListener(this::registerEntityAttributes);
        LOGGER.info("Marvel: Doomsday has been loaded. The multiverse is assembling...");
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        AttributeSupplier attributes = SteveRogersEntity.createMobAttributes().build();
        event.put(ModEntities.STEVE_ROGERS.get(), attributes);
    }
}
