package com.springcell.avengersdoomsday.network;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetworking {
    private ModNetworking() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(AbilityPayload.TYPE, AbilityPayload.STREAM_CODEC,
                AntManAbilities::handle);
    }
}