package com.springcell.avengersdoomsday.network;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AbilityPayload(int action) implements CustomPacketPayload {
    public static final Type<AbilityPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, "ability_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AbilityPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, AbilityPayload::action, AbilityPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}