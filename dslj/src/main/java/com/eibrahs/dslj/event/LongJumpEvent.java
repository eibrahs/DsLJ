package com.eibrahs.dslj.event;

import by.dragonsurvivalteam.dragonsurvival.registry.DSCreativeTabs;
import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.registry.DsLongJumpAttachments;
import com.eibrahs.dslj.attachment.LongJump;
import com.eibrahs.dslj.client.gui.LongJumpBarLayer;
import com.eibrahs.dslj.network.LongJumpPayload;
import com.eibrahs.dslj.network.LongJumpSyncPayload;
import com.eibrahs.dslj.registry.DsLongJumpItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid = DsLongJump.ModId)
public class LongJumpEvent {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event){
        Player player = event.getEntity();
        LongJump lj = LongJump.getData(player);
        if (null==lj) return;
        lj.tick(player);
    }
    public static void handleLongJump(final LongJumpPayload payload, final IPayloadContext context){
        Player player = context.player();
        LongJump lj = LongJump.getData(player);
        if (null==lj) return;
        if (payload.isStart()) lj.startJump(player);
        else lj.stopBoost();
    }
    public static void handleLongJumpSync(final LongJumpSyncPayload payload,final  IPayloadContext context){
        LocalPlayer player = Minecraft.getInstance().player;
        if (player==null) return;
        Vec3 motion = new Vec3(payload.x(), payload.y(), payload.z());
        if (payload.isAdd()) player.addDeltaMovement(motion);
        else player.setDeltaMovement(motion);
    }

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event){
        if (event.getConfig().getSpec() == DsLJConfig.SPEC){
            LongJump.initConfig();
            LongJumpBarLayer.initConfig();
        }
    }
    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event){
        if (event.getConfig().getSpec() == DsLJConfig.SPEC){
            LongJump.initConfig();
            LongJumpBarLayer.initConfig();
        }
    }
    @SubscribeEvent
    public static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> ds_tab = DSCreativeTabs.DS_TAB.getKey();
        if (event.getTabKey().equals(ds_tab)) {
            event.accept(DsLongJumpItems.LONGJUMP_GRANT.get());
        }
    }
    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        LongJump lj = LongJump.getData(player);
        if (null==lj) return;
        if (!lj.isJumping()) return;
        event.setNewFovModifier(1.2f);
    }
}
