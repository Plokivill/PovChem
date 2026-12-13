package com.povchem.compat;

import com.povchem.PovChemMod;
import com.povchem.recipe.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

import java.util.*;

import static com.povchem.chemistry.ElementEnum.*;
import static com.povchem.chemistry.MoleculeEnum.*;

public class ModCompatBridge {
    private static final Map<String, List<ChemStack>> KEYWORD_RECIPES = new LinkedHashMap<>();

    static {
        // Фантастические и редкие материалы из PovCore
        KEYWORD_RECIPES.put("mithril", List.of(new ChemStack.El(Ti, 8), new ChemStack.El(Ag, 4), new ChemStack.El(Pt, 4)));
        KEYWORD_RECIPES.put("adamantium", List.of(new ChemStack.El(W, 8), new ChemStack.El(Os, 4), new ChemStack.El(Ir, 4)));
        KEYWORD_RECIPES.put("bauxite", List.of(new ChemStack.El(Al, 8), new ChemStack.El(O, 12)));
        KEYWORD_RECIPES.put("cinnabar", List.of(new ChemStack.El(Hg, 8), new ChemStack.El(S, 8)));
        KEYWORD_RECIPES.put("kaolinite", List.of(new ChemStack.Mol(kaolinite, 4)));
        KEYWORD_RECIPES.put("graphite", List.of(new ChemStack.El(C, 16)));
        KEYWORD_RECIPES.put("flux", List.of(new ChemStack.Mol(calciumCarbonate, 4), new ChemStack.Mol(siliconDioxide, 2)));
        KEYWORD_RECIPES.put("flint_shard", List.of(new ChemStack.Mol(siliconDioxide, 1)));
        KEYWORD_RECIPES.put("plant_fiber", List.of(new ChemStack.Mol(cellulose, 1)));

        // Точные сплавы
        KEYWORD_RECIPES.put("bronze", List.of(new ChemStack.El(Cu, 12), new ChemStack.El(Sn, 4)));
        KEYWORD_RECIPES.put("brass", List.of(new ChemStack.El(Cu, 12), new ChemStack.El(Zn, 4)));
        KEYWORD_RECIPES.put("invar", List.of(new ChemStack.El(Fe, 10), new ChemStack.El(Ni, 6)));
        KEYWORD_RECIPES.put("steel", List.of(new ChemStack.El(Fe, 15), new ChemStack.El(C, 1)));
        KEYWORD_RECIPES.put("electrum", List.of(new ChemStack.El(Au, 8), new ChemStack.El(Ag, 8)));

        // Чистые элементы и минералы
        KEYWORD_RECIPES.put("uranium", List.of(new ChemStack.El(U, 16)));
        KEYWORD_RECIPES.put("thorium", List.of(new ChemStack.El(Th, 16)));
        KEYWORD_RECIPES.put("plutonium", List.of(new ChemStack.El(Pu, 16)));
        KEYWORD_RECIPES.put("titanium", List.of(new ChemStack.El(Ti, 16)));
        KEYWORD_RECIPES.put("tungsten", List.of(new ChemStack.El(W, 16)));
        KEYWORD_RECIPES.put("wolfram", List.of(new ChemStack.El(W, 16)));
        KEYWORD_RECIPES.put("platinum", List.of(new ChemStack.El(Pt, 16)));
        KEYWORD_RECIPES.put("iridium", List.of(new ChemStack.El(Ir, 16)));
        KEYWORD_RECIPES.put("osmium", List.of(new ChemStack.El(Os, 16)));
        KEYWORD_RECIPES.put("silver", List.of(new ChemStack.El(Ag, 16)));
        KEYWORD_RECIPES.put("lead", List.of(new ChemStack.El(Pb, 16)));
        KEYWORD_RECIPES.put("tin", List.of(new ChemStack.El(Sn, 16)));
        KEYWORD_RECIPES.put("nickel", List.of(new ChemStack.El(Ni, 16)));
        KEYWORD_RECIPES.put("zinc", List.of(new ChemStack.El(Zn, 16)));
        KEYWORD_RECIPES.put("aluminum", List.of(new ChemStack.El(Al, 16)));
        KEYWORD_RECIPES.put("aluminium", List.of(new ChemStack.El(Al, 16)));
        KEYWORD_RECIPES.put("cobalt", List.of(new ChemStack.El(Co, 16)));
        KEYWORD_RECIPES.put("chrome", List.of(new ChemStack.El(Cr, 16)));
        KEYWORD_RECIPES.put("chromium", List.of(new ChemStack.El(Cr, 16)));
        KEYWORD_RECIPES.put("manganese", List.of(new ChemStack.El(Mn, 16)));
        KEYWORD_RECIPES.put("lithium", List.of(new ChemStack.El(Li, 16)));
        KEYWORD_RECIPES.put("beryllium", List.of(new ChemStack.El(Be, 16)));
        KEYWORD_RECIPES.put("silicon", List.of(new ChemStack.El(Si, 16)));
        KEYWORD_RECIPES.put("sulfur", List.of(new ChemStack.El(S, 16)));
        KEYWORD_RECIPES.put("saltpeter", List.of(new ChemStack.Mol(potassiumNitrate, 4)));
        KEYWORD_RECIPES.put("salt", List.of(new ChemStack.Mol(salt, 8)));
        KEYWORD_RECIPES.put("rubber", List.of(new ChemStack.Mol(isoprene, 4)));
        KEYWORD_RECIPES.put("plastic", List.of(new ChemStack.Mol(polyvinylChloride, 4)));
        KEYWORD_RECIPES.put("iron", List.of(new ChemStack.El(Fe, 16)));
        KEYWORD_RECIPES.put("gold", List.of(new ChemStack.El(Au, 16)));
        KEYWORD_RECIPES.put("copper", List.of(new ChemStack.El(Cu, 16)));
        KEYWORD_RECIPES.put("coal", List.of(new ChemStack.El(C, 8)));
        KEYWORD_RECIPES.put("diamond", List.of(new ChemStack.Mol(fullrene, 3)));
        KEYWORD_RECIPES.put("emerald", List.of(new ChemStack.Mol(beryl, 2)));
        KEYWORD_RECIPES.put("quartz", List.of(new ChemStack.Mol(siliconDioxide, 4)));
    }

