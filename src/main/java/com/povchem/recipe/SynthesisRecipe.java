package com.povchem.recipe;

import net.minecraft.world.item.ItemStack;
import java.util.List;

public record SynthesisRecipe(ItemStack output, boolean shaped, int energyCost, List<ChemStack> grid) {
    public ItemStack createOutput() {
        return output.copy();
    }
}