package com.povchem.item;

import com.povchem.recipe.ChemRecipeRegistry;
import com.povchem.recipe.ChemStack;
import com.povchem.recipe.DecomposerRecipe;
import com.povchem.recipe.SynthesisRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ChemistJournalItem extends Item {
    public ChemistJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ItemStack offhand = player.getOffhandItem();
            if (!offhand.isEmpty()) {
                inspectStack(player, offhand, level);
            } else {
                player.sendSystemMessage(Component.translatable("message.povchem.journal_hint").withStyle(ChatFormatting.AQUA));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static void inspectStack(Player player, ItemStack target, Level level) {
        DecomposerRecipe dec = ChemRecipeRegistry.getDecomposer(target, level);
        SynthesisRecipe syn = ChemRecipeRegistry.getSynthesisForOutput(target);
        if (dec == null && syn == null) {
            player.sendSystemMessage(Component.literal(target.getHoverName().getString() + ": No chemical formula").withStyle(ChatFormatting.GRAY));
            return;
        }
        player.sendSystemMessage(Component.literal("=== " + target.getHoverName().getString() + " ===").withStyle(ChatFormatting.GOLD));
        if (dec != null && !dec.variants.isEmpty()) {
            StringBuilder sb = new StringBuilder("Decompose (" + Math.round(dec.chance * 100) + "%): ");
            for (ChemStack cs : dec.variants.get(0)) {
                sb.append(cs.toItemStack().getHoverName().getString()).append(" x").append(cs.count()).append(", ");
            }
            player.sendSystemMessage(Component.literal(sb.toString()).withStyle(ChatFormatting.GREEN));
        }
        if (syn != null) {
            player.sendSystemMessage(Component.literal("Synthesis (" + syn.energyCost() + " E, " + (syn.shaped() ? "Shaped" : "Shapeless") + ")").withStyle(ChatFormatting.AQUA));
        }
    }
}