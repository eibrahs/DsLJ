package com.eibrahs.dslj.attachment;

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import by.dragonsurvivalteam.dragonsurvival.common.entity.DragonEntity;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.FlightData;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.MovementData;
import by.dragonsurvivalteam.dragonsurvival.registry.dragon.body.DragonBodies;
import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.network.LongJumpAnimationPayload;
import com.eibrahs.dslj.registry.DsLongJumpAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;


public class LongJump {
    public static final ResourceLocation modifier = DsLongJump.getResource("fall_protection");
    private static final float MAX_BOOST_TICK = 12;
    public static float JUMP_SCALE = 1.0f;
    public static float MAX_JUMP_VAL = 200.0f;
    public static float FOOD_COST = 0.005f;
    public static double FALL_PROTECTION = 10.0;
    private float jump_val;
    private float boost_timer;
    LJState state;

    public static final Codec<LongJump> CODEC = RecordCodecBuilder.create(instance->instance.group(
        Codec.FLOAT.fieldOf("jump_val").forGetter(LongJump::jump_val)
    ).apply(instance,LongJump::new));
    public static final StreamCodec<RegistryFriendlyByteBuf,LongJump> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT,LongJump::jump_val,
                    LongJump::new
            );

    enum LJState {
        OnGround,
        OnJump,
        OnAir,
        OnLand,
    }
    public LongJump(){
        jump_val = 0;
        boost_timer = 0;
        state = LJState.OnGround;
    }
    public LongJump(float jump_val){
        this.jump_val = jump_val;
        boost_timer = 0;
        state = LJState.OnGround;
    }
    public static LongJump createDefault(){
        return new LongJump();
    }
    public static boolean hasData(Player player){
        return player.hasData(DsLongJumpAttachments.LONG_JUMP);
    }
    public static LongJump getData(Player player){
        if (!hasData(player)) return null;
        return player.getData(DsLongJumpAttachments.LONG_JUMP);
    }
    public float jump_val(){
        return jump_val;
    }
    public void startJump(Player player){
        if (!isDragon(player)) return;
        if (isFlying(player)) return;
        if (state!=LJState.OnGround) return;
        if (player.getFoodData().getFoodLevel() <= 6) return;
        if (isSwimming(player)&& !isNorth(player)) return;
        if (!player.onGround()&& !isNorth(player)) return;
        if (jump_val<=30) return;
        jump_val-=30;
        state = LJState.OnJump;
        player.playSound(SoundEvents.GOAT_LONG_JUMP,1.0f,0.1f);
        player.playSound(SoundEvents.WIND_CHARGE_BURST.value(),0.5f,0.1f);
        player.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(),0.2f,0.3f);
    }
    public void stopBoost(){
        if (state!=LJState.OnAir) return;
        this.boost_timer = MAX_BOOST_TICK;
    }
    public void tick(Player player){
        switch (state){
            case LJState.OnGround -> onGround(player);
            case LJState.OnJump -> onJump(player);
            case LJState.OnAir -> onAir(player);
            case LJState.OnLand -> onLand(player);
            default -> {
                DsLongJump.LOGGER.info("something is broken");
                return;
            }
        }
        if (player.isCreative()) jump_val=MAX_JUMP_VAL;
    }
    private void onGround(Player player){
        if (jump_val < MAX_JUMP_VAL) {
            jump_val ++;
            player.getFoodData().addExhaustion(FOOD_COST);
        }
    }
    private void onJump(Player player){
        Vec3 movement = player.getDeltaMovement();
        boost_timer = 0;
        state = LJState.OnAir;
        double jumpStrength = getJumpStrength(player) * (isNorth(player)&&isSwimming(player)?getGrowthScale(player)*3.5:1.2);
        player.setOnGround(false);
        player.setJumping(true);
        setDeltaMovement(player,new Vec3(movement.x,jumpStrength,movement.z));
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).addOrUpdateTransientModifier(createModifier(FALL_PROTECTION));
        if (player.level().isClientSide) {
            DragonEntity.DRAGONS_JUMPING.put(player.getId(), true);
        }else {
            PacketDistributor.sendToPlayersTrackingEntity(player, new LongJumpAnimationPayload(player.getId()));
        }
    }
    private void onAir(Player player){
        if (boost_timer < MAX_BOOST_TICK && jump_val >=5) {
            boost(player);
        }else{
            if(isSwimming(player)){
                player.setJumping(false);
                state = LJState.OnLand;
            }
            deboost(player);
        }
        if (boost_timer>= MAX_BOOST_TICK && player.onGround() || isFlying(player)){
            state = LJState.OnLand;
        }
    }
    private void onLand(Player player){
        boost_timer = 0;
        state = LJState.OnGround;
        if (!isNorth(player))setDeltaMovement(player,player.getDeltaMovement().lerp(Vec3.ZERO,0.5));
        if (!isSwimming(player)&&!isFlying(player)) {
            if (!isNorth(player)) player.playSound(SoundEvents.HORSE_JUMP,0.6f,0.9f);
            else player.playSound(SoundEvents.SLIME_JUMP_SMALL,0.6f,0.8f);
        }
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).removeModifier(modifier);
    }
    private void boost(Player player){
        Vec3 movementAcc = calculateMovementAcc(player);
        jump_val -= 5;
        boost_timer++;
        if (isNorth(player)) boost_timer++;

        double speed = player.getDeltaMovement().multiply(1.0f,0.0f,1.0f).length();
        if (speed < 2 && movementAcc.length()!=0) {
            addDeltaMovement(player,movementAcc);
        }
    }
    private void deboost(Player player){
        boost_timer = MAX_BOOST_TICK;
        Vec3 movement = player.getDeltaMovement();
        Vec3 targetMovement = new Vec3(0.0, movement.y, 0.0);
        setDeltaMovement(player, movement.lerp(targetMovement, isNorth(player) ? 0.02 : 0.2));
        player.setJumping(false);
    }
    private Vec3 calculateMovementAcc(Player player){
        float t = boost_timer/MAX_BOOST_TICK;
        double scale= getJumpStrength(player) * (1.0f - 0.5f * t) / 0.42 * (0.5f + 0.5f*player.getScale()) * JUMP_SCALE * (isSwimming(player)?0.2f:1.0f);
        Vec3 forward = getForward(player).multiply(1.0f,0.0f,1.0f).normalize();

        return forward.scale(0.2 * scale);
    }
    private Vec3 getForward(Player player){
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
    private static double getJumpStrength(Player player){
        return player.getAttributeValue(Attributes.JUMP_STRENGTH)+player.getJumpBoostPower();
    }
    private static void setDeltaMovement(Player player,Vec3 movement){
        player.setDeltaMovement(movement);
    }
    private static void addDeltaMovement(Player player,Vec3 movement){
        player.addDeltaMovement(movement);
    }
    public static Vec3 getBodyForward(Player player) {
        return Vec3.directionFromRotation(0,(float)MovementData.getData(player).bodyYaw);
    }
    public static float getGrowthScale(Player player){
        return 1.0f;
    }
    public static boolean isSwimming(Player player){
        return (player.isInFluidType() && !player.onGround());
        //return (!player.getEyeInFluidType().isAir() && !player.onGround());
    }
    public static boolean isNorth(Player player){
        return DragonStateProvider.getData(player).body().is(DragonBodies.NORTH);
    }
    public static boolean isFlying(Player player){
        return FlightData.getData(player).areWingsSpread;
    }
    public static void set(Player player){
        if (player.hasData(DsLongJumpAttachments.LONG_JUMP)) return;
        player.setData(DsLongJumpAttachments.LONG_JUMP,createDefault());
    }
    public static void remove(Player player){
        if (!player.hasData(DsLongJumpAttachments.LONG_JUMP)) return;
        player.removeData(DsLongJumpAttachments.LONG_JUMP);
    }
    public static AttributeModifier createModifier(double amount){
        return new AttributeModifier(modifier, amount, AttributeModifier.Operation.ADD_VALUE);
    }
    public boolean isFull(){
        return jump_val>= MAX_JUMP_VAL;
    }
    public boolean isBoosting(){
        return state==LJState.OnAir && boost_timer<MAX_BOOST_TICK;
    }
    public float getUICurrentBarRate(){
        return jump_val%100 / 100;
    }
    public int getUIFullBarNum(){
        return Math.floorDiv((int)jump_val,100);
    }
    public static boolean isDragon(Player player){
        return DragonStateProvider.isDragon(player);
    }

    public static void initConfig(){
        MAX_JUMP_VAL = DsLJConfig.LJ_MAX.getAsInt()*100.0f;
        FALL_PROTECTION = DsLJConfig.LJ_FALL.getAsDouble();
        JUMP_SCALE = (float)DsLJConfig.LJ_SCALE.getAsDouble();
        FOOD_COST = (float)DsLJConfig.LJ_FOOD.getAsDouble()*0.01f;
    }
}
