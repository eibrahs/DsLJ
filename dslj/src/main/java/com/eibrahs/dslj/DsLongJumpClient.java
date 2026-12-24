package com.eibrahs.dslj;

import com.eibrahs.dslj.client.gui.LongJumpBarLayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@Mod(value = DsLongJump.ModId,dist = Dist.CLIENT)
@EventBusSubscriber(modid = DsLongJump.ModId,value = Dist.CLIENT)
public class DsLongJumpClient {
    public static float FOV_SCALE = 1.35f;
    public DsLongJumpClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
    }
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event){
        event.registerAbove(
                VanillaGuiLayers.SELECTED_ITEM_NAME,
                DsLongJump.getResource("lj_bar"),
                new LongJumpBarLayer()
        );
    }
    public static void initConfig(){
        FOV_SCALE = (float)DsLJConfig.FOV_SCALE.getAsDouble();
    }
}
