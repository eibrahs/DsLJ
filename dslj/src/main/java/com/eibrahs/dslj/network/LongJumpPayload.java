package com.eibrahs.dslj.network;

import com.eibrahs.dslj.DsLongJump;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record LongJumpPayload(boolean isStart) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<LongJumpPayload> TYPE =
            new CustomPacketPayload.Type<>(DsLongJump.getResource("lj"));

    public static final StreamCodec<ByteBuf,LongJumpPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,LongJumpPayload::isStart,
                    LongJumpPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}