package com.eibrahs.dslj.attachment.bodies;

import com.eibrahs.dslj.DsLJConfig;
import net.minecraft.world.entity.player.Player;

public class LJWestBody extends LJBody{
    private static float JumpValCost = 15.0f ;
    private static float CostRate = 1.0f;
    private static float JumpValMax = 100.0f;
    private static float JumpValRes = 0.2f;
    private static float GlideCost = 0.5f;
    public LJWestBody(){
        super();
    }
    @Override
    protected boolean canStartJump(Player player){
        if (!super.canStartJump(player)) return false;
        if (isSwimming(player)) return false;
        return state == LJState.Ground || state==LJState.Deboost;
    }
    @Override
    protected void onKeep(Player player){
        boost_timer ++;
        double fallSpeed = 0.01*boost_timer;
        setDeltaMovement(player,player.getDeltaMovement().multiply(1,0,1).add(0,-fallSpeed,0));
        if (fallSpeed<1.0) player.fallDistance = 0;
        if (jump_val >0)jump_val -= GlideCost;
        else {
            jump_val = 0;
            state = LJState.Deboost;
        }
        if(isSwimming(player) || player.onGround() || isFlying(player) || isCreativeFly(player)){
            state = LJState.Land;
        }
    }
    @Override
    float getJumpValMax() {return JumpValMax;}
    @Override
    float getJumpValCost() {return JumpValCost * CostRate;}
    @Override
    float getJumpValRes() {return JumpValRes;}
    protected float getJumpBoostCost(){return 0.5f;}
    protected float getBoostTickRate(){return 2.0f;}
    protected double getJumpScale(Player player){return 1.6;}
    protected double getFallDamageRate(){return 0.2;}
    public static void initConfig(){
        CostRate = (float) DsLJConfig.WEST_COST.getAsDouble();
        JumpValRes = (float)DsLJConfig.WEST_RES.getAsDouble();
        JumpValMax = 100.0f * DsLJConfig.WEST_MAX.getAsInt();
    }
}
