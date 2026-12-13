package com.povchem.client.jei;

import com.povchem.PovChemMod;
import com.povchem.recipe.ChemStack;
import com.povchem.recipe.DecomposerRecipe;
import com.povchem.registry.PovChemBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class DecomposerCategory implements IRecipeCategory<DecomposerCategory.DisplayRecipe> {
    public record DisplayRecipe(ItemStack input, DecomposerRecipe recipe) {}

    public static final RecipeType<DisplayRecipe> TYPE =
            RecipeType.create(PovChemMod.MOD_ID, "decomposer", DisplayRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;

    public DecomposerCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(166, 68);
        this.icon = helper.createDrawableItemStack(new ItemStack(PovChemBlocks.CHEMICAL_DECOMPOSER));
    }

    @Override public RecipeType<DisplayRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("block.povchem.chemical_decomposer"); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, DisplayRecipe wrapper, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 75, 4).addItemStack(wrapper.input());
        if (wrapper.recipe().variants.isEmpty()) return;

        List<ChemStack> outputs = wrapper.recipe().variants.get(0);
        int idx = 0;
        for (int r = 0; r != 2; r++) {
            for (int c = 0; c != 9; c++) {
                if (idx >= outputs.size()) break;
                builder.addSlot(RecipeIngredientRole.OUTPUT, 3 + c * 18, 28 + r * 18)
                        .addItemStack(outputs.get(idx++).toItemStack());
            }
        }
    }

    @Override
    public void draw(DisplayRecipe wrapper, IRecipeSlotsView slotsView, GuiGraphics gfx, double mouseX, double mouseY) {
        int pct = Math.round(wrapper.recipe().chance * 100f);
        gfx.drawString(Minecraft.getInstance().font, pct + "%", 4, 10, 0x307030, false);
    }
}