package com.springcell.avengersdoomsday;

import com.mojang.logging.LogUtils;
import com.springcell.avengersdoomsday.entity.ModEntities;
import com.springcell.avengersdoomsday.entity.ModItems;
import com.springcell.avengersdoomsday.command.StartCommand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slf4j.Logger;

@Mod(MarvelDoomsday.MOD_ID)
public final class MarvelDoomsday {
    public static final String MOD_ID = "avengers_doomsday";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MarvelDoomsday(IEventBus modEventBus) {
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(StartCommand::register);
        modEventBus.addListener(this::registerEntityAttributes);
        LOGGER.info("Marvel: Doomsday has been loaded. The multiverse is assembling...");
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        AttributeSupplier steveAttributes = LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D).add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ARMOR, 12.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.8D).build();
        event.put(ModEntities.STEVE_ROGERS.get(), steveAttributes);

        AttributeSupplier doombotAttributes = LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D).add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D).add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ARMOR, 8.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.5D).build();
        event.put(ModEntities.DOOMBOT.get(), doombotAttributes);

        AttributeSupplier doctorDoomAttributes = LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 32.0D).add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.ARMOR, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.0D).build();
        event.put(ModEntities.DOCTOR_DOOM.get(), doctorDoomAttributes);

        AttributeSupplier samAttributes = LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D).add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ARMOR, 10.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.65D).build();
        event.put(ModEntities.SAM_WILSON.get(), samAttributes);

        AttributeSupplier thorAttributes = LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 160.0D).add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.ARMOR, 16.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.9D).build();
        event.put(ModEntities.THOR.get(), thorAttributes);
    }
}
