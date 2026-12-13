package com.povchem.client;

import com.povchem.client.screen.*;
import com.povchem.item.ElementTubeItem;
import com.povchem.item.MoleculeTubeItem;
import com.povchem.registry.PovChemBlocks;
import com.povchem.registry.PovChemItems;
import com.povchem.registry.PovChemMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;

public class PovChemClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(PovChemMenus.DECOMPOSER_MENU, DecomposerScreen::new);
        MenuScreens.register(PovChemMenus.SYNTHESIZER_MENU, SynthesizerScreen::new);
        MenuScreens.register(PovChemMenus.MICROSCOPE_MENU, MicroscopeScreen::new);
        MenuScreens.register(PovChemMenus.FISSION_MENU, FissionScreen::new);
        MenuScreens.register(PovChemMenus.FUSION_MENU, FusionScreen::new);
        MenuScreens.register(PovChemMenus.PROJECTOR_MENU, ProjectorScreen::new);

        BlockRenderLayerMap.INSTANCE.putBlock(PovChemBlocks.GHOST_BLOCK, RenderType.translucent());

        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? ElementTubeItem.getElement(stack).getColor() : 0xFFFFFFFF, PovChemItems.ELEMENT_TUBE);
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            var mol = MoleculeTubeItem.getMolecule(stack);
            return tintIndex == 0 ? mol.color1 : (tintIndex == 1 ? mol.color2 : 0xFFFFFFFF);
        }, PovChemItems.MOLECULE_TUBE);
    }
}