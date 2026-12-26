package com.eibrahs.dslj.registry;

import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.event.LongJumpEvent;
import com.eibrahs.dslj.network.LongJumpAnimationPayload;
import com.eibrahs.dslj.network.LongJumpPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = DsLongJump.ModId)
public class DsLongJumpPayloads {
    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event){
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                LongJumpPayload.TYPE,
                LongJumpPayload.STREAM_CODEC,
                LongJumpEvent::handleLongJump
        );
        registrar.playToClient(
                LongJumpAnimationPayload.TYPE,
                LongJumpAnimationPayload.STREAM_CODEC,
                LongJumpEvent::handleLongJumpAnimation
        );
    }
}
