package com.eibrahs.dslj.attachment.bodies;

import com.eibrahs.dslj.DsLJConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class LJSouthBody extends LJBody{
    private static float JumpValCost = 30.0f ;
    private static float CostRate = 1.0f;
    private static float JumpValMax = 200.0f;
    private static float JumpValRes = 1.2f;
    public LJSouthBody(){
        super();
    }
    @Override
    protected boolean canStartJump(Player player){
        if (!super.canStartJump(player)) return false;
        if (isSwimming(player)) return false;
        if (player.onGround()) return  state == LJState.Ground;
        return isTouchingWall(player);
    }
    @Override
    float getJumpValMax() {return JumpValMax;}
    @Override
    float getJumpValCost() {return JumpValCost * CostRate;}
    @Override
    float getJumpValRes() {return JumpValRes;}
    public static boolean isTouchingWall(Player player){
        double scale = getGrowthScale(player)*0.5;
        AABB box = player.getBoundingBox().inflate(scale,0, scale);
        return !player.level().noCollision(player, box);
    }
    @Override
    protected double getFallDamageRate(){return 0.5;}
    protected float getJumpBoostCost(){return 5.0f * CostRate;}
    public static void initConfig(){
        CostRate = (float) DsLJConfig.SOUTH_COST.getAsDouble();
        JumpValRes = (float)DsLJConfig.SOUTH_RES.getAsDouble();
        JumpValMax = 100.0f * DsLJConfig.SOUTH_MAX.getAsInt();
    }
}
