package com.povchem.recipe;

import com.povchem.chemistry.*;
import com.povchem.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.*;

import static com.povchem.chemistry.ElementEnum.*;
import static com.povchem.chemistry.MoleculeEnum.*;

public class ChemRecipeRegistry {
    private static final Map<Item, DecomposerRecipe> ITEM_DECOMP = new HashMap<>();
    private static final Map<Integer, DecomposerRecipe> MOL_DECOMP = new HashMap<>();
    private static final Map<TagKey<Item>, DecomposerRecipe> TAG_DECOMP = new LinkedHashMap<>();

    private static final List<SynthesisRecipe> SYNTH_RECIPES = new ArrayList<>();
    private static final Map<Item, SynthesisRecipe> ITEM_SYNTH = new HashMap<>();
    private static final Map<Integer, SynthesisRecipe> MOL_SYNTH = new HashMap<>();

    private static ChemStack el(ElementEnum e, int count) { return new ChemStack.El(e, count); }
    private static ChemStack el(ElementEnum e) { return new ChemStack.El(e, 1); }
    private static ChemStack mol(MoleculeEnum m, int count) { return new ChemStack.Mol(m, count); }
    private static ChemStack mol(MoleculeEnum m) { return new ChemStack.Mol(m, 1); }

    public static void addDecomp(Item item, DecomposerRecipe recipe) { ITEM_DECOMP.put(item, recipe); }
    public static void addTagDecomp(String tagPath, DecomposerRecipe recipe) {
        TAG_DECOMP.put(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", tagPath)), recipe);
    }

    public static void addSynth(ItemStack out, boolean shaped, int cost, ChemStack... grid) {
        SynthesisRecipe r = new SynthesisRecipe(out, shaped, cost, Arrays.asList(grid));
        SYNTH_RECIPES.add(r);
        ITEM_SYNTH.putIfAbsent(out.getItem(), r);
    }

    public static DecomposerRecipe getDecomposer(ItemStack stack, Level level) {
        if (stack.isEmpty()) return null;
        if (stack.getItem() instanceof ElementTubeItem) return null;
        if (stack.getItem() instanceof MoleculeTubeItem) {
            return MOL_DECOMP.get(MoleculeTubeItem.getMolecule(stack).id);
        }
        DecomposerRecipe direct = ITEM_DECOMP.get(stack.getItem());
        if (direct != null) return direct;

        for (var entry : TAG_DECOMP.entrySet()) {
            if (stack.is(entry.getKey())) return entry.getValue();
        }
        if (level != null) {
            return resolveRecursive(stack, level, 0, new HashSet<>());
        }
        return null;
    }

    private static DecomposerRecipe resolveRecursive(ItemStack target, Level level, int depth, Set<Item> visited) {
        if (depth > 5 || !visited.add(target.getItem())) return null;
        for (RecipeHolder<CraftingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            ItemStack res = holder.value().getResultItem(level.registryAccess());
            if (res.isEmpty() || res.getItem() != target.getItem()) continue;
            List<ChemStack> combined = new ArrayList<>();
            boolean valid = false;
            for (Ingredient ing : holder.value().getIngredients()) {
                if (ing.isEmpty()) continue;
                ItemStack[] matching = ing.getItems();
                if (matching.length == 0) continue;
                DecomposerRecipe sub = getDecomposer(matching[0], null);
                if (sub == null) sub = resolveRecursive(matching[0], level, depth + 1, new HashSet<>(visited));
                if (sub != null && !sub.variants.isEmpty()) {
                    valid = true;
                    for (ChemStack cs : sub.variants.get(0)) {
                        int scaled = Math.max(1, cs.count() / Math.max(1, res.getCount()));
                        combined.add(cs instanceof ChemStack.El e ? el(e.element(), scaled) : mol(((ChemStack.Mol) cs).molecule(), scaled));
                    }
                }
            }
            if (valid && !combined.isEmpty()) {
                DecomposerRecipe built = new DecomposerRecipe(1.0f, List.of(combined));
                ITEM_DECOMP.put(target.getItem(), built);
                return built;
            }
        }
        return null;
    }

    public static SynthesisRecipe getSynthesisForOutput(ItemStack out) {
        if (out.isEmpty()) return null;
        if (out.getItem() instanceof MoleculeTubeItem) {
            return MOL_SYNTH.get(MoleculeTubeItem.getMolecule(out).id);
        }
        return ITEM_SYNTH.get(out.getItem());
    }

    public static SynthesisRecipe matchSynthesisGrid(List<ItemStack> grid, boolean shaped) {
        for (SynthesisRecipe r : SYNTH_RECIPES) {
            if (r.shaped() != shaped) continue;
            if (matchesGrid(r, grid)) return r;
        }
        return null;
    }

    private static boolean matchesGrid(SynthesisRecipe r, List<ItemStack> grid) {
        if (r.shaped()) {
            for (int i = 0; i < 9; i++) {
                ChemStack req = i < r.grid().size() ? r.grid().get(i) : null;
                ItemStack slot = i < grid.size() ? grid.get(i) : ItemStack.EMPTY;
                if (req == null && slot.isEmpty()) continue;
                if (req == null || slot.isEmpty() || !req.matches(slot)) return false;
            }
            return true;
        } else {
            List<ItemStack> nonEmpty = new ArrayList<>();
            for (ItemStack s : grid) if (!s.isEmpty()) nonEmpty.add(s);
            List<ChemStack> reqs = new ArrayList<>();
            for (ChemStack c : r.grid()) if (c != null) reqs.add(c);
            if (nonEmpty.size() != reqs.size()) return false;
            boolean[] used = new boolean[nonEmpty.size()];
            for (ChemStack req : reqs) {
                boolean found = false;
                for (int i = 0; i < nonEmpty.size(); i++) {
                    if (!used[i] && req.matches(nonEmpty.get(i))) { used[i] = true; found = true; break; }
                }
                if (!found) return false;
            }
            return true;
        }
    }

    public static List<SynthesisRecipe> allSynthesisRecipes() { return Collections.unmodifiableList(SYNTH_RECIPES); }    public static void init() {
        ITEM_DECOMP.clear(); MOL_DECOMP.clear(); TAG_DECOMP.clear();
        SYNTH_RECIPES.clear(); ITEM_SYNTH.clear(); MOL_SYNTH.clear();

        // 1. Все 173 молекулы (разложение и синтез)
        for (MoleculeEnum m : MoleculeEnum.all()) {
            List<ChemStack> parts = new ArrayList<>();
            for (ChemicalComponent c : m.components) {
                if (c instanceof ChemicalComponent.ElementPart ep) parts.add(el(ep.element(), ep.amount()));
                else if (c instanceof ChemicalComponent.MoleculePart mp) parts.add(mol(mp.molecule(), mp.amount()));
            }
            MOL_DECOMP.put(m.id, new DecomposerRecipe(1.0f, List.of(parts)));
            SynthesisRecipe sr = new SynthesisRecipe(MoleculeTubeItem.createStack(m, 1), false, 100, parts);
            SYNTH_RECIPES.add(sr);
            MOL_SYNTH.put(m.id, sr);
        }

        // 2. Металлы и руды по тегам c: (совместимость с povcore и любыми техномодами)
        registerMetalTag("iron", Fe); registerMetalTag("gold", Au); registerMetalTag("copper", Cu);
        registerMetalTag("tin", Sn); registerMetalTag("silver", Ag); registerMetalTag("lead", Pb);
        registerMetalTag("platinum", Pt); registerMetalTag("aluminum", Al); registerMetalTag("aluminium", Al);
        registerMetalTag("titanium", Ti); registerMetalTag("tungsten", W); registerMetalTag("nickel", Ni);
        registerMetalTag("zinc", Zn); registerMetalTag("uranium", U); registerMetalTag("thorium", Th);
        registerMetalTag("chromium", Cr); registerMetalTag("manganese", Mn); registerMetalTag("cobalt", Co);

        addTagDecomp("ingots/steel", DecomposerRecipe.simple(el(Fe, 15), el(C, 1)));
        addTagDecomp("ingots/bronze", DecomposerRecipe.simple(el(Cu, 12), el(Sn, 4)));
        addTagDecomp("ingots/invar", DecomposerRecipe.simple(el(Fe, 10), el(Ni, 6)));
        addTagDecomp("ingots/electrum", DecomposerRecipe.simple(el(Ag, 8), el(Au, 8)));
        addTagDecomp("ingots/brass", DecomposerRecipe.simple(el(Cu, 12), el(Zn, 4)));
        addTagDecomp("dusts/sulfur", DecomposerRecipe.simple(el(S, 16)));
        addTagDecomp("dusts/saltpeter", DecomposerRecipe.simple(mol(potassiumNitrate, 4)));

        // 3. Ванильные блоки и предметы
        addDecomp(Items.STONE, DecomposerRecipe.select(0.2f,
                List.of(el(Si), el(O)), List.of(el(Fe), el(O)), List.of(el(Mg), el(O)),
                List.of(el(Ti), el(O)), List.of(el(Pb), el(O)), List.of(el(Zn), el(O)), List.of(el(Al), el(O))));
        addSynth(new ItemStack(Items.STONE, 16), true, 300, el(Si), el(O, 2), null, el(Al, 2), el(O, 3));

        addDecomp(Items.COBBLESTONE, DecomposerRecipe.select(0.1f,
                List.of(el(Si), el(O)), List.of(el(Fe), el(O)), List.of(el(Mg), el(O)), List.of(el(Na), el(Cl))));
        addSynth(new ItemStack(Items.COBBLESTONE, 16), true, 300, el(Si, 2), el(O, 4));

        addDecomp(Items.DIRT, DecomposerRecipe.select(0.07f,
                List.of(el(Si), el(O)), List.of(el(Fe), el(O)), List.of(el(Mg), el(O)), List.of(el(Ga), el(As))));
        addSynth(new ItemStack(Items.DIRT, 1), true, 150, mol(siliconDioxide));

        addDecomp(Items.GRASS_BLOCK, DecomposerRecipe.select(0.07f,
                List.of(el(Si), el(O)), List.of(mol(cellulose))));
        addSynth(new ItemStack(Items.GRASS_BLOCK, 16), true, 400, null, mol(cellulose), null, null, el(O, 2), el(Si));

        addDecomp(Items.SAND, DecomposerRecipe.simple(mol(siliconDioxide, 16)));
        addSynth(new ItemStack(Items.SAND, 1), true, 150, mol(siliconDioxide, 4), mol(siliconDioxide, 4), mol(siliconDioxide, 4), mol(siliconDioxide, 4));

        addDecomp(Items.GRAVEL, DecomposerRecipe.chance(0.35f, mol(siliconDioxide)));
        addDecomp(Items.FLINT, DecomposerRecipe.chance(0.5f, mol(siliconDioxide)));
        addSynth(new ItemStack(Items.FLINT, 1), true, 100, null, mol(siliconDioxide, 4), null, mol(siliconDioxide, 4), mol(siliconDioxide, 4), mol(siliconDioxide, 4));

        addDecomp(Items.GLASS, DecomposerRecipe.simple(mol(siliconDioxide, 16)));
        addSynth(new ItemStack(Items.GLASS, 1), true, 3000, mol(siliconDioxide, 4), null, mol(siliconDioxide, 4), null, null, null, mol(siliconDioxide, 4), null, mol(siliconDioxide, 4));

        addDecomp(Items.OBSIDIAN, DecomposerRecipe.simple(mol(siliconDioxide, 16), mol(magnesiumOxide, 8)));
        addSynth(new ItemStack(Items.OBSIDIAN, 1), true, 1000, mol(siliconDioxide, 4), mol(siliconDioxide, 4), mol(siliconDioxide, 4), mol(magnesiumOxide, 2), null, mol(siliconDioxide, 4), mol(magnesiumOxide, 2), mol(magnesiumOxide, 2), mol(magnesiumOxide, 2));

        // Металлы и самоцветы ванили
        addDecomp(Items.IRON_INGOT, DecomposerRecipe.simple(el(Fe, 16)));
        addSynth(new ItemStack(Items.IRON_INGOT), false, 3000, el(Fe, 16));
        addDecomp(Items.IRON_ORE, DecomposerRecipe.simple(el(Fe, 48)));
        addDecomp(Items.DEEPSLATE_IRON_ORE, DecomposerRecipe.simple(el(Fe, 48)));

        addDecomp(Items.GOLD_INGOT, DecomposerRecipe.simple(el(Au, 16)));
        addSynth(new ItemStack(Items.GOLD_INGOT), false, 3000, el(Au, 16));
        addDecomp(Items.GOLD_ORE, DecomposerRecipe.simple(el(Au, 48)));
        addDecomp(com.povchem.registry.PovChemBlocks.URANIUM_ORE.asItem(), DecomposerRecipe.simple(el(U, 48)));
        addDecomp(Items.DEEPSLATE_GOLD_ORE, DecomposerRecipe.simple(el(Au, 48)));

        addDecomp(Items.COPPER_INGOT, DecomposerRecipe.simple(el(Cu, 16)));
        addSynth(new ItemStack(Items.COPPER_INGOT), false, 3000, el(Cu, 16));
        addDecomp(Items.COPPER_ORE, DecomposerRecipe.simple(el(Cu, 48)));

        addDecomp(Items.COAL, DecomposerRecipe.chance(0.92f, el(C, 8)));
        addDecomp(Items.CHARCOAL, DecomposerRecipe.chance(0.82f, el(C, 8)));
        addSynth(new ItemStack(Items.CHARCOAL), false, 100, el(C, 4), el(C, 4));
        addDecomp(Items.COAL_ORE, DecomposerRecipe.simple(el(C, 48)));

        addDecomp(Items.DIAMOND, DecomposerRecipe.simple(mol(fullrene, 3)));
        addSynth(new ItemStack(Items.DIAMOND), true, 10000, null, null, null, null, mol(fullrene, 3));
        addDecomp(Items.DIAMOND_ORE, DecomposerRecipe.simple(mol(fullrene, 6)));
        addDecomp(Items.DEEPSLATE_DIAMOND_ORE, DecomposerRecipe.simple(mol(fullrene, 6)));

        addDecomp(Items.EMERALD, DecomposerRecipe.simple(mol(beryl, 2), el(Cr, 2), el(V, 2)));
        addSynth(new ItemStack(Items.EMERALD), true, 50000, null, el(Cr), null, el(V), mol(beryl, 2), el(V), null, el(Cr));
        addDecomp(Items.EMERALD_ORE, DecomposerRecipe.simple(mol(beryl, 6), el(Cr, 6), el(V, 6)));

        addDecomp(Items.LAPIS_LAZULI, DecomposerRecipe.simple(mol(lazurite, 1)));
        addDecomp(Items.LAPIS_ORE, DecomposerRecipe.simple(mol(lazurite, 6), mol(sodalite), mol(noselite), mol(calciumCarbonate), mol(pyrite)));

        addDecomp(Items.REDSTONE, DecomposerRecipe.chance(0.42f, mol(iron3oxide), el(Cu)));
        addSynth(new ItemStack(Items.REDSTONE), true, 200, null, null, mol(iron3oxide), null, el(Cu));
        addDecomp(Items.REDSTONE_ORE, DecomposerRecipe.chance(0.8f, mol(iron3oxide, 9), el(Cu, 9)));

        addDecomp(Items.GLOWSTONE_DUST, DecomposerRecipe.simple(el(P)));
        addDecomp(Items.GLOWSTONE, DecomposerRecipe.simple(el(P, 4)));
        addSynth(new ItemStack(Items.GLOWSTONE), true, 2800, el(P), null, el(P), el(P), null, el(P));

        addDecomp(Items.QUARTZ, DecomposerRecipe.simple(mol(siliconDioxide, 4), mol(galliumarsenide, 1)));
        addDecomp(Items.GUNPOWDER, DecomposerRecipe.simple(mol(potassiumNitrate), el(S, 2), el(C)));
        addSynth(new ItemStack(Items.GUNPOWDER), true, 100, mol(potassiumNitrate), el(C), null, el(S, 2));

        addDecomp(Items.BONE, DecomposerRecipe.simple(mol(hydroxylapatite)));
        addSynth(new ItemStack(Items.BONE), false, 100, mol(hydroxylapatite));
        addDecomp(Items.SUGAR, DecomposerRecipe.chance(0.75f, mol(sucrose)));
        addSynth(new ItemStack(Items.SUGAR), false, 300, mol(sucrose));
        addDecomp(Items.LEATHER, DecomposerRecipe.chance(0.2f, mol(keratin)));
        addSynth(new ItemStack(Items.LEATHER, 5), true, 100, null, null, null, null, mol(keratin));
        addDecomp(Items.STRING, DecomposerRecipe.chance(0.45f, mol(serine), mol(glycine), mol(alinine)));
        addSynth(new ItemStack(Items.STRING), true, 100, mol(serine), mol(glycine), mol(alinine));
        addDecomp(Items.COBWEB, DecomposerRecipe.simple(mol(fibroin)));
        addDecomp(Items.CLAY_BALL, DecomposerRecipe.chance(0.5f, mol(kaolinite)));
        addSynth(new ItemStack(Items.CLAY_BALL, 2), false, 100, mol(kaolinite));
        addDecomp(Items.TNT, DecomposerRecipe.simple(mol(tnt)));
        addSynth(new ItemStack(Items.TNT), false, 1000, mol(tnt));

        // Энд и Незер
        addDecomp(Items.ENDER_PEARL, DecomposerRecipe.simple(el(Es), mol(calciumCarbonate, 8)));
        addSynth(new ItemStack(Items.ENDER_PEARL), true, 30000, mol(calciumCarbonate), mol(calciumCarbonate), mol(calciumCarbonate), mol(calciumCarbonate), el(Es), mol(calciumCarbonate), mol(calciumCarbonate), mol(calciumCarbonate), mol(calciumCarbonate));

        addDecomp(Items.BLAZE_ROD, DecomposerRecipe.simple(el(Pu, 6)));
        addSynth(new ItemStack(Items.BLAZE_ROD), true, 30000, el(Pu, 2), null, null, el(Pu, 2), null, null, el(Pu, 2));
        addDecomp(Items.BLAZE_POWDER, DecomposerRecipe.simple(el(Pu)));

        addDecomp(Items.GHAST_TEAR, DecomposerRecipe.simple(el(Yb, 4), el(No, 4)));
        addSynth(new ItemStack(Items.GHAST_TEAR), true, 30000, el(Yb), el(Yb), el(No), null, el(Yb, 2), el(No, 2), null, el(No));

        addDecomp(Items.NETHER_STAR, DecomposerRecipe.simple(el(He, 64), el(He, 64), el(He, 64), el(C, 64), el(Cn, 16), el(He, 64), el(H, 64), el(H, 64), el(H, 64)));
addSynth(new ItemStack(Items.NETHER_STAR), true, 60000, el(He, 64), el(He, 64), el(He, 64), el(C, 64), el(Cn, 16), el(He, 64), el(H, 64), el(H, 64), el(H, 64));
addDecomp(Items.DRAGON_EGG, DecomposerRecipe.simple(mol(calciumCarbonate, 16), mol(hydroxylapatite, 6), el(Pu, 18), el(Fm, 8)));
addSynth(new ItemStack(Items.DRAGON_EGG), true, 30000, mol(calciumCarbonate, 18), mol(hydroxylapatite, 8), el(Pu, 22), el(Fm, 12));
// Еда и растения
addDecomp(Items.APPLE, DecomposerRecipe.simple(mol(malicAcid)));
addSynth(new ItemStack(Items.APPLE), false, 2500, mol(malicAcid), mol(water, 2));
addDecomp(Items.CARROT, DecomposerRecipe.simple(mol(retinol)));
addDecomp(Items.POTATO, DecomposerRecipe.chance(0.4f, mol(water, 8), el(K, 2), mol(cellulose)));
addDecomp(Items.CACTUS, DecomposerRecipe.simple(mol(mescaline), mol(water, 20)));
addDecomp(Items.RED_MUSHROOM, DecomposerRecipe.simple(mol(pantherine), mol(water, 2)));
addDecomp(Items.BROWN_MUSHROOM, DecomposerRecipe.simple(mol(psilocybin), mol(water, 2)));
addDecomp(Items.NETHER_WART, DecomposerRecipe.chance(0.5f, mol(cocainehcl)));
addDecomp(Items.SPIDER_EYE, DecomposerRecipe.chance(0.2f, mol(tetrodotoxin)));
addDecomp(Items.FERMENTED_SPIDER_EYE, DecomposerRecipe.simple(el(Po), mol(ethanol)));
addDecomp(Items.ROTTEN_FLESH, DecomposerRecipe.chance(0.05f, mol(nodularin)));
addDecomp(Items.WATER_BUCKET, DecomposerRecipe.simple(mol(water, 16), el(Fe, 48)));
addDecomp(Items.BUCKET, DecomposerRecipe.simple(el(Fe, 48)));
addDecomp(Items.SNOWBALL, DecomposerRecipe.simple(mol(water)));
addDecomp(Items.ICE, DecomposerRecipe.simple(mol(water, 8)));
// Дерево и доски (основные породы)
for (Item log : List.of(Items.OAK_LOG, Items.SPRUCE_LOG, Items.BIRCH_LOG, Items.JUNGLE_LOG, Items.ACACIA_LOG, Items.DARK_OAK_LOG, Items.MANGROVE_LOG, Items.CHERRY_LOG)) {
addDecomp(log, DecomposerRecipe.chance(0.5f, mol(cellulose, 8)));
}
for (Item plank : List.of(Items.OAK_PLANKS, Items.SPRUCE_PLANKS, Items.BIRCH_PLANKS, Items.JUNGLE_PLANKS, Items.ACACIA_PLANKS, Items.DARK_OAK_PLANKS, Items.MANGROVE_PLANKS, Items.CHERRY_PLANKS)) {
addDecomp(plank, DecomposerRecipe.chance(0.4f, mol(cellulose, 2)));
}
addSynth(new ItemStack(Items.OAK_PLANKS), true, 200, null, null, null, null, null, null, null, mol(cellulose), mol(cellulose));
addSynth(new ItemStack(Items.OAK_LOG), true, 800, mol(cellulose, 2), mol(cellulose, 2), mol(cellulose, 2), null, mol(cellulose, 2));
}
private static void registerMetalTag(String name, ElementEnum el) {
addTagDecomp("ingots/" + name, DecomposerRecipe.simple(el(el, 16)));
addTagDecomp("dusts/" + name, DecomposerRecipe.simple(el(el, 16)));
addTagDecomp("ores/" + name, DecomposerRecipe.simple(el(el, 48)));
addTagDecomp("raw_materials/" + name, DecomposerRecipe.simple(el(el, 24)));
addTagDecomp("storage_blocks/" + name, DecomposerRecipe.simple(el(el, 144)));
addTagDecomp("nuggets/" + name, DecomposerRecipe.chance(0.111f, el(el, 16)));
}
    public static Map<Item, DecomposerRecipe> allItemDecomposers() { return Collections.unmodifiableMap(ITEM_DECOMP); }
    public static Map<Integer, DecomposerRecipe> allMoleculeDecomposers() { return Collections.unmodifiableMap(MOL_DECOMP); }
    public static boolean hasDirectDecomposer(Item item) { return ITEM_DECOMP.containsKey(item); }
    public static boolean hasDirectSynthesis(Item item) { return ITEM_SYNTH.containsKey(item); }
    public static DecomposerRecipe matchTagOnly(ItemStack stack) {
        for (var entry : TAG_DECOMP.entrySet()) {
            if (stack.is(entry.getKey())) return entry.getValue();
        }
        return null;
    }
}