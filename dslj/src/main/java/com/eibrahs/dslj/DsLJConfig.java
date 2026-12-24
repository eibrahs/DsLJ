package com.eibrahs.dslj;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DsLJConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue LJ_MAX = BUILDER
            .comment("耐力条数量,默认2条")
            .defineInRange("lj_max",2,1,10);
    public static final ModConfigSpec.DoubleValue LJ_SCALE = BUILDER
            .comment("长跃加速比率,默认1.0倍")
            .defineInRange("lj_scale",1.0,0.1,10.0);
    public static final ModConfigSpec.DoubleValue LJ_FALL = BUILDER
            .comment("长跃增加摔落减免,默认10.0格")
            .defineInRange("lj_fall",10.0,0.0,Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue LJ_FOOD = BUILDER
            .comment("每恢复1格耐力增加的饥饿等级,默认0.5")
            .defineInRange("lj_food",0.5,0.0,Double.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static final ModConfigSpec.Builder BUILDER_CLIENT = new ModConfigSpec.Builder();
    public static final ModConfigSpec.DoubleValue FOV_SCALE = BUILDER_CLIENT
            .comment("长跃时FOV缩放比率，默认1.35倍")
            .defineInRange("fov_scale",1.35,1.0,2.0);

    public static final ModConfigSpec SPEC_CLIENT = BUILDER_CLIENT.build();
}
