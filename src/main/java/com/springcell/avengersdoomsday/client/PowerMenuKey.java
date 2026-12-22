package com.springcell.avengersdoomsday.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.Lazy;

public final class PowerMenuKey {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, "main"));

    private static final Lazy<KeyMapping> OPEN_MENU = Lazy.of(() ->
            new KeyMapping("key.avengers_doomsday.open_power_menu",
                    InputConstants.Type.KEYSYM, InputConstants.KEY_M, CATEGORY));

    private PowerMenuKey() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(PowerMenuKey::registerKey);
        NeoForge.EVENT_BUS.addListener(PowerMenuKey::onClientTick);
    }

    private static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU.get());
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
