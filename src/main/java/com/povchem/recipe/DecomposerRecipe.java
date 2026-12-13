package com.povchem.recipe;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class DecomposerRecipe {
    public final float chance;
    public final List<List<ChemStack>> variants;

    public DecomposerRecipe(float chance, List<List<ChemStack>> variants) {
        this.chance = chance;
        this.variants = variants;
    }

    public static DecomposerRecipe simple(ChemStack... outputs) {
        return new DecomposerRecipe(1.0f, List.of(List.of(outputs)));
    }

    public static DecomposerRecipe chance(float chance, ChemStack... outputs) {
        return new DecomposerRecipe(chance, List.of(List.of(outputs)));
    }

    @SafeVarargs
    public static DecomposerRecipe select(float chance, List<ChemStack>... options) {
        return new DecomposerRecipe(chance, List.of(options));
    }

    public List<ItemStack> rollOutputs(RandomSource rand) {
        if (variants.isEmpty() || rand.nextFloat() > chance) return List.of();
        List<ChemStack> chosen = variants.get(rand.nextInt(variants.size()));
        List<ItemStack> result = new ArrayList<>();
        for (ChemStack cs : chosen) {
            int rem = cs.count();
            while (rem > 0) {
                int take = Math.min(64, rem);
                ItemStack st = cs.toItemStack();
                st.setCount(take);
                result.add(st);
                rem -= take;
            }
        }
        return result;
    }
}