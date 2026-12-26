package com.eibrahs.dslj.event;

import by.dragonsurvivalteam.dragonsurvival.common.entity.DragonEntity;
import by.dragonsurvivalteam.dragonsurvival.registry.DSCreativeTabs;
import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.DsLongJumpClient;
import com.eibrahs.dslj.attachment.LongJump;
import com.eibrahs.dslj.client.gui.LongJumpBarLayer;
import com.eibrahs.dslj.network.LongJumpAnimationPayload;
import com.eibrahs.dslj.network.LongJumpPayload;
import com.eibrahs.dslj.registry.DsLongJumpItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.EventPriority;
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
    public static void handleLongJumpAnimation(LongJumpAnimationPayload longJumpAnimationPayload, IPayloadContext context) {
        DragonEntity.DRAGONS_JUMPING.put(longJumpAnimationPayload.playerId(),true);
    }

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event){
        initConfig(event);
    }
    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event){
        initConfig(event);
    }
    private static void initConfig(ModConfigEvent event){
        if (event.getConfig().getSpec() == DsLJConfig.SPEC){
            LongJump.initConfig();
            LongJumpBarLayer.initConfig();
        }
        if (event.getConfig().getSpec() == DsLJConfig.SPEC_CLIENT){
            DsLongJumpClient.initConfig();
        }
    }
    @SubscribeEvent
    public static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> ds_tab = DSCreativeTabs.DS_TAB.getKey();
        if (event.getTabKey().equals(ds_tab)) {
            event.accept(DsLongJumpItems.LONGJUMP_GRANT.get());
        }
    }
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onComputeFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        LongJump lj = LongJump.getData(player);
        if (null==lj) return;
        if (!lj.isBoosting()) return;
        if (LongJump.isSwimming(player)) return;
        if (LongJump.isNorth(player)) return;
        float newFov = DsLongJumpClient.FOV_SCALE;
        if (event.getNewFovModifier()> newFov) return;
        event.setNewFovModifier(newFov);
    }
}
