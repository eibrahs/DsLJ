package com.eibrahs.dslj.client.gui;

import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.attachment.LongJump;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class LongJumpBarLayer implements LayeredDraw.Layer{
    private static final ResourceLocation LJ_BAR = DsLongJump.getResource("hud/ljbar");
    public static final int Bar_Width = 40;
    public static final int Bar_Height = 2;
    public static int Bar_Num;
    @Override
    public void render(@NotNull GuiGraphics guiGraphics, @NotNull DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player==null || mc.options.hideGui || player.isSpectator() || player.isCreative()) return;

        LongJump lj = LongJump.getData(player);
        if (null==lj) return;
        if (lj.isFull()) return;

        int x = guiGraphics.guiWidth()/2;
        int y = guiGraphics.guiHeight() - mc.gui.leftHeight - 5;
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );

        int bar_per_width = (Bar_Width-(Bar_Num-1))/Bar_Num;
        int dx = x - Bar_Width/2;
        int full_bar_num = lj.getUIFullBarNum();
        float current_bar_rate = lj.getUICurrentBarRate();
        for(int i=0;i<Bar_Num;i++){
            guiGraphics.blitSprite(LJ_BAR,dx+i*bar_per_width+i,y,bar_per_width,Bar_Height);
            if (i<full_bar_num) guiGraphics.blitSprite(LJ_BAR,dx+i*bar_per_width+i,y,bar_per_width,Bar_Height);
            else if(i==full_bar_num) guiGraphics.blitSprite(
                    LJ_BAR,bar_per_width,Bar_Height,0,0,
                    dx+i*bar_per_width+i,y,(int)(bar_per_width*current_bar_rate
                    ),Bar_Height);
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();

    }
    public static void initConfig(){
        Bar_Num = DsLJConfig.LJ_MAX.getAsInt();
    }
}
