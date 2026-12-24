package com.eibrahs.dslj.item;

import com.eibrahs.dslj.attachment.LongJump;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class LongJumpGrantItem extends Item {
    public LongJumpGrantItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemStack = player.getItemInHand(usedHand);
        if (LongJump.hasData(player)){
            LongJump.remove(player);
        }else {
            LongJump.set(player);
            if (player.level().isClientSide) player.displayClientMessage(Component.literal(I18n.get("dslj.gui.longjump_grant_gained")), false);
        }
        return InteractionResultHolder.success(itemStack);
    }
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(Component.literal(I18n.get("item.dslj.longjump_grant.tooltip")));
    }
}
