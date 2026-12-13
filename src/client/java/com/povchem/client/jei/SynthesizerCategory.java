package com.povchem.client.jei;

import com.povchem.PovChemMod;
import com.povchem.recipe.ChemStack;
import com.povchem.recipe.SynthesisRecipe;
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
import net.minecraft.world.item.ItemStack;

public class SynthesizerCategory implements IRecipeCategory<SynthesisRecipe> {
    public static final RecipeType<SynthesisRecipe> TYPE =
            RecipeType.create(PovChemMod.MOD_ID, "synthesizer", SynthesisRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;

    public SynthesizerCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(150, 62);
        this.icon = helper.createDrawableItemStack(new ItemStack(PovChemBlocks.CHEMICAL_SYNTHESIZER));
    }

    @Override public RecipeType<SynthesisRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("block.povchem.chemical_synthesizer"); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SynthesisRecipe recipe, IFocusGroup focuses) {
        int idx = 0;
        for (int r = 0; r != 3; r++) {
            for (int c = 0; c != 3; c++) {
                var slot = builder.addSlot(RecipeIngredientRole.INPUT, 12 + c * 18, 4 + r * 18);
                if (idx < recipe.grid().size() && recipe.grid().get(idx) != null) {
                    slot.addItemStack(recipe.grid().get(idx).toItemStack());
                }
                idx++;
            }
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 114, 22).addItemStack(recipe.createOutput());
    }

    @Override
    public void draw(SynthesisRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics gfx, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        gfx.drawString(font, recipe.energyCost() + " E", 82, 6, 0x307030, false);
        gfx.drawString(font, recipe.shaped() ? "Shaped" : "Shapeless", 82, 46, 0x606060, false);
    }
}