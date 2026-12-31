package com.eibrahs.dslj.attachment.bodies;

import com.eibrahs.dslj.DsLJConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

public class LJNorthBody extends LJBody{
    private static float JumpValCost = 30.0f ;
    private static float CostRate = 1.0f;
    private static float JumpValMax = 300.0f;
    private static float JumpValRes = 1.0f;
    public LJNorthBody(){
        super();
    }
    @Override
    protected boolean canStartJump(Player player){
        if (!super.canStartJump(player)) return false;
        return state == LJState.Ground;
    }

    protected void playLandSound(Player player){
        player.playSound(SoundEvents.SLIME_JUMP_SMALL,0.6f,0.8f);
    }
    @Override
    float getJumpValMax() {return JumpValMax;}
    @Override
    float getJumpValCost() {return JumpValCost * CostRate;}
    @Override
    float getJumpValRes() {return JumpValRes;}


    protected float getBoostTickRate(){return 2.0f;}
    protected double getJumpScale(Player player){
        if (isSwimming(player)) return Math.clamp(getGrowthScale(player),2.0,3.5) * 1.2;
        return 1.2;
    }
    protected double getDeboostDelta(){return 0.02;}
    protected boolean isStopOnLand(){return false;}
    public float getFovRate(){return 0.0f;}
    public static void initConfig(){
        CostRate = (float) DsLJConfig.NORTH_COST.getAsDouble();
        JumpValRes = (float)DsLJConfig.NORTH_RES.getAsDouble();
        JumpValMax = 100.0f * DsLJConfig.NORTH_MAX.getAsInt();
    }
}
