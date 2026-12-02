package com.zanpro.survivaldebugstick;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DebugStickActionC2SPayload(BlockPos pos, boolean updateValue, boolean reverse) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DebugStickActionC2SPayload> ID =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(SurvivalDebugStickMod.MOD_ID, "debug_stick_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DebugStickActionC2SPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, DebugStickActionC2SPayload::pos,
                    ByteBufCodecs.BOOL, DebugStickActionC2SPayload::updateValue,
                    ByteBufCodecs.BOOL, DebugStickActionC2SPayload::reverse,
                    DebugStickActionC2SPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}