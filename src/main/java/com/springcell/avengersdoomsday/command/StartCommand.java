package com.springcell.avengersdoomsday.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.springcell.avengersdoomsday.entity.ModEntities;
import com.springcell.avengersdoomsday.entity.SteveRogersEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Comparator;

public final class StartCommand {
    private StartCommand() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("start")
                .executes(context -> start(context.getSource())));
    }

    private static int start(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = (ServerLevel) player.level();

        BlockPos target = level.getHeightmapPos(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlockPos.containing(player.getX() + 2.5D, player.getY(), player.getZ()));
        double x = target.getX() + 0.5D;
        double y = target.getY();
        double z = target.getZ() + 0.5D;

        SteveRogersEntity steve = level.getEntitiesOfClass(
                        SteveRogersEntity.class, player.getBoundingBox().inflate(128.0D))
                .stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
                .orElse(null);

        if (steve == null) {
            steve = ModEntities.STEVE_ROGERS.get().create(level, EntitySpawnReason.COMMAND);
            if (steve == null) {
                source.sendFailure(Component.literal("Steve Rogers oluşturulamadı."));
                return 0;
            }
            steve.setPos(x, y, z);
            steve.setYRot(player.getYRot());
            steve.setYHeadRot(player.getYRot());
            steve.setPersistenceRequired();
            if (!level.noCollision(steve) || !level.addFreshEntity(steve)) {
                source.sendFailure(Component.literal("Steve için uygun bir yer bulunamadı. Açık bir alanda tekrar /start yaz."));
                return 0;
            }
        } else {
            steve.moveTo(x, y, z, player.getYRot(), 0.0F);
        }

        SteveRogersEntity.resetMissionFor(player.getUUID());
        player.sendSystemMessage(Component.literal("Steve Rogers yanına ışınlandı. İlk görevi başlatmak için onunla konuş!"));
        return Command.SINGLE_SUCCESS;
    }
}
