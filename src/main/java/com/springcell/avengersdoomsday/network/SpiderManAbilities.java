package com.springcell.avengersdoomsday.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = "avengers_doomsday")
public final class SpiderManAbilities {
    private static final Map<UUID, Cooldowns> COOLDOWNS = new ConcurrentHashMap<>();

    private SpiderManAbilities() {}

    private static final class Cooldowns {
        int webShot;
        int webSwing;
        int spiderSense;
    }

    public static void handle(int action, ServerPlayer player) {
        Cooldowns cooldowns = COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new Cooldowns());
        switch (action) {
            case 11 -> webShot(player, cooldowns);
            case 12 -> webSwing(player, cooldowns);
            case 13 -> spiderSense(player, cooldowns);
            default -> { }
        }
    }

    private static void webShot(ServerPlayer player, Cooldowns cooldowns) {
        if (cooldowns.webShot > 0) return;

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity target = null;
        double bestDistance = 24.0D * 24.0D;
        double bestDot = 0.92D;

        for (LivingEntity candidate : player.level().getEntitiesOfClass(
                LivingEntity.class, player.getBoundingBox().inflate(24.0D),
                entity -> entity != player && entity.isAlive())) {
            Vec3 toward = candidate.getBoundingBox().getCenter().subtract(eye);
            double distance = toward.lengthSqr();
            if (distance > bestDistance || distance < 0.01D) continue;
            double dot = look.dot(toward.normalize());
            if (dot > bestDot && player.hasLineOfSight(candidate)) {
                bestDot = dot;
                bestDistance = distance;
                target = candidate;
            }
        }

        if (target == null) {
            player.displayClientMessage(Component.literal("Ağ atışı için hedef bulamadın!"), true);
            return;
        }

        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, true, true));
        cooldowns.webShot = 60;
        player.displayClientMessage(Component.literal("Ağ isabet etti!"), true);
    }

    private static void webSwing(ServerPlayer player, Cooldowns cooldowns) {
        if (cooldowns.webSwing > 0) return;

        Vec3 eye = player.getEyePosition();
        Vec3 targetPoint = player.pick(30.0D, 1.0F, false).getLocation();
        Vec3 direction = targetPoint.subtract(eye);
        if (direction.lengthSqr() < 0.01D) {
            direction = player.getLookAngle();
        }
        direction = direction.normalize();

        Vec3 boost = direction.scale(1.65D).add(0.0D, 0.42D, 0.0D);
        player.setDeltaMovement(player.getDeltaMovement().scale(0.25D).add(boost));
        player.hasImpulse = true;
        cooldowns.webSwing = 100;
        player.displayClientMessage(Component.literal("Ağla savruluyorsun!"), true);
    }

    private static void spiderSense(ServerPlayer player, Cooldowns cooldowns) {
        if (cooldowns.spiderSense > 0) return;

        int detected = 0;
        for (Monster enemy : player.level().getEntitiesOfClass(
                Monster.class, player.getBoundingBox().inflate(16.0D),
                entity -> entity.isAlive())) {
            enemy.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false, true));
            detected++;
        }

        cooldowns.spiderSense = 200;
        player.displayClientMessage(
                Component.literal(detected == 0
                        ? "Örümcek hissin yakında düşman algılamadı."
                        : "Örümcek hissin " + detected + " düşman algıladı!"),
                true);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Cooldowns cooldowns = COOLDOWNS.get(player.getUUID());
        if (cooldowns == null) return;
        if (cooldowns.webShot > 0) cooldowns.webShot--;
        if (cooldowns.webSwing > 0) cooldowns.webSwing--;
        if (cooldowns.spiderSense > 0) cooldowns.spiderSense--;
    }
}
