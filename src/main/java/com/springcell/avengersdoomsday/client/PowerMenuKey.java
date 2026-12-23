package com.springcell.avengersdoomsday.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.springcell.avengersdoomsday.MarvelDoomsday;
import com.springcell.avengersdoomsday.network.AbilityPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID, value = Dist.CLIENT)
public final class PowerMenuKey {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, "main"));
    private static final Lazy<KeyMapping> OPEN_MENU = key("key.avengers_doomsday.open_power_menu", InputConstants.KEY_M);
    private static final Lazy<KeyMapping> SHRINK = key("key.avengers_doomsday.antman_shrink", InputConstants.KEY_R);
    private static final Lazy<KeyMapping> GIANT = key("key.avengers_doomsday.antman_giant", InputConstants.KEY_F);
    private static final Lazy<KeyMapping> NORMAL = key("key.avengers_doomsday.antman_normal", InputConstants.KEY_G);
    private static final Lazy<KeyMapping> SUIT = key("key.avengers_doomsday.spiderman_suit", InputConstants.KEY_H);

    private static Lazy<KeyMapping> key(String name, int code) {
        return Lazy.of(() -> new KeyMapping(name, InputConstants.Type.KEYSYM, code, CATEGORY));
    }

    private PowerMenuKey() {}

    @SubscribeEvent
    public static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU.get());
        event.register(SHRINK.get());
        event.register(GIANT.get());
        event.register(NORMAL.get());
        event.register(SUIT.get());
        NeoForge.EVENT_BUS.addListener(PowerMenuKey::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_MENU.get().consumeClick()) {
            if (minecraft.player != null && minecraft.screen == null) {
                minecraft.setScreen(new PowerSelectionScreen());
            }
        }
        if (minecraft.player == null || minecraft.screen != null) return;

        String selected = PowerSelection.getSelectedPower();
        if ("ant_man".equals(selected)) {
            while (SHRINK.get().consumeClick()) {
                if (PowerHud.isCooldownReady()) {
                    ClientPacketDistributor.sendToServer(new AbilityPayload(1));
                    PowerHud.startCooldown();
                }
            }
            while (GIANT.get().consumeClick()) {
                if (PowerHud.isCooldownReady()) {
                    ClientPacketDistributor.sendToServer(new AbilityPayload(2));
                    PowerHud.startCooldown();
                }
            }
            while (NORMAL.get().consumeClick()) {
                ClientPacketDistributor.sendToServer(new AbilityPayload(3));
            }
        } else if ("spider_man".equals(selected)) {
            while (SUIT.get().consumeClick()) {
                ClientPacketDistributor.sendToServer(new AbilityPayload(14));
            }
            while (SHRINK.get().consumeClick()) {
                if (PowerHud.isSpiderCooldownReady(11)) {
                    ClientPacketDistributor.sendToServer(new AbilityPayload(11));
                    PowerHud.startSpiderCooldown(11);
                }
            }
            while (GIANT.get().consumeClick()) {
                if (PowerHud.isSpiderCooldownReady(12)) {
                    ClientPacketDistributor.sendToServer(new AbilityPayload(12));
                    PowerHud.startSpiderCooldown(12);
                }
            }
            while (NORMAL.get().consumeClick()) {
                if (PowerHud.isSpiderCooldownReady(13)) {
                    ClientPacketDistributor.sendToServer(new AbilityPayload(13));
                    PowerHud.startSpiderCooldown(13);
                }
            }
        }
    }
}
