package com.eibrahs.dslj;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DsLJConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue LJ_FOOD = BUILDER
            .comment("恢复耐力时消耗饥饿速度,默认0.5")
            .defineInRange("common.lj_food",0.5,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.BooleanValue ENABLE_BODY_DIFF = BUILDER
            .comment("启用体型差异,默认true")
            .define("common.body_diff",true);
    public static final ModConfigSpec.DoubleValue CENTER_COST = BUILDER
            .comment("中央体型耐力消耗系数,默认1.0")
            .defineInRange("center.val_cost",1.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue CENTER_RES = BUILDER
            .comment("中央体型耐力恢复系数,默认1.0")
            .defineInRange("center.val_res",1.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue CENTER_MAX = BUILDER
            .comment("中央体型耐力最大值,默认2")
            .defineInRange("center.val_max",2,1,10);
    public static final ModConfigSpec.DoubleValue SOUTH_COST = BUILDER
            .comment("南方体型耐力消耗系数,默认1.0")
            .defineInRange("south.val_cost",1.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue SOUTH_RES = BUILDER
            .comment("南方体型耐力恢复系数,默认1.2")
            .defineInRange("south.val_res",1.2,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue SOUTH_MAX = BUILDER
            .comment("南方体型耐力最大值,默认2")
            .defineInRange("south.val_max",2,1,10);
    public static final ModConfigSpec.DoubleValue NORTH_COST = BUILDER
            .comment("北方体型耐力消耗系数,默认1.0")
            .defineInRange("north.val_cost",1.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue NORTH_RES = BUILDER
            .comment("北方体型耐力恢复系数,默认1.0")
            .defineInRange("north.val_res",1.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue NORTH_MAX = BUILDER
            .comment("北方体型耐力最大值,默认3")
            .defineInRange("north.val_max",3,1,10);
    public static final ModConfigSpec.DoubleValue WEST_COST = BUILDER
            .comment("西方体型耐力消耗系数,默认1.0")
            .defineInRange("west.val_cost",1.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue WEST_RES = BUILDER
            .comment("西方体型耐力恢复系数,默认0.2")
            .defineInRange("west.val_res",0.2,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue WEST_MAX = BUILDER
            .comment("西方体型耐力最大值,默认1")
            .defineInRange("west.val_max",1,1,10);
    public static final ModConfigSpec.DoubleValue EAST_COST = BUILDER
            .comment("东方体型耐力消耗系数,默认1.0")
            .defineInRange("east.val_cost",1.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue EAST_RES = BUILDER
            .comment("东方体型耐力恢复系数,默认1.5")
            .defineInRange("east.val_res",1.5,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue EAST_MAX = BUILDER
            .comment("东方体型耐力最大值,默认3")
            .defineInRange("east.val_max",3,1,10);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static final ModConfigSpec.Builder BUILDER_CLIENT = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue FOV_SCALE = BUILDER_CLIENT
            .comment("长跃时增加FOV倍率最大值，默认0.35")
            .defineInRange("fov_scale",0.35,0.0,1.0);

    public static final ModConfigSpec SPEC_CLIENT = BUILDER_CLIENT.build();
}