    public static void scanAndGenerateCompatRecipes(MinecraftServer server) {
        int addedDecomp = 0;
        int addedSynth = 0;
        var regAccess = server.registryAccess();

        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id.getNamespace().equals(PovChemMod.MOD_ID)) continue;
            if (ChemRecipeRegistry.hasDirectDecomposer(item)) continue;

            String path = id.getPath().toLowerCase(Locale.ROOT);
            List<ChemStack> matched = null;
            for (var kw : KEYWORD_RECIPES.entrySet()) {
                if (path.contains(kw.getKey())) {
                    matched = kw.getValue();
                    break;
                }
            }

            if (matched != null) {
                int mult = path.contains("block") ? 9 : (path.contains("ore") ? 3 : 1);
                boolean isNugget = path.contains("nugget");
                List<ChemStack> scaledList = new ArrayList<>();
                for (ChemStack cs : matched) {
                    int cnt = isNugget ? Math.max(1, cs.count() / 9) : Math.min(64, cs.count() * mult);
                    scaledList.add(scaleToExact(cs, cnt));
                }
                ChemRecipeRegistry.addDecomp(item, new DecomposerRecipe(isNugget ? 0.5f : 1.0f, List.of(scaledList)));
                addedDecomp++;

                // Обратный синтез для всех слитков и пылей из PovCore и других модов
                if ((path.endsWith("_ingot") || path.equals("cinnabar")) && !ChemRecipeRegistry.hasDirectSynthesis(item)) {
                    ChemRecipeRegistry.addSynth(new ItemStack(item), false, 3000, matched.toArray(new ChemStack[0]));
                    addedSynth++;
                }
                continue;
            }

