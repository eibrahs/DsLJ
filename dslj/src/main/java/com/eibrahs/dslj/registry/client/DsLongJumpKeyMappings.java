package com.eibrahs.dslj.registry.client;

import com.eibrahs.dslj.DsLongJump;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = DsLongJump.ModId,value = Dist.CLIENT)
public class DsLongJumpKeyMappings {
    public static final Lazy<KeyMapping> LJ_KEY = Lazy.of(()-> new KeyMapping(
            "dslj.keybind.longjump",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "dragonsurvival.keybind.category"
    ));
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event){
        event.register(LJ_KEY.get());
    }
}
