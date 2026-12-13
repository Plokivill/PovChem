package com.povchem.registry;

import com.povchem.PovChemMod;
import com.povchem.chemistry.ElementEnum;
import com.povchem.chemistry.MoleculeEnum;
import com.povchem.item.*;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.EnumMap;
import java.util.List;

public class PovChemItems {
    public static final Holder<ArmorMaterial> HAZMAT_MATERIAL = Registry.registerForHolder(
            BuiltInRegistries.ARMOR_MATERIAL,
            ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "hazmat"),
            new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 1);
                        map.put(ArmorItem.Type.LEGGINGS, 2);
                        map.put(ArmorItem.Type.CHESTPLATE, 3);
                        map.put(ArmorItem.Type.HELMET, 1);
                    }),
                    9, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "hazmat"))), 0f, 0f
            )
    );

    public static final Item EMPTY_TUBE = register("empty_tube", new EmptyTubeItem(new Item.Properties()));
    public static final Item ELEMENT_TUBE = register("element_tube", new ElementTubeItem(new Item.Properties()));
    public static final Item MOLECULE_TUBE = register("molecule_tube", new MoleculeTubeItem(new Item.Properties()));

    public static final Item ATOMIC_MANIPULATOR = register("atomic_manipulator", new Item(new Item.Properties().stacksTo(16)));
    public static final Item CONCAVE_LENS = register("concave_lens", new Item(new Item.Properties().stacksTo(16)));
    public static final Item CONVEX_LENS = register("convex_lens", new Item(new Item.Properties().stacksTo(16)));
    public static final Item MICROSCOPE_LENS = register("microscope_lens", new Item(new Item.Properties().stacksTo(16)));
    public static final Item PROJECTOR_LENS = register("projector_lens", new Item(new Item.Properties().stacksTo(16)));
    public static final Item PILL = register("pill", new Item(new Item.Properties().stacksTo(32)));

    public static final Item CHEMIST_JOURNAL = register("chemist_journal", new ChemistJournalItem(new Item.Properties().stacksTo(1)));
    public static final Item BLUEPRINT_FUSION = register("blueprint_fusion", new BlueprintItem(true, new Item.Properties().stacksTo(1)));
    public static final Item BLUEPRINT_FISSION = register("blueprint_fission", new BlueprintItem(false, new Item.Properties().stacksTo(1)));
    public static final Item POLYTOOL = register("polytool", new PolytoolItem(new Item.Properties().stacksTo(1).fireResistant()));

    public static final Item HAZMAT_HELMET = register("hazmat_helmet", new HazmatArmorItem(HAZMAT_MATERIAL, ArmorItem.Type.HELMET, 0.225f, new Item.Properties().durability(500)));
    public static final Item HAZMAT_CHESTPLATE = register("hazmat_chestplate", new HazmatArmorItem(HAZMAT_MATERIAL, ArmorItem.Type.CHESTPLATE, 0.225f, new Item.Properties().durability(750)));
    public static final Item HAZMAT_LEGGINGS = register("hazmat_leggings", new HazmatArmorItem(HAZMAT_MATERIAL, ArmorItem.Type.LEGGINGS, 0.225f, new Item.Properties().durability(680)));
    public static final Item HAZMAT_BOOTS = register("hazmat_boots", new HazmatArmorItem(HAZMAT_MATERIAL, ArmorItem.Type.BOOTS, 0.225f, new Item.Properties().durability(550)));

    public static final CreativeModeTab TAB_CHEMICALS = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "chemicals"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.povchem.chemicals"))
                    .icon(() -> ElementTubeItem.createStack(ElementEnum.U, 1))
                    .displayItems((params, output) -> {
                        output.accept(EMPTY_TUBE);
                        for (ElementEnum el : ElementEnum.all()) output.accept(ElementTubeItem.createStack(el, 1));
                        for (MoleculeEnum mol : MoleculeEnum.all()) output.accept(MoleculeTubeItem.createStack(mol, 1));
                    })
                    .build()
    );

    public static final CreativeModeTab TAB_ITEMS = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "items"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.povchem.items"))
                    .icon(() -> new ItemStack(PovChemBlocks.CHEMICAL_DECOMPOSER))
                    .displayItems((params, output) -> {
                        output.accept(PovChemBlocks.CHEMICAL_DECOMPOSER);
                        output.accept(PovChemBlocks.CHEMICAL_SYNTHESIZER);
                        output.accept(PovChemBlocks.OPTICAL_MICROSCOPE);
                        output.accept(PovChemBlocks.LEADED_CHEST);
                        output.accept(PovChemBlocks.BLUEPRINT_PROJECTOR);
                        output.accept(PovChemBlocks.FISSION_CORE);
                        output.accept(PovChemBlocks.FUSION_CORE);
                        output.accept(PovChemBlocks.FUSION_WALL);
                        output.accept(PovChemBlocks.TUNGSTEN_PLATING);
                        output.accept(PovChemBlocks.URANIUM_ORE);
                        output.accept(POLYTOOL);
                        output.accept(CHEMIST_JOURNAL);
                        output.accept(BLUEPRINT_FUSION);
                        output.accept(BLUEPRINT_FISSION);
                        output.accept(ATOMIC_MANIPULATOR);
                        output.accept(CONCAVE_LENS);
                        output.accept(CONVEX_LENS);
output.accept(MICROSCOPE_LENS);
output.accept(PROJECTOR_LENS);
output.accept(PILL);
output.accept(HAZMAT_HELMET);
output.accept(HAZMAT_CHESTPLATE);
output.accept(HAZMAT_LEGGINGS);
output.accept(HAZMAT_BOOTS);
})
.build()
);
private static Item register(String name, Item item) {
return Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, name), item);
}
public static void init() {}
}