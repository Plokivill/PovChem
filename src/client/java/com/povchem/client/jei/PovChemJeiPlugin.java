package com.povchem.client.jei;

import com.povchem.PovChemMod;
import com.povchem.chemistry.ElementEnum;
import com.povchem.chemistry.MoleculeEnum;
import com.povchem.component.PovChemDataComponents;
import com.povchem.item.ElementTubeItem;
import com.povchem.item.MoleculeTubeItem;
import com.povchem.recipe.ChemRecipeRegistry;
import com.povchem.registry.PovChemBlocks;
import com.povchem.registry.PovChemItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class PovChemJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(PovChemItems.ELEMENT_TUBE, (stack, ctx) -> {
            Integer id = stack.get(PovChemDataComponents.ELEMENT_ID);
            return id != null ? "el_" + id : "el_1";
        });
        registration.registerSubtypeInterpreter(PovChemItems.MOLECULE_TUBE, (stack, ctx) -> {
            Integer id = stack.get(PovChemDataComponents.MOLECULE_ID);
            return id != null ? "mol_" + id : "mol_1";
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new DecomposerCategory(helper));
        registration.addRecipeCategories(new SynthesizerCategory(helper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<DecomposerCategory.DisplayRecipe> decompList = new ArrayList<>();
        for (var entry : ChemRecipeRegistry.allItemDecomposers().entrySet()) {
            decompList.add(new DecomposerCategory.DisplayRecipe(new ItemStack(entry.getKey()), entry.getValue()));
        }
        for (var entry : ChemRecipeRegistry.allMoleculeDecomposers().entrySet()) {
            MoleculeEnum mol = MoleculeEnum.getById(entry.getKey());
            decompList.add(new DecomposerCategory.DisplayRecipe(MoleculeTubeItem.createStack(mol, 1), entry.getValue()));
        }
        registration.addRecipes(DecomposerCategory.TYPE, decompList);
        registration.addRecipes(SynthesizerCategory.TYPE, ChemRecipeRegistry.allSynthesisRecipes());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(PovChemBlocks.CHEMICAL_DECOMPOSER), DecomposerCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(PovChemBlocks.CHEMICAL_SYNTHESIZER), SynthesizerCategory.TYPE);
    }
}