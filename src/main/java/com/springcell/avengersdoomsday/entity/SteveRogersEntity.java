package com.springcell.avengersdoomsday.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SteveRogersEntity extends PathfinderMob {
    private static final Map<UUID, Integer> CHAPTER_ONE_STAGE = new ConcurrentHashMap<>();

    public static void resetMissionFor(UUID playerId) {
        CHAPTER_ONE_STAGE.put(playerId, 0);
    }

    public SteveRogersEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.MJOLNIR.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && target.isAlive()) {
            net.minecraft.world.entity.LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(serverLevel, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (lightning != null) {
                lightning.setPos(target.getX(), target.getY(), target.getZ());
                serverLevel.addFreshEntity(lightning);
            }
        }
        return hit;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, false));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        int stage = CHAPTER_ONE_STAGE.getOrDefault(player.getUUID(), 0);

        if (stage == 0) {
            serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Geldin demek. Son günlerde dünyanın farklı yerlerinde açıklanamayan enerji patlamaları yaşanıyor."));
            serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Bu patlamaların arkasında kimin olduğunu henüz bilmiyoruz. Ama izler bizi Doctor Doom'a götürüyor olabilir."));
            CHAPTER_ONE_STAGE.put(player.getUUID(), 1);
        } else if (stage == 1) {
            serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Yakındaki bir yerleşim yerinden acil yardım çağrısı aldık. Doombotlar ortaya çıkmış ve insanlara saldırıyor."));
            serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Belirli bir şehirde olmamız gerekmiyor. Bu bölgeyi güvenli hâle getireceğiz. Hazır ol!"));
            serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: İşte oradalar! Doombotlar yaklaşıyor. İnsanları koru ve hepsini etkisiz hâle getir!"));
            if (this.level() instanceof ServerLevel serverLevel) {
                int spawned = spawnChapterOneDoombots(serverLevel, player);
                if (spawned > 0) {
                    serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: " + spawned + " Doombot bölgeye indi. Harekete geç!"));
                    CHAPTER_ONE_STAGE.put(player.getUUID(), 3);
                } else {
                    serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Sinyal kesildi! Doombotlar bu noktaya ulaşamadı. Biraz açık alana geç ve benimle tekrar konuş."));
                }
            }
        } else if (stage == 3) {
            long remaining = this.level().getEntitiesOfClass(DoombotEntity.class,
                    player.getBoundingBox().inflate(64.0D)).stream().filter(Monster::isAlive).count();
            if (remaining > 0) {
                serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Önce kalan Doombotları temizleyelim!"));
            } else {
                serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Güzel iş! Siviller güvende. Bu saldırının arkasında Doom var."));
                serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: Bölüm 1'in ilk görevi tamamlandı. Şimdi saldırının kaynağını bulmalıyız."));
                CHAPTER_ONE_STAGE.put(player.getUUID(), 4);
            }
        } else {
            serverPlayer.sendSystemMessage(Component.literal("Steve Rogers: İyi iş çıkardın. Sıradaki ipuçlarını Avengers üssünde araştıracağız."));
        }
        return InteractionResult.SUCCESS;
    }

    private int spawnChapterOneDoombots(ServerLevel serverLevel, Player player) {
        double[][] offsets = {
                {8.0D, 0.0D}, {-8.0D, 2.0D}, {2.0D, -9.0D},
                {11.0D, 5.0D}, {-11.0D, -5.0D}, {5.0D, 11.0D},
                {-5.0D, -11.0D}, {13.0D, -3.0D}, {-13.0D, 3.0D}
        };
        int spawned = 0;

        for (double[] offset : offsets) {
            if (spawned >= 3) {
                break;
            }

            BlockPos searchPos = BlockPos.containing(
                    player.getX() + offset[0], player.getY(), player.getZ() + offset[1]);
            BlockPos surface = serverLevel.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, searchPos);

            DoombotEntity doombot = ModEntities.DOOMBOT.get().create(
                    serverLevel, EntitySpawnReason.TRIGGERED);
            if (doombot == null) {
                continue;
            }

            doombot.setPos(surface.getX() + 0.5D, surface.getY(), surface.getZ() + 0.5D);
            doombot.setYRot(serverLevel.random.nextFloat() * 360.0F);
            doombot.setPersistenceRequired();

            // Only add the mob at a position where its full hitbox is clear.
            if (serverLevel.noCollision(doombot) && serverLevel.addFreshEntity(doombot)) {
                spawned++;
            }
        }

        return spawned;
    }
}