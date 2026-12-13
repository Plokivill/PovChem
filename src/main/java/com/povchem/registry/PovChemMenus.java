package com.povchem.registry;

import com.povchem.PovChemMod;
import com.povchem.menu.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class PovChemMenus {
    public static final MenuType<DecomposerMenu> DECOMPOSER_MENU = register("decomposer", DecomposerMenu::new);
    public static final MenuType<SynthesizerMenu> SYNTHESIZER_MENU = register("synthesizer", SynthesizerMenu::new);
    public static final MenuType<MicroscopeMenu> MICROSCOPE_MENU = register("microscope", MicroscopeMenu::new);
    public static final MenuType<FissionMenu> FISSION_MENU = register("fission", FissionMenu::new);
    public static final MenuType<FusionMenu> FUSION_MENU = register("fusion", FusionMenu::new);
    public static final MenuType<ProjectorMenu> PROJECTOR_MENU = register("projector", ProjectorMenu::new);

    private static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> factory) {
        return Registry.register(BuiltInRegistries.MENU, ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, name), new MenuType<>(factory, FeatureFlags.VANILLA_SET));
    }

    public static void init() {}
}