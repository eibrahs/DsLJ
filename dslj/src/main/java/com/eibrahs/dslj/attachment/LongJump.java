package com.eibrahs.dslj.attachment;

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import by.dragonsurvivalteam.dragonsurvival.registry.dragon.body.DragonBodies;
import by.dragonsurvivalteam.dragonsurvival.registry.dragon.body.DragonBody;
import com.eibrahs.dslj.DsLJConfig;
import com.eibrahs.dslj.attachment.bodies.*;
import com.eibrahs.dslj.registry.DsLongJumpAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;


public class LongJump {
    private static final Map<ResourceKey<DragonBody>, Supplier<LJBody>> FACTORIES = new HashMap<>();
    private static final List<Runnable> CONFIG_CALLBACKS = new ArrayList<>();
    static {
        register(DragonBodies.CENTER, LJCenterBody::new,LJCenterBody::initConfig);
        register(DragonBodies.NORTH, LJNorthBody::new,LJNorthBody::initConfig);
        register(DragonBodies.SOUTH, LJSouthBody::new,LJSouthBody::initConfig);
        register(DragonBodies.WEST, LJWestBody::new,LJWestBody::initConfig);
        register(DragonBodies.EAST, LJEastBody::new,LJEastBody::initConfig);
    }
    private static void register(ResourceKey<DragonBody> key, Supplier<LJBody> factory,Runnable configCallback) {
        FACTORIES.put(key, factory);
        CONFIG_CALLBACKS.add(configCallback);
    }
    public static LJBody create(ResourceKey<DragonBody> key) {
        Supplier<LJBody> factory = FACTORIES.get(key);
        if (factory == null) {
            return new LJCenterBody(); // 兜底，或抛异常
        }
        return factory.get();
    }
    private static boolean BodyDiff = true;
    private ResourceKey<DragonBody> body;
    LJBody bodyType;
    boolean active = true;

    public static final Codec<LongJump> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.fieldOf("active").forGetter(LongJump::streamCodec)
            ).apply(instance, LongJump::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, LongJump> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,LongJump::streamCodec,
                    LongJump::new
            );
    public LongJump(){
        body = DragonBodies.CENTER;
        bodyType = create(body);
    }
    public LongJump(boolean b){
        this();
        active = b;
    }
    public boolean streamCodec(){
        return active;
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
    private void updateBody(Player player){
        if (BodyDiff) {
            this.body = DragonStateProvider.getData(player).body().getKey();
        } else {
            this.body = DragonBodies.CENTER;
        }
        if (null != bodyType) bodyType.reset(player);
        this.bodyType = create(body);
        bodyType.reset(player);
    }
    public void startJump(Player player){
        bodyType.startJump(player);
  }
    public void stopBoost(){
        bodyType.stopBoost();
    }
    public void tick(Player player){
        if (BodyDiff && this.body != DragonStateProvider.getData(player).bodyKey()){
            updateBody(player);
        }else if (!BodyDiff && this.body != DragonBodies.CENTER){
            updateBody(player);
        }
        bodyType.tick(player);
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
    public static boolean isSwimming(Player player){return LJBody.isSwimming(player);}
    public boolean isFull(){
        return bodyType.isFull();
    }
    public boolean isBoosting(){
        return bodyType.isBoosting();
    }
    public float getUICurrentBarRate(){
        return bodyType.getUICurrentBarRate();
    }
    public float getFovRate(){return bodyType.getFovRate();}
    public int getUIFullBarNum(){
        return bodyType.getUIFullBarNum();
    }
    public int getUIBarNum(){
        return bodyType.getUIBarNum();
    }

    public static void initConfig(){
        LJBody.initConfig();
        CONFIG_CALLBACKS.forEach(Runnable::run);
        BodyDiff = DsLJConfig.ENABLE_BODY_DIFF.getAsBoolean();
    }
}
