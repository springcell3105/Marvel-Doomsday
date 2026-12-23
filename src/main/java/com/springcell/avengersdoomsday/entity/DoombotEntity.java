package com.springcell.avengersdoomsday.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

public final class DoombotEntity extends Monster {
    private int energyBlastCooldown;

    public DoombotEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(2, new GreenEnergyBlastGoal());
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.75D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, SteveRogersEntity.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, SamWilsonEntity.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, ThorEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (energyBlastCooldown > 0) energyBlastCooldown--;
    }

    private final class GreenEnergyBlastGoal extends Goal {
        private GreenEnergyBlastGoal() { this.setFlags(EnumSet.of(Flag.LOOK)); }

        @Override
        public boolean canUse() {
            if (energyBlastCooldown > 0) return false;
            var target = DoombotEntity.this.getTarget();
            if (target == null || !target.isAlive()) return false;
            double distance = DoombotEntity.this.distanceToSqr(target);
            return distance >= 9.0D && distance <= 576.0D
                    && DoombotEntity.this.getSensing().hasLineOfSight(target);
        }

        @Override
        public void start() {
            var target = DoombotEntity.this.getTarget();
            if (target == null) return;
            DoombotEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            Vec3 start = DoombotEntity.this.getEyePosition();
            Vec3 end = target.getEyePosition();
            Vec3 direction = end.subtract(start);
            double length = direction.length();
            if (length < 0.001D) return;
            Vec3 step = direction.normalize().scale(0.25D);
            if (DoombotEntity.this.level() instanceof ServerLevel serverLevel) {
                Vec3 point = start;
                for (double travelled = 0.0D; travelled < length; travelled += 0.25D) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, point.x, point.y, point.z,
                            3, 0.035D, 0.035D, 0.035D, 0.0D);
                    point = point.add(step);
                }
                serverLevel.sendParticles(ParticleTypes.CRIT, end.x, end.y, end.z,
                        12, 0.25D, 0.25D, 0.25D, 0.08D);
            }
            target.hurt(DoombotEntity.this.damageSources().mobAttack(DoombotEntity.this), 12.0F);
            energyBlastCooldown = 40;
        }

        @Override public boolean canContinueToUse() { return false; }
    }
}
