package com.eibrahs.dslj.attachment;

import by.dragonsurvivalteam.dragonsurvival.registry.dragon.body.DragonBodies;
import by.dragonsurvivalteam.dragonsurvival.registry.dragon.body.DragonBody;
import net.minecraft.resources.ResourceKey;

import java.util.HashMap;
import java.util.Map;

public class LJBodyData {
    public static Map<ResourceKey<DragonBody>, LJBodyData> Bodies;
    public static LJBodyData North;
    public static LJBodyData South;
    public static LJBodyData West;
    public static LJBodyData East;
    public static LJBodyData Center;

    public float jumpHeightScale = 1.2f;
    public float jumpValMax = 200.0f;
    public float jumpValRes = 1.0f;
    public float jumpValCost = 30.0f;
    public float jumpValBoostCost = 5.0f;
    public float jumpValKeepCost = 1.0f;
    public float boostTickRate = 1.0f;
    public float fovRate = 1.0f;
    public double fallDamageRate = 1.0f;
    public double deboostDelta = 0.2;
    public boolean canJumpAtSwimming = false;
    public boolean canJumpOnAir = false;
    public boolean canGlide = false;
    public boolean canWallJump = false;
    public boolean canPhaseStep = false;
    public boolean stopOnLand = true;

    static{
        Bodies = new HashMap<>();

        North = new LJBodyData();
            North.jumpValMax = 300.0f;
            North.boostTickRate = 2.0f;
            North.fovRate = 0.0f;
            North.deboostDelta = 0.02;
            North.canJumpAtSwimming = true;
            North.canJumpOnAir = true;
            North.stopOnLand = false;
            Bodies.put(DragonBodies.NORTH,North);

        South = new LJBodyData();
            South.jumpValRes = 1.2f;
            South.fallDamageRate = 0.5;
            South.canWallJump = true;
            Bodies.put(DragonBodies.SOUTH,South);

        West = new LJBodyData();
            West.jumpValMax = 100;
            West.jumpValRes = 0.2f;
            West.jumpValCost = 15.0f;
            West.jumpValBoostCost = 0.5f;
            West.jumpValKeepCost = 0.5f;
            West.jumpHeightScale = 1.6f;
            West.boostTickRate = 2.0f;
            West.canGlide = true;
            West.canJumpOnAir = true;
            West.fallDamageRate = 0.2;
            Bodies.put(DragonBodies.WEST,West);

        East = new LJBodyData();
            East.jumpValMax = 300;
            East.jumpValRes = 1.5f;
            East.jumpValCost = 100.0f;
            East.jumpValBoostCost = 0.0f;
            East.jumpValKeepCost = 0.0f;
            East.jumpHeightScale = 0.0f;
            East.boostTickRate = 12.0f;
            East.deboostDelta = 1.0f;
            East.fovRate = 0.0f;
            East.canJumpAtSwimming = true;
            East.canJumpOnAir = true;
            East.canPhaseStep = true;
            Bodies.put(DragonBodies.EAST,East);

        Center = new LJBodyData();
            Bodies.put(DragonBodies.CENTER,Center);
    }
}