package com.springcell.avengersdoomsday.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Placeholder Doctor Doom entity.
 * Combat AI and final attributes will be added after the hero roster is established.
 */
public final class DoctorDoomEntity extends PathfinderMob {
    public DoctorDoomEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        // Intentionally empty: Doctor Doom has no AI or combat behavior yet.
    }
}
