package com.springcell.avengersdoomsday.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.springcell.avengersdoomsday.MarvelDoomsday;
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

@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class PowerMenuKey {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, "main"));

    private static final Lazy<KeyMapping> OPEN_MENU = Lazy.of(() ->
            new KeyMapping("key.avengers_doomsday.open_power_menu",
                    InputConstants.Type.KEYSYM, InputConstants.KEY_M, CATEGORY));

    private PowerMenuKey() {}

    @SubscribeEvent
    public static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU.get());
        NeoForge.EVENT_BUS.addListener(PowerMenuKey::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_MENU.get().consumeClick()) {
            if (minecraft.player != null && minecraft.screen == null) {
                minecraft.setScreen(new PowerSelectionScreen());
            }
        }
    }
}
