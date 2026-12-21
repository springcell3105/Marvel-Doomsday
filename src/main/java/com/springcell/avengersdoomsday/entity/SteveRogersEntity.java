package com.springcell.avengersdoomsday.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/** First story character: Steve Rogers. Combat AI and team logic will be added in a later milestone. */
public final class SteveRogersEntity extends PathfinderMob {
    public SteveRogersEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }
}
