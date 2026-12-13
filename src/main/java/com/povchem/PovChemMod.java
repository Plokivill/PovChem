package com.povchem;

import com.povchem.block.entity.FissionCoreBlockEntity;
import com.povchem.block.entity.FusionCoreBlockEntity;
import com.povchem.chemistry.ChemicalWorldReactions;
import com.povchem.chemistry.PharmacologyEffects;
import com.povchem.compat.ModCompatBridge;
import com.povchem.component.PovChemDataComponents;
import com.povchem.multiblock.BlueprintData;
import com.povchem.network.TransferSynthesisPayload;
import com.povchem.radiation.RadiationHandler;
import com.povchem.recipe.ChemRecipeRegistry;
import com.povchem.registry.PovChemBlocks;
import com.povchem.registry.PovChemItems;
import com.povchem.registry.PovChemMenus;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PovChemMod implements ModInitializer {
    public static final String MOD_ID = "povchem";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PovChemDataComponents.init();
        PovChemBlocks.init();
        PovChemItems.init();
        PovChemMenus.init();
        PharmacologyEffects.init();
        ChemRecipeRegistry.init();
        TransferSynthesisPayload.register();
        ChemicalWorldReactions.init();

        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(MOD_ID, "uranium_ore"))
        );

        ServerLifecycleEvents.SERVER_STARTED.register(ModCompatBridge::scanAndGenerateCompatRecipes);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            if (success) {
                ChemRecipeRegistry.init();
                ModCompatBridge.scanAndGenerateCompatRecipes(server);
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (player.isShiftKeyDown()) return InteractionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (state.is(PovChemBlocks.FUSION_WALL) || state.is(PovChemBlocks.TUNGSTEN_PLATING)) {
                if (world.isClientSide) return InteractionResult.SUCCESS;
                for (int dx = -8; dx != 9; dx++) {
                    for (int dy = -5; dy != 6; dy++) {
                        for (int dz = -8; dz != 9; dz++) {
                            BlockPos p = pos.offset(dx, dy, dz);
                            BlockEntity be = world.getBlockEntity(p);
                            if (be instanceof FusionCoreBlockEntity fusion && (fusion.isStructureComplete()
                                    || BlueprintData.validateStructure(world, p, BlueprintData.FUSION_13X5X13, 6, 1, 6)
                                    || BlueprintData.validateStructure(world, p, BlueprintData.FUSION_13X5X13, 6, 2, 6))) {
                                player.openMenu((MenuProvider) fusion);
                                return InteractionResult.CONSUME;
                            }
                            if (be instanceof FissionCoreBlockEntity fission && (fission.isStructureComplete()
                                    || BlueprintData.validateStructure(world, p, BlueprintData.FISSION_5X5X5, 2, 2, 2))) {
                                player.openMenu((MenuProvider) fission);
                                return InteractionResult.CONSUME;
                            }
                        }
                    }
                }
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                RadiationHandler.tickPlayerInventory(player);
                ChemicalWorldReactions.tickDroppedItemsInWater(player);
            }
        });

        LOGGER.info("PovChem initialized successfully!");
    }
}