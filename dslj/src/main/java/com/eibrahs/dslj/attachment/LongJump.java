package com.eibrahs.dslj.attachment;

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import by.dragonsurvivalteam.dragonsurvival.common.entity.DragonEntity;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.FlightData;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.MovementData;
import by.dragonsurvivalteam.dragonsurvival.registry.dragon.body.DragonBodies;
import by.dragonsurvivalteam.dragonsurvival.registry.dragon.body.DragonBody;
import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.network.LongJumpAnimationPayload;
import com.eibrahs.dslj.registry.DsLongJumpAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;


public class LongJump {
    public static final ResourceLocation modifier_fall_distance = DsLongJump.getResource("fall_protection");
    public static final ResourceLocation modifier_fall_damage = DsLongJump.getResource("fall_damage_multiplier");
    private static final float MAX_BOOST_TICK = 12;
    public static float FOOD_COST = 0.005f;
    public static double FALL_PROTECTION = 10.0;
    private float jump_val;
    private float boost_timer;
    private int jump_coolDown = 0;
    private ResourceKey<DragonBody> body;
    LJState state;
    LJBodyData bodyData;

    public static final Codec<LongJump> CODEC = RecordCodecBuilder.create(instance->instance.group(
            Codec.FLOAT.fieldOf("jump_val").forGetter(LongJump::jump_val)
    ).apply(instance,LongJump::new));
    public static final StreamCodec<RegistryFriendlyByteBuf,LongJump> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT,LongJump::jump_val,
                    LongJump::new
            );

    enum LJState {
        Ground,
        Jump,
        Boost,
        Keep,
        Deboost,
        Land,
    }
    public LongJump(){
        jump_val = 0;
        boost_timer = 0;
        state = LJState.Ground;
        bodyData = LJBodyData.Bodies.get(DragonBodies.CENTER);
    }
    public LongJump(float jump_val){
        this();
        this.jump_val = jump_val;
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
    private void updateBody(Player player){
        this.body = DragonStateProvider.getData(player).body().getKey();
        this.bodyData = LJBodyData.Bodies.get(this.body);
        if (jump_val> bodyData.jumpValMax) jump_val= bodyData.jumpValMax;

        player.setInvisible(false);
        player.setInvulnerable(false);
        player.setNoGravity(false);
    }
    public void startJump(Player player){
        if (!isDragon(player)) return;
        if (isFlying(player)) return;
        if (jump_coolDown!=0) return;
        if (player.getFoodData().getFoodLevel() <= 6) return;
        if (isSwimming(player)&& !bodyData.canJumpAtSwimming) return;
        boolean canWallJump = (bodyData.canWallJump && isTouchingWall(player));
        if (!player.onGround()
                && !(bodyData.canJumpOnAir
                    || canWallJump)
        ) return;
        if (jump_val<=bodyData.jumpValCost) return;
        boolean canGlide = state==LJState.Deboost && bodyData.canGlide;
        boolean canPhaseStep = state==LJState.Deboost && bodyData.canPhaseStep;
        if (state!=LJState.Ground
                && (!canGlide && !canWallJump && ! canPhaseStep)
        ) return;
        jump_val-= bodyData.jumpValCost;
        state = LJState.Jump;
        jump_coolDown = 10;
        player.playSound(SoundEvents.GOAT_LONG_JUMP,1.0f,0.1f);
        player.playSound(SoundEvents.WIND_CHARGE_BURST.value(),0.5f,0.1f);
        player.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(),0.2f,0.3f);
    }
    public void stopBoost(){
        if (bodyData.canPhaseStep) return;
        if (state==LJState.Boost || (state == LJState.Keep)) {
            this.boost_timer = MAX_BOOST_TICK;
            state = LJState.Deboost;
        }
    }
    public void tick(Player player){
        if (this.body != DragonStateProvider.getData(player).bodyKey()){
            updateBody(player);
            state = LJState.Land;
        }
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
        if (player.isCreative()) jump_val= bodyData.jumpValMax;
    }
    private void onGround(Player player){
        jumpValRes(player);
    }
    private void onJump(Player player){
        Vec3 movement = player.getDeltaMovement();
        boost_timer = 0;
        state = LJState.Boost;

        double scale = bodyData.jumpHeightScale;
        if (bodyData.canJumpAtSwimming&&isSwimming(player))
            scale = Math.clamp(getGrowthScale(player),2.0,3.5)* bodyData.jumpHeightScale;
        double jumpStrength = getJumpStrength(player) * scale;

        setDeltaMovement(player,new Vec3(movement.x,jumpStrength,movement.z));
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).addOrUpdateTransientModifier(createModifier(modifier_fall_distance,FALL_PROTECTION));
        player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).addOrUpdateTransientModifier(createModifier(modifier_fall_damage,bodyData.fallDamageRate));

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
    private void onKeep(Player player){
        if (bodyData.canGlide){
            boost_timer ++;
            double fallSpeed = 0.01*boost_timer;
            setDeltaMovement(player,player.getDeltaMovement().multiply(1,0,1).add(0,-fallSpeed,0));
            if (fallSpeed<1.0) player.fallDistance = 0;
            if (jump_val >0)jump_val -= bodyData.jumpValKeepCost;
            else {
                jump_val = 0;
                state = LJState.Deboost;
            }
            if(isSwimming(player) || player.onGround() || isFlying(player) || isCreativeFly(player)){
                state = LJState.Land;
            }
        } else if (bodyData.canPhaseStep){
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
            if (jump_val < bodyData.jumpValMax) jump_val+= bodyData.jumpValRes;
            if (jump_val > bodyData.jumpValMax) jump_val = bodyData.jumpValMax;
            if (boost_timer >= 20){
                player.setInvisible(false);
                player.setInvulnerable(false);
                player.setNoGravity(false);
                state = LJState.Deboost;
            }
        } else {
            state = LJState.Deboost;
        }
    }
    private void onDeboost(Player player){
        deboost(player);
        if(isSwimming(player) || player.onGround() || isFlying(player) || isCreativeFly(player)){
            state = LJState.Land;
        }
    }
    private void onLand(Player player){
        boost_timer = 0;
        state = LJState.Ground;
        if (bodyData.stopOnLand)setDeltaMovement(player,player.getDeltaMovement().lerp(Vec3.ZERO,0.5));
        if (!isSwimming(player)&&!isFlying(player)&&!isCreativeFly(player)) {
            if (bodyData.stopOnLand) player.playSound(SoundEvents.HORSE_JUMP,0.6f,0.9f);
            else player.playSound(SoundEvents.SLIME_JUMP_SMALL,0.6f,0.8f);
        }
        player.getAttribute(Attributes.SAFE_FALL_DISTANCE).removeModifier(modifier_fall_distance);
        player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).removeModifier(modifier_fall_damage);
    }
    private void boost(Player player){
        Vec3 movementAcc = calculateMovementAcc(player);
        jump_val -= bodyData.jumpValBoostCost;
        if (jump_val<0) jump_val = 0;
        boost_timer+= bodyData.boostTickRate;

        double speed = player.getDeltaMovement().multiply(1.0f,0.0f,1.0f).length();
        if (speed < 2 && movementAcc.length()!=0) {
            addDeltaMovement(player,movementAcc);
        }
    }
    private void deboost(Player player){
        boost_timer = MAX_BOOST_TICK;
        Vec3 movement = player.getDeltaMovement();
        Vec3 targetMovement = new Vec3(0.0, movement.y, 0.0);
        setDeltaMovement(player, movement.lerp(targetMovement, bodyData.deboostDelta));
        player.setJumping(false);
    }
    private Vec3 calculateMovementAcc(Player player){
        float t = boost_timer/MAX_BOOST_TICK;
        double scale= getJumpStrength(player) * (1.0f - 0.5f * t) / 0.42 * (0.5f + 0.5f*player.getScale()) * (isSwimming(player)?0.2f:1.0f);
        Vec3 forward = getForward(player).multiply(1.0f,0.0f,1.0f).normalize();

        return forward.scale(0.2 * scale);
    }
    private void jumpValRes(Player player){{
        if (jump_val < bodyData.jumpValMax) {
            jump_val += bodyData.jumpValRes;
            if (jump_val > bodyData.jumpValMax) jump_val = bodyData.jumpValMax;
            player.getFoodData().addExhaustion(FOOD_COST);
        }}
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
    public static double getGrowthScale(Player player){
        return DragonStateProvider.getData(player).getGrowth() * 0.1;
    }
    public static boolean isDragon(Player player){
        return DragonStateProvider.isDragon(player);
    }
    public static boolean isSwimming(Player player){
        return (player.isInFluidType() && !player.onGround());
        //return (!player.getEyeInFluidType().isAir() && !player.onGround());
    }
    public static boolean isFlying(Player player){
        return FlightData.getData(player).areWingsSpread;
    }
    public static boolean isCreativeFly(Player player){
        return player.getAbilities().flying && player.mayFly();
    }
    public static boolean isTouchingWall(Player player){
        double scale = getGrowthScale(player)*0.5;
        AABB box = player.getBoundingBox().inflate(scale,0, scale);
        return !player.level().noCollision(player, box);
    }
    public static void set(Player player){
        if (player.hasData(DsLongJumpAttachments.LONG_JUMP)) return;
        LongJump lj = createDefault();
        player.setData(DsLongJumpAttachments.LONG_JUMP,lj);
        lj.updateBody(player);
    }
    public static void remove(Player player){
        if (!player.hasData(DsLongJumpAttachments.LONG_JUMP)) return;
        player.removeData(DsLongJumpAttachments.LONG_JUMP);
    }
    public static AttributeModifier createModifier(ResourceLocation modifier,double amount){
        return new AttributeModifier(modifier, amount, AttributeModifier.Operation.ADD_VALUE);
    }
    public boolean isFull(){
        return jump_val>= bodyData.jumpValMax;
    }
    public boolean isBoosting(){
        return state==LJState.Boost;
    }
    public float getUICurrentBarRate(){
        return jump_val%100 / 100;
    }
    public float getFovRate(){return bodyData.fovRate * (1.0f - boost_timer/MAX_BOOST_TICK);}
    public int getUIFullBarNum(){
        return Math.floorDiv((int)jump_val,100);
    }
    public int getUIBarNum(){
        return (int) (bodyData.jumpValMax/100.0f);
    }

    public static void initConfig(){
        FALL_PROTECTION = DsLJConfig.LJ_FALL.getAsDouble();
        FOOD_COST = (float)DsLJConfig.LJ_FOOD.getAsDouble()*0.01f;
    }
}
