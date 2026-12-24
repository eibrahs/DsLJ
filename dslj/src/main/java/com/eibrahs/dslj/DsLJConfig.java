package com.eibrahs.dslj;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DsLJConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue LJ_MAX = BUILDER
            .comment("耐力条数量,默认2")
            .defineInRange("lj_max",2,1,10);
    public static final ModConfigSpec.DoubleValue LJ_SCALE = BUILDER
            .comment("长跃加速比率,默认1.0")
            .defineInRange("lj_scale",1.0,0.1,10.0);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