            ItemStack stack = new ItemStack(item);
            DecomposerRecipe tagRec = ChemRecipeRegistry.matchTagOnly(stack);
            if (tagRec != null) {
                ChemRecipeRegistry.addDecomp(item, tagRec);
                addedDecomp++;
            }
        }

        // Рекурсивный авто-разбор всех крафтов и переплавок из PovCore и других модов
        for (int pass = 0; pass != 3; pass++) {
            for (RecipeHolder<CraftingRecipe> holder : server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
                ItemStack res = holder.value().getResultItem(regAccess);
                if (res.isEmpty() || ChemRecipeRegistry.hasDirectDecomposer(res.getItem())) continue;
                if (BuiltInRegistries.ITEM.getKey(res.getItem()).getNamespace().equals(PovChemMod.MOD_ID)) continue;

                List<ChemStack> total = new ArrayList<>();
                boolean allKnown = true;
                for (Ingredient ing : holder.value().getIngredients()) {
                    if (ing.isEmpty()) continue;
                    ItemStack[] opts = ing.getItems();
                    if (opts.length == 0) continue;
                    DecomposerRecipe sub = ChemRecipeRegistry.getDecomposer(opts[0], null);
                    if (sub == null || sub.variants.isEmpty()) {
                        allKnown = false;
                        break;
                    }
                    for (ChemStack cs : sub.variants.get(0)) {
                        int count = Math.max(1, (int) Math.floor((cs.count() * sub.chance) / Math.max(1, res.getCount())));
                        mergeStack(total, scaleToExact(cs, count));
                    }
                }
                if (allKnown && !total.isEmpty()) {
                    ChemRecipeRegistry.addDecomp(res.getItem(), new DecomposerRecipe(1.0f, List.of(total)));
                    addedDecomp++;
                }
            }

            for (RecipeHolder<SmeltingRecipe> holder : server.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) {
                ItemStack res = holder.value().getResultItem(regAccess);
                if (res.isEmpty() || ChemRecipeRegistry.hasDirectDecomposer(res.getItem())) continue;
                var ings = holder.value().getIngredients();
                if (ings.isEmpty() || ings.get(0).getItems().length == 0) continue;
                DecomposerRecipe inRec = ChemRecipeRegistry.getDecomposer(ings.get(0).getItems()[0], null);
                if (inRec != null && !inRec.variants.isEmpty()) {
                    ChemRecipeRegistry.addDecomp(res.getItem(), inRec);
                    addedDecomp++;
                }
            }
        }

        PovChemMod.LOGGER.info("PovChem ModCompatBridge: generated {} decomposer and {} synthesis recipes!", addedDecomp, addedSynth);
    }

    private static ChemStack scaleToExact(ChemStack cs, int count) {
        return cs instanceof ChemStack.El e ? new ChemStack.El(e.element(), Math.min(64, count))
                : new ChemStack.Mol(((ChemStack.Mol) cs).molecule(), Math.min(64, count));
    }

    private static void mergeStack(List<ChemStack> list, ChemStack add) {
for (int i = 0; i != list.size(); i++) {
ChemStack cur = list.get(i);
if (cur instanceof ChemStack.El e1 && add instanceof ChemStack.El e2 && e1.element() == e2.element()) {
list.set(i, new ChemStack.El(e1.element(), Math.min(64, e1.count() + e2.count())));
return;
}
if (cur instanceof ChemStack.Mol m1 && add instanceof ChemStack.Mol m2 && m1.molecule() == m2.molecule()) {
list.set(i, new ChemStack.Mol(m1.molecule(), Math.min(64, m1.count() + m2.count())));
return;
}
}
if (list.size() < 18) list.add(add);
}
}