package com.eibrahs.dslj;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DsLJConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue LJ_FALL = BUILDER
            .comment("跳跃时增加最小摔落高度,默认10.0格")
            .defineInRange("lj_fall",10.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue LJ_FOOD = BUILDER
            .comment("恢复耐力时消耗饥饿速度,默认0.5")
            .defineInRange("lj_food",0.5,0.0,Double.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static final ModConfigSpec.Builder BUILDER_CLIENT = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue FOV_SCALE = BUILDER_CLIENT
            .comment("长跃时增加FOV倍率最大值，默认0.35")
            .defineInRange("fov_scale",0.35,0.0,1.0);

    public static final ModConfigSpec SPEC_CLIENT = BUILDER_CLIENT.build();
}
