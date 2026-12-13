package com.povchem.registry;

import com.povchem.PovChemMod;
import com.povchem.block.GhostBlock;
import com.povchem.block.MachineBlock;
import com.povchem.block.ReactorCasingBlock;
import com.povchem.block.entity.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import team.reborn.energy.api.EnergyStorage;

public class PovChemBlocks {
    public static final Block URANIUM_ORE = registerWithItem("uranium_ore",
            new Block(BlockBehaviour.Properties.of().strength(4.0f, 6.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)));

    public static final Block FUSION_WALL = registerWithItem("fusion_wall",
            new ReactorCasingBlock(BlockBehaviour.Properties.of().strength(5.0f, 20.0f).requiresCorrectToolForDrops().sound(SoundType.METAL)));

    public static final Block TUNGSTEN_PLATING = registerWithItem("tungsten_plating",
            new ReactorCasingBlock(BlockBehaviour.Properties.of().strength(8.0f, 50.0f).requiresCorrectToolForDrops().sound(SoundType.METAL)));

    public static final Block GHOST_BLOCK = registerOnly("ghost_block",
            new GhostBlock(BlockBehaviour.Properties.of().noCollission().instabreak().noOcclusion().lightLevel(s -> 7)));

    public static final Block CHEMICAL_DECOMPOSER = registerWithItem("chemical_decomposer",
            new MachineBlock<>(BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.METAL).noOcclusion(),
                    ChemicalDecomposerBlockEntity::new, () -> PovChemBlocks.DECOMPOSER_BE, ChemicalDecomposerBlockEntity::serverTick));

    public static final Block CHEMICAL_SYNTHESIZER = registerWithItem("chemical_synthesizer",
            new MachineBlock<>(BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.METAL).noOcclusion(),
                    ChemicalSynthesizerBlockEntity::new, () -> PovChemBlocks.SYNTHESIZER_BE, null));

    public static final Block OPTICAL_MICROSCOPE = registerWithItem("optical_microscope",
            new MachineBlock<>(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL).noOcclusion(),
                    OpticalMicroscopeBlockEntity::new, () -> PovChemBlocks.MICROSCOPE_BE, null));

    public static final Block LEADED_CHEST = registerWithItem("leaded_chest",
            new MachineBlock<>(BlockBehaviour.Properties.of().strength(3.5f, 15.0f).sound(SoundType.METAL).noOcclusion(),
                    LeadedChestBlockEntity::new, () -> PovChemBlocks.LEADED_CHEST_BE, LeadedChestBlockEntity::serverTick));

    public static final Block BLUEPRINT_PROJECTOR = registerWithItem("blueprint_projector",
            new MachineBlock<>(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 10),
                    BlueprintProjectorBlockEntity::new, () -> PovChemBlocks.PROJECTOR_BE, BlueprintProjectorBlockEntity::serverTick));

    public static final Block FISSION_CORE = registerWithItem("fission_core",
            new MachineBlock<>(BlockBehaviour.Properties.of().strength(6.0f, 30.0f).sound(SoundType.METAL),
                    FissionCoreBlockEntity::new, () -> PovChemBlocks.FISSION_CORE_BE, FissionCoreBlockEntity::serverTick));

    public static final Block FUSION_CORE = registerWithItem("fusion_core",
            new MachineBlock<>(BlockBehaviour.Properties.of().strength(6.0f, 30.0f).sound(SoundType.METAL),
                    FusionCoreBlockEntity::new, () -> PovChemBlocks.FUSION_CORE_BE, FusionCoreBlockEntity::serverTick));

    public static final BlockEntityType<ChemicalDecomposerBlockEntity> DECOMPOSER_BE = registerBE("decomposer",
            BlockEntityType.Builder.of(ChemicalDecomposerBlockEntity::new, CHEMICAL_DECOMPOSER).build(null));
    public static final BlockEntityType<ChemicalSynthesizerBlockEntity> SYNTHESIZER_BE = registerBE("synthesizer",
            BlockEntityType.Builder.of(ChemicalSynthesizerBlockEntity::new, CHEMICAL_SYNTHESIZER).build(null));
    public static final BlockEntityType<OpticalMicroscopeBlockEntity> MICROSCOPE_BE = registerBE("microscope",
            BlockEntityType.Builder.of(OpticalMicroscopeBlockEntity::new, OPTICAL_MICROSCOPE).build(null));
    public static final BlockEntityType<LeadedChestBlockEntity> LEADED_CHEST_BE = registerBE("leaded_chest",
            BlockEntityType.Builder.of(LeadedChestBlockEntity::new, LEADED_CHEST).build(null));
    public static final BlockEntityType<BlueprintProjectorBlockEntity> PROJECTOR_BE = registerBE("projector",
            BlockEntityType.Builder.of(BlueprintProjectorBlockEntity::new, BLUEPRINT_PROJECTOR).build(null));
    public static final BlockEntityType<FissionCoreBlockEntity> FISSION_CORE_BE = registerBE("fission_core",
            BlockEntityType.Builder.of(FissionCoreBlockEntity::new, FISSION_CORE).build(null));
    public static final BlockEntityType<FusionCoreBlockEntity> FUSION_CORE_BE = registerBE("fusion_core",
            BlockEntityType.Builder.of(FusionCoreBlockEntity::new, FUSION_CORE).build(null));
    public static final BlockEntityType<ReactorCasingBlockEntity> CASING_BE = registerBE("casing",
            BlockEntityType.Builder.of(ReactorCasingBlockEntity::new, FUSION_WALL, TUNGSTEN_PLATING).build(null));

    private static Block registerOnly(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, name), block);
    }

    private static Block registerWithItem(String name, Block block) {
        Block reg = registerOnly(name, block);
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, name), new BlockItem(reg, new Item.Properties()));
        return reg;
    }

    private static BlockEntityType registerBE(String name, BlockEntityType type) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, name), type);
    }

    public static void init() {
        EnergyStorage.SIDED.registerForBlockEntity((be, dir) -> be.energyStorage, DECOMPOSER_BE);
        EnergyStorage.SIDED.registerForBlockEntity((be, dir) -> be.energyStorage, SYNTHESIZER_BE);
        EnergyStorage.SIDED.registerForBlockEntity((be, dir) -> be.energyStorage, FISSION_CORE_BE);
        EnergyStorage.SIDED.registerForBlockEntity((be, dir) -> be.energyStorage, FUSION_CORE_BE);
        EnergyStorage.SIDED.registerForBlockEntity((be, dir) -> be.getEnergyStorage(), CASING_BE);

        ItemStorage.SIDED.registerForBlockEntity(InventoryStorage::of, DECOMPOSER_BE);
        ItemStorage.SIDED.registerForBlockEntity(InventoryStorage::of, SYNTHESIZER_BE);
        ItemStorage.SIDED.registerForBlockEntity(InventoryStorage::of, FISSION_CORE_BE);
        ItemStorage.SIDED.registerForBlockEntity(InventoryStorage::of, FUSION_CORE_BE);
        ItemStorage.SIDED.registerForBlockEntity(InventoryStorage::of, CASING_BE);
        ItemStorage.SIDED.registerForBlockEntity(InventoryStorage::of, LEADED_CHEST_BE);
    }
}