package com.eibrahs.dslj.network;

import com.eibrahs.dslj.DsLongJump;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record LongJumpAnimationPayload(int playerId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<LongJumpAnimationPayload> TYPE =
            new CustomPacketPayload.Type<>(DsLongJump.getResource("lj_anim"));
    public static final StreamCodec<ByteBuf,LongJumpAnimationPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT,LongJumpAnimationPayload::playerId,
                    LongJumpAnimationPayload::new
            );
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
