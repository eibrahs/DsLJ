package com.eibrahs.dslj;

import com.eibrahs.dslj.registry.DsLongJumpAttachments;
import com.eibrahs.dslj.registry.DsLongJumpItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod(DsLongJump.ModId)
public class DsLongJump {
    final public static String ModId = "dslj";
    public static final Logger LOGGER = LogUtils.getLogger();
    public DsLongJump(IEventBus modEventBus, ModContainer modContainer){

        DsLongJumpItems.ITEMS.register(modEventBus);
        DsLongJumpAttachments.ATTACHMENT_TYPES.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);

        modContainer.registerConfig(ModConfig.Type.COMMON,DsLJConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT,DsLJConfig.SPEC_CLIENT);
    }
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event){
        LOGGER.info("HELLO from server starting");
    }
    public static ResourceLocation getResource(String name){
        return ResourceLocation.fromNamespaceAndPath(ModId,name);
    }
}
