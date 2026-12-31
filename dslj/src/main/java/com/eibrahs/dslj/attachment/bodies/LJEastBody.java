package com.eibrahs.dslj.attachment.bodies;

import com.eibrahs.dslj.DsLJConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class LJEastBody extends LJBody{
    private static float JumpValCost = 100.0f ;
    private static float CostRate = 1.0f;
    private static float JumpValMax = 300.0f;
    private static float JumpValRes = 1.5f;
    public LJEastBody(){
        super();
    }
    @Override
    public void reset(Player player){
        super.reset(player);
        player.setInvisible(false);
        player.setInvulnerable(false);
        player.setNoGravity(false);
    }
    @Override
    protected boolean canStartJump(Player player){
        if (!super.canStartJump(player)) return false;
        return state == LJState.Ground || state==LJState.Deboost;
    }
    protected boolean canStopBoost(){
        return false;
    }
    @Override
    protected void onKeep(Player player){
        player.setInvisible(true);
        player.setInvulnerable(true);
        player.setNoGravity(true);
        player.clearFire();
        double scale = Math.clamp(0.5+0.5*getGrowthScale(player),1.0,2.4);
        if (boost_timer==MAX_BOOST_TICK) setDeltaMovement(player, getForward(player).multiply(scale, 0, scale));
        else setDeltaMovement(player,player.getDeltaMovement());
        boost_timer ++;
        jumpValRes(player);
        Vec3 position = player.position();
        player.level().addParticle(ParticleTypes.LARGE_SMOKE,position.x,position.y,position.z,0,0,0);
        float jumpValMax = getJumpValMax();
        if (jump_val < jumpValMax) jump_val+= getJumpValRes();
        if (jump_val > jumpValMax) jump_val = jumpValMax;
        if (boost_timer >= 20){
            player.setInvisible(false);
            player.setInvulnerable(false);
            player.setNoGravity(false);
            state = LJState.Deboost;
        }
    }
    @Override
    float getJumpValMax() {return JumpValMax;}
    @Override
    float getJumpValCost() {return JumpValCost * CostRate;}
    @Override
    float getJumpValRes() {return JumpValRes;}
    protected float getJumpBoostCost(){return 0.0f;}
    protected float getBoostTickRate(){return 12.0f;}
    protected double getJumpScale(Player player){return 0.0;}
    protected double getDeboostDelta(){return 1.0;}
    public float getFovRate(){return 0.0f;}
    public static void initConfig(){
        CostRate = (float) DsLJConfig.EAST_COST.getAsDouble();
        JumpValRes = (float)DsLJConfig.EAST_RES.getAsDouble();
        JumpValMax = 100.0f * DsLJConfig.EAST_MAX.getAsInt();
    }
}
