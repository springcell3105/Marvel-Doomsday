package com.springcell.avengersdoomsday.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class ThorEntity extends AvengerEntity {
    public ThorEntity(EntityType<? extends AvengerEntity> type, Level level) {
        super(type, level);
    }
}
