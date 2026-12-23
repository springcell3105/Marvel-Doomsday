package com.springcell.avengersdoomsday.network;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID)
public final class AntManAbilities {
    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();
    private AntManAbilities() {}

    private static final class State {
        String power = "none";
        String form = "normal";
        int duration = 0;
        int cooldown = 0;
    }

    public static void handle(AbilityPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
        int action = payload.action();

        if (action >= 10) {
            if (action == 10) {
                if ("ant_man".equals(state.power) && !"normal".equals(state.form)) {
                    setNormal(player, state, false);
                }
                state.power = "spider_man";
                updateTabName(player, state);
            } else if ("spider_man".equals(state.power)) {
                SpiderManAbilities.handle(action, player);
            }
            return;
        }

        if (action == 0) {
            if ("ant_man".equals(state.power) && !"normal".equals(state.form)) {
                setNormal(player, state, false);
            }
            state.power = "ant_man";
            updateTabName(player, state);
            return;
        }
        if (!"ant_man".equals(state.power)) return;
        if (action == 3) {
            setNormal(player, state, false);
            updateTabName(player, state);
            return;
        }
        if (state.cooldown > 0 || (action != 1 && action != 2)) return;

        state.cooldown = 700;
        if (action == 1) {
            state.form = "small";
            state.duration = 1200;
            player.getAttribute(Attributes.SCALE).setBaseValue(0.25D);
            player.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.22D);
            player.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0D);
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 1200, 0, false, false, true));
        } else {
            state.form = "giant";
            state.duration = 600;
            player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(60.0D);
            player.setHealth(Math.min(60.0F, player.getHealth() + 40.0F));
            player.getAttribute(Attributes.SCALE).setBaseValue(3.0D);
            player.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.20D);
            player.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(20.0D);
            player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).setBaseValue(8.0D);
            player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).setBaseValue(10.0D);
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 600, 1, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 600, 2, false, false, true));
        }
    }

    private static void setNormal(ServerPlayer player, State state, boolean resetCooldown) {
        state.form = "normal";
        state.duration = 0;
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0D);
        if (player.getHealth() > 20.0F) player.setHealth(20.0F);
        player.getAttribute(Attributes.SCALE).setBaseValue(1.0D);
        player.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.1D);
        player.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0D);
        player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).setBaseValue(3.0D);
        player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).setBaseValue(4.5D);
        player.removeEffect(MobEffects.JUMP_BOOST);
        if (resetCooldown) state.cooldown = 0;
    }

    private static void updateTabName(ServerPlayer player, State state) {
        clearPowerTab(player);
        clearSpiderManTab(player);
        if ("ant_man".equals(state.power)) {
            Scoreboard scoreboard = player.level().getScoreboard();
            PlayerTeam team = scoreboard.getPlayerTeam("antman_power");
            if (team == null) {
                team = scoreboard.addPlayerTeam("antman_power");
                team.setPlayerPrefix(Component.literal("[Ant-Man] ").withStyle(ChatFormatting.GREEN));
            }
            scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
        } else if ("spider_man".equals(state.power)) {
            Scoreboard scoreboard = player.level().getScoreboard();
            PlayerTeam team = scoreboard.getPlayerTeam("spiderman_power");
            if (team == null) {
                team = scoreboard.addPlayerTeam("spiderman_power");
                team.setPlayerPrefix(Component.literal("[Spider-Man] ").withStyle(ChatFormatting.RED));
            }
            scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
        }
    }

    private static void clearPowerTab(ServerPlayer player) {
        Scoreboard scoreboard = player.level().getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam("antman_power");
        if (team != null && scoreboard.getPlayersTeam(player.getScoreboardName()) == team) {
            scoreboard.removePlayerFromTeam(player.getScoreboardName(), team);
        }
    }

    private static void clearSpiderManTab(ServerPlayer player) {
        Scoreboard scoreboard = player.level().getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam("spiderman_power");
        if (team != null && scoreboard.getPlayersTeam(player.getScoreboardName()) == team) {
            scoreboard.removePlayerFromTeam(player.getScoreboardName(), team);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        State state = STATES.get(player.getUUID());
        if (state == null) return;
        if ("spider_man".equals(state.power)) {
            updateTabName(player, state);
            SpiderManAbilities.applyPassiveAbilities(player);
        }
        if ("ant_man".equals(state.power)) {
            updateTabName(player, state);
            if (state.cooldown > 0) state.cooldown--;
            if (state.duration > 0) {
                state.duration--;
                if (state.duration == 0) setNormal(player, state, false);
            }
        }
    }
}
