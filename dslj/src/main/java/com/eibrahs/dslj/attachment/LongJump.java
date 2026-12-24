package com.eibrahs.dslj.attachment;

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.FlightData;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.MovementData;
import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.DsLongJump;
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
        if (FlightData.getData(player).areWingsSpread) return;
        if (!player.onGround()) return;
        if (state!=LJState.OnGround) return;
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
        double jumpStrength = getJumpStrength(player);
        player.setOnGround(false);
        player.setJumping(true);
        setDeltaMovement(player,new Vec3(movement.x,jumpStrength,movement.z));
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).addOrUpdateTransientModifier(createModifier(FALL_PROTECTION));
    }
    private void onAir(Player player){
        if (boost_timer < MAX_BOOST_TICK && jump_val >=5) {
            boost(player);
        }else{
            deboost(player);
        }
        if(player.swinging){
            player.setJumping(false);
        }
        if (boost_timer>= MAX_BOOST_TICK && player.onGround()){
            state = LJState.OnLand;
        }
    }
    private void onLand(Player player){
        boost_timer = 0;
        state = LJState.OnGround;
        setDeltaMovement(player,player.getDeltaMovement().lerp(Vec3.ZERO,0.5));
        player.playSound(SoundEvents.HORSE_JUMP,0.6f,0.9f);
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).removeModifier(modifier);
    }
    private Vec3 calculateMovementAcc(Player player){
        float t = boost_timer/MAX_BOOST_TICK;
        double scale= getJumpStrength(player) * (1.0f - 0.5f * t) / 0.42 * (0.5f + 0.5f*player.getScale()) * JUMP_SCALE;
        Vec3 forward = getForward(player).multiply(1.0f,0.0f,1.0f).normalize();

        return forward.scale(0.2 * scale);
    }
    private void boost(Player player){
        Vec3 movementAcc = calculateMovementAcc(player);
        jump_val -= 5;
        boost_timer++;

        double speed = player.getDeltaMovement().multiply(1.0f,0.0f,1.0f).length();
        if (speed < 2 && movementAcc.length()!=0) {
            addDeltaMovement(player,movementAcc);
        }
    }
    private void deboost(Player player){
        boost_timer=MAX_BOOST_TICK;
        Vec3 movement = player.getDeltaMovement();
        Vec3 targetMovement = new Vec3(0.0,movement.y,0.0);
        setDeltaMovement(player,movement.lerp(targetMovement,0.1));
        player.setJumping(false);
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
    private static Vec3 getForward(Player player){
        MovementData movementData = MovementData.getData(player);
        if (movementData.isFirstPerson){
            return player.getForward();
        }
        Vec3 movement = player.getDeltaMovement();
        Vec3 hSpeed = movement.multiply(1,0,1);
        Vec3 bodyForward = getBodyForward(player);
        if (hSpeed.length()==0) return bodyForward;
        return hSpeed.normalize().lerp(bodyForward,0.8).normalize();
    }
    public static Vec3 getBodyForward(Player player) {
        return Vec3.directionFromRotation(0,(float)MovementData.getData(player).bodyYaw);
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
