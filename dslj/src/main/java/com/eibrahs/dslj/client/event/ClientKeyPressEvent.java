package com.eibrahs.dslj.client.event;

import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.registry.DsLongJumpAttachments;
import com.eibrahs.dslj.attachment.LongJump;
import com.eibrahs.dslj.registry.DsLongJumpKeyMappings;
import com.eibrahs.dslj.network.LongJumpPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = DsLongJump.ModId,value = Dist.CLIENT)
public class ClientKeyPressEvent {
    private static boolean wasDown_lj;
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event){
        boolean isDown = DsLongJumpKeyMappings.LJ_KEY.get().isDown();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player==null) return;
        LongJump lj = LongJump.getData(player);
        if (null==lj) return;
        if (!wasDown_lj && isDown){
            lj.startJump(player);
            PacketDistributor.sendToServer(new LongJumpPayload(true));
        }else if (wasDown_lj && !isDown) {
            lj.stopBoost();
            PacketDistributor.sendToServer(new LongJumpPayload(false));
        }
        wasDown_lj = isDown;
    }
}
