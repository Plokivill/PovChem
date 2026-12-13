package com.povchem.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public class BlueprintItem extends Item {
    public final boolean isFusion;
    public BlueprintItem(boolean isFusion, Properties properties) {
        super(properties);
        this.isFusion = isFusion;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(isFusion ? "13 x 5 x 13" : "5 x 5 x 5").withStyle(ChatFormatting.GRAY));
    }
}