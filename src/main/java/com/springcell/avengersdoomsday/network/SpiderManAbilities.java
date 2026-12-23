package com.springcell.avengersdoomsday.network;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import com.springcell.avengersdoomsday.entity.ModItems;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = "avengers_doomsday")
public final class SpiderManAbilities {
    private static final Map<UUID, Cooldowns> COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, ItemStack[]> STORED_ARMOR = new ConcurrentHashMap<>();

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
            case 14 -> toggleSuit(player);
            default -> { }
        }
    }

    // Passive Spider-Man powers, called while this power set is selected.
    public static void applyPassiveAbilities(ServerPlayer player) {
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 0, true, false, true));
        }

        // Climb vertical surfaces by moving upward while pressing into a wall.
        if (player.horizontalCollision && !player.onGround() && !player.isInWater()) {
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x * 0.8D, Math.max(velocity.y, 0.20D), velocity.z * 0.8D);
            player.fallDistance = 0.0F;
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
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

        spawnWebLine(player, player.getEyePosition(), target.getBoundingBox().getCenter());
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, true, true));
        cooldowns.webShot = 60;
        player.displayClientMessage(Component.literal("Ağ isabet etti!"), true);
    }

    private static void webSwing(ServerPlayer player, Cooldowns cooldowns) {
        if (cooldowns.webSwing > 0) return;

        HitResult hit = player.pick(30.0D, 1.0F, false);

        // If the web hits a living target, pull that target toward Spider-Man.
        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity target
                && target.isAlive() && target != player) {
            Vec3 targetPoint = target.getBoundingBox().getCenter();
            spawnWebLine(player, player.getEyePosition(), targetPoint);

            Vec3 towardPlayer = player.position().subtract(target.position());
            if (towardPlayer.lengthSqr() > 0.01D) {
                Vec3 pull = towardPlayer.normalize().scale(1.35D).add(0.0D, 0.28D, 0.0D);
                target.setDeltaMovement(target.getDeltaMovement().scale(0.25D).add(pull));
                target.hasImpulse = true;
            }
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1, false, true, true));
            cooldowns.webSwing = 2;
            player.displayClientMessage(Component.literal("Ağ hedefi sana doğru çekiyor!"), true);
            return;
        }

        Vec3 targetPoint;
        if (hit.getType() == HitResult.Type.BLOCK) {
            targetPoint = hit.getLocation();
        } else {
            // Still provides a forward web-launch if no entity or block is directly targeted.
            targetPoint = player.getEyePosition().add(player.getLookAngle().scale(30.0D));
        }

        spawnWebLine(player, player.getEyePosition(), targetPoint);

        Vec3 towardAnchor = targetPoint.subtract(player.position());
        if (towardAnchor.lengthSqr() < 0.01D) {
            towardAnchor = player.getLookAngle();
        }
        Vec3 pull = towardAnchor.normalize().scale(1.85D).add(0.0D, 0.48D, 0.0D);
        Vec3 velocity = player.getDeltaMovement().scale(0.30D).add(pull);
        player.setDeltaMovement(velocity);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));

        cooldowns.webSwing = 2;
        player.displayClientMessage(Component.literal("Ağla savruluyorsun!"), true);
    }


    private static void toggleSuit(ServerPlayer player) {
        UUID id = player.getUUID();
        ItemStack[] previous = STORED_ARMOR.remove(id);
        if (previous != null) {
            player.setItemSlot(EquipmentSlot.HEAD, previous[0]);
            player.setItemSlot(EquipmentSlot.CHEST, previous[1]);
            player.setItemSlot(EquipmentSlot.LEGS, previous[2]);
            player.setItemSlot(EquipmentSlot.FEET, previous[3]);
            player.displayClientMessage(Component.literal("Spider-Man kostümü çıkarıldı."), true);
            return;
        }

        ItemStack[] saved = new ItemStack[] {
                player.getItemBySlot(EquipmentSlot.HEAD).copy(),
                player.getItemBySlot(EquipmentSlot.CHEST).copy(),
                player.getItemBySlot(EquipmentSlot.LEGS).copy(),
                player.getItemBySlot(EquipmentSlot.FEET).copy()
        };
        STORED_ARMOR.put(id, saved);
        player.setItemSlot(EquipmentSlot.HEAD, ModItems.SPIDERMAN_HELMET.get().getDefaultInstance());
        player.setItemSlot(EquipmentSlot.CHEST, ModItems.SPIDERMAN_CHESTPLATE.get().getDefaultInstance());
        player.setItemSlot(EquipmentSlot.LEGS, ModItems.SPIDERMAN_LEGGINGS.get().getDefaultInstance());
        player.setItemSlot(EquipmentSlot.FEET, ModItems.SPIDERMAN_BOOTS.get().getDefaultInstance());
        player.displayClientMessage(Component.literal("Spider-Man kostümü giyildi!"), true);
    }

    // Draw a visible white web-like particle strand from the player's hand/eyes to the target point.
    private static void spawnWebLine(ServerPlayer player, Vec3 start, Vec3 end) {
        if (!(player.level() instanceof ServerLevel level)) return;
        Vec3 delta = end.subtract(start);
        double distance = delta.length();
        int points = Math.max(2, Math.min(40, (int) (distance * 2.0D)));
        for (int i = 0; i <= points; i++) {
            Vec3 point = start.add(delta.scale(i / (double) points));
            level.sendParticles(new DustParticleOptions(new Vector3f(0.92F, 0.92F, 0.92F), 0.75F),
                    point.x, point.y, point.z, 2, 0.012D, 0.012D, 0.012D, 0.0D);
            level.sendParticles(ParticleTypes.CRIT,
                    point.x, point.y, point.z, 1, 0.008D, 0.008D, 0.008D, 0.0D);
        }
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
