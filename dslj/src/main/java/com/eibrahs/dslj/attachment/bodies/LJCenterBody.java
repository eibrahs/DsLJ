package com.eibrahs.dslj.attachment.bodies;

import com.eibrahs.dslj.DsLJConfig;
import net.minecraft.world.entity.player.Player;

public class LJCenterBody extends LJBody{
    private static float JumpValCost = 30.0f ;
    private static float CostRate = 1.0f;
    private static float JumpValMax = 200.0f;
    private static float JumpValRes = 1.0f;
    public LJCenterBody(){
        super();
    }
    protected boolean canStartJump(Player player){
        if (!super.canStartJump(player)) return false;
        if (isSwimming(player)) return false;
        if (!player.onGround()) return false;
        return state == LJState.Ground;
    }

    @Override
    float getJumpValMax() {return JumpValMax;}
    @Override
    float getJumpValCost() {return JumpValCost * CostRate;}
    @Override
    float getJumpValRes() {return JumpValRes;}
    protected float getJumpBoostCost(){return 5.0f * CostRate;}
    public static void initConfig(){
        CostRate = (float)DsLJConfig.CENTER_COST.getAsDouble();
        JumpValRes = (float)DsLJConfig.CENTER_RES.getAsDouble();
        JumpValMax = 100.0f * DsLJConfig.CENTER_MAX.getAsInt();
    }
}
