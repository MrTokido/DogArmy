package com.dogarmy;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DogCommandPayload(int command) implements CustomPacketPayload {
    public static final Type<DogCommandPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DogArmyMod.MODID, "dog_command"));
    public static final StreamCodec<ByteBuf, DogCommandPayload> CODEC =
            ByteBufCodecs.VAR_INT.map(DogCommandPayload::new, DogCommandPayload::command);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
