package com.eibrahs.dslj.registry;

import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.item.LongJumpGrantItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DsLongJumpItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DsLongJump.ModId);

    public static final DeferredItem<LongJumpGrantItem> LONGJUMP_GRANT;
    static{
        LONGJUMP_GRANT = ITEMS.registerItem("longjump_grant",LongJumpGrantItem::new,new LongJumpGrantItem.Properties());
    }
}
