package com.eibrahs.dslj.network;

import com.eibrahs.dslj.DsLongJump;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record LongJumpSyncPayload(double x,double y,double z,boolean isAdd) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<LongJumpSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(DsLongJump.getResource("lj_sync"));

    public static final StreamCodec<ByteBuf,LongJumpSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE,LongJumpSyncPayload::x,
                    ByteBufCodecs.DOUBLE,LongJumpSyncPayload::y,
                    ByteBufCodecs.DOUBLE,LongJumpSyncPayload::z,
                    ByteBufCodecs.BOOL,LongJumpSyncPayload::isAdd,
                    LongJumpSyncPayload::new
            );

    @Override
    public @NotNull CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
