package com.eibrahs.dslj.attachment.bodies;

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import by.dragonsurvivalteam.dragonsurvival.common.entity.DragonEntity;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.FlightData;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.MovementData;
import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.network.LongJumpAnimationPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public abstract class LJBody {
    public static final ResourceLocation modifier_fall_distance = DsLongJump.getResource("fall_protection");
    public static final ResourceLocation modifier_fall_damage = DsLongJump.getResource("fall_damage_multiplier");
    protected static final float MAX_BOOST_TICK = 12;
    private static float Food_Cost = 0.05f;
    protected float jump_val;
    protected float boost_timer;
    protected int jump_coolDown;
    protected LJState state;
    protected enum LJState {
        Ground,
        Jump,
        Boost,
        Keep,
        Deboost,
        Land,
    }
    public LJBody(){
        jump_val = 0;
        boost_timer = 0;
        jump_coolDown = 0;
        state = LJState.Ground;
    }
    public final void startJump(Player player) {
        if (!canStartJump(player)) return;
        state = LJState.Jump;
        jump_val-= getJumpValCost();
        jump_coolDown = 10;
        playStartJumpSound(player);
    }

    public final void stopBoost() {
        if (!canStopBoost()) return;
        boost_timer = MAX_BOOST_TICK;
        state = LJState.Deboost;
    }
    public final void tick(Player player){
        switch (state){
            case LJState.Ground -> onGround(player);
            case LJState.Jump -> onJump(player);
            case LJState.Boost -> onBoost(player);
            case LJState.Keep -> onKeep(player);
            case LJState.Deboost -> onDeboost(player);
            case LJState.Land -> onLand(player);
            default -> {
                DsLongJump.LOGGER.info("something is broken");
                return;
            }
        }
        if (jump_coolDown >0) jump_coolDown--;
        if (player.isCreative()) jump_val= getJumpValMax();
    }
    public void reset(Player player){
        boost_timer = 0;
        jump_coolDown = 0;
        jump_val = 0;
        state = LJState.Ground;
        removeAttributes(player);
    }
    public static void initConfig(){
        Food_Cost = (float) DsLJConfig.LJ_FOOD.getAsDouble()*0.01f;
    }
    public boolean isFull(){
        return jump_val>= getJumpValMax();
    }
    public boolean isBoosting(){
        return state== LJState.Boost;
    }
    public float getUICurrentBarRate(){
        return jump_val%100 / 100;
    }
    public float getFovRate(){return 1.0f - boost_timer/MAX_BOOST_TICK;}
    public int getUIFullBarNum(){
        return Math.floorDiv((int)jump_val,100);
    }
    public int getUIBarNum(){
        return (int) (getJumpValMax()/100.0f);
    }



    private void onGround(Player player){
        jumpValRes(player);
    }
    protected final void jumpValRes(Player player){
        float jumpValMax = getJumpValMax();
        if (jump_val < jumpValMax) {
            jump_val += getJumpValRes();
            if (jump_val > jumpValMax) jump_val = jumpValMax;
            player.getFoodData().addExhaustion(Food_Cost);
        }
    }
    private void onJump(Player player){
        Vec3 movement = player.getDeltaMovement();
        boost_timer = 0;
        state = LJState.Boost;

        double scale = getJumpScale(player);
        double jumpStrength = getJumpStrength(player) * scale;
        setDeltaMovement(player,new Vec3(movement.x,jumpStrength,movement.z));

        setAttributes(player);
        syncJumpAnimation(player);
    }
    private void setAttributes(Player player){
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).addOrUpdateTransientModifier(createModifier(modifier_fall_distance,getFallDistance()));
        player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).addOrUpdateTransientModifier(createModifier(modifier_fall_damage,getFallDamageRate()));

    }
    private void syncJumpAnimation(Player player){
        if (player.level().isClientSide) {
            DragonEntity.DRAGONS_JUMPING.put(player.getId(), true);
        }else {
            PacketDistributor.sendToPlayersTrackingEntity(player, new LongJumpAnimationPayload(player.getId()));
        }
    }
    private void onBoost(Player player){
        if (jump_val >0){
            boost(player);
        }else{
            boost_timer=MAX_BOOST_TICK;
        }
        if (boost_timer>=MAX_BOOST_TICK){
            state = LJState.Keep;
        }
        if (isFlying(player)){
            state = LJState.Land;
        }
    }

    private Vec3 calculateMovementAcc(Player player){
        float t = boost_timer/MAX_BOOST_TICK;
        double scale= getJumpStrength(player) * (1.0f - 0.5f * t) / 0.42 * (0.5f + 0.5f*player.getScale()) * (isSwimming(player)?0.2f:1.0f);
        Vec3 forward = getForward(player).multiply(1.0f,0.0f,1.0f).normalize();

        return forward.scale(0.2 * scale);
    }
    protected final Vec3 getForward(Player player){
        MovementData movementData = MovementData.getData(player);
        Vec3 bodyForward = getBodyForward(player);
        if (movementData.isFirstPerson){
            return bodyForward.lerp(player.getForward(),0.5).normalize();
        }
        Vec3 movement = player.getDeltaMovement();
        Vec3 moveVec = movementData.desiredMoveVec;
        if (moveVec.length()==0 || (boost_timer<6 && movement.subtract(moveVec).length()>movement.length())) return bodyForward;
        return moveVec.yRot((float) Math.toRadians(-player.getYRot()));
    }
    private void onDeboost(Player player){
        deboost(player);
        if(isSwimming(player) || player.onGround() || isFlying(player) || isCreativeFly(player) || isClimbing(player)){
            state = LJState.Land;
        }
    }
    private void onLand(Player player){
        boost_timer = 0;
        state = LJState.Ground;
        if (isStopOnLand()) setDeltaMovement(player,player.getDeltaMovement().lerp(Vec3.ZERO,0.5));
        if (!isSwimming(player)&&!isFlying(player)&&!isCreativeFly(player)) {
            playLandSound(player);
        }
        removeAttributes(player);
    }
    private void removeAttributes(Player player){
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).removeModifier(modifier_fall_distance);
        player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).removeModifier(modifier_fall_damage);

    }

    public static double getGrowthScale(Player player){
        return DragonStateProvider.getData(player).getGrowth() * 0.1;
    }
    public static void setDeltaMovement(Player player,Vec3 movement){player.setDeltaMovement(movement);}
    public static void addDeltaMovement(Player player,Vec3 movement){player.addDeltaMovement(movement);}
    public static Vec3 getBodyForward(Player player) {return Vec3.directionFromRotation(0,(float)MovementData.getData(player).bodyYaw);}
    public static double getJumpStrength(Player player){return player.getAttributeValue(Attributes.JUMP_STRENGTH)+player.getJumpBoostPower();}
    public static boolean isDragon(Player player){return DragonStateProvider.isDragon(player);}
    public static boolean isFlying(Player player){return FlightData.getData(player).areWingsSpread;}
    public static boolean isSwimming(Player player){return (player.isInFluidType() && !player.onGround());}
    public static boolean isCreativeFly(Player player){return player.getAbilities().flying && player.mayFly();}
    public static boolean isClimbing(Player player){return player.onClimbable();}
    public static AttributeModifier createModifier(ResourceLocation modifier, double amount){
        return new AttributeModifier(modifier, amount, AttributeModifier.Operation.ADD_VALUE);
    }

    abstract float getJumpValMax();
    abstract float getJumpValCost();
    abstract float getJumpValRes();
    protected float getJumpBoostCost(){return 5.0f;}
    protected float getBoostTickRate(){return 1.0f;}
    protected double getJumpScale(Player player){return 1.2;}
    protected double getFallDistance(){return 10.0;}
    protected double getFallDamageRate(){return 1.0;}
    protected double getDeboostDelta(){return 0.2;}
    protected boolean isStopOnLand(){return true;}
    protected boolean canStartJump(Player player){
        return isDragon(player)
                && !isFlying(player)
                && jump_coolDown==0
                && player.getFoodData().getFoodLevel() > 6
                && jump_val>=getJumpValCost();
    }
    protected void playStartJumpSound(Player player){
        player.playSound(SoundEvents.GOAT_LONG_JUMP,1.0f,0.1f);
        player.playSound(SoundEvents.WIND_CHARGE_BURST.value(),0.5f,0.1f);
        player.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(),0.2f,0.3f);
    }
    protected boolean canStopBoost(){
        return state==LJState.Boost || state == LJState.Keep;
    }
    protected void boost(Player player){
        Vec3 movementAcc = calculateMovementAcc(player);
        jump_val -= getJumpBoostCost();
        if (jump_val<0) jump_val = 0;
        boost_timer+= getBoostTickRate();

        double speed = player.getDeltaMovement().multiply(1.0f,0.0f,1.0f).length();
        if (speed < 2 && movementAcc.length()!=0) {
            addDeltaMovement(player,movementAcc);
        }
    }
    protected void onKeep(Player player){
        state = LJState.Deboost;
    }
    protected void deboost(Player player){
        boost_timer = MAX_BOOST_TICK;
        Vec3 movement = player.getDeltaMovement();
        Vec3 targetMovement = new Vec3(0.0, movement.y, 0.0);
        setDeltaMovement(player, movement.lerp(targetMovement, getDeboostDelta()));
        player.setJumping(false);
    }
    protected void playLandSound(Player player){
        player.playSound(SoundEvents.HORSE_JUMP,0.6f,0.9f);
    }
}
