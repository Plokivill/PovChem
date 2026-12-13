package com.povchem.component;

import com.mojang.serialization.Codec;
import com.povchem.PovChemMod;
import com.povchem.polytool.PolytoolData;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;

public class PovChemDataComponents {
    public static final DataComponentType<Integer> ELEMENT_ID = register("element_id",
            DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DataComponentType<Integer> MOLECULE_ID = register("molecule_id",
            DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DataComponentType<RadiationData> RADIATION_DATA = register("radiation_data",
            DataComponentType.<RadiationData>builder().persistent(RadiationData.CODEC).networkSynchronized(RadiationData.STREAM_CODEC).build());

    public static final DataComponentType<PolytoolData> POLYTOOL_DATA = register("polytool_data",
            DataComponentType.<PolytoolData>builder().persistent(PolytoolData.CODEC).networkSynchronized(PolytoolData.STREAM_CODEC).build());

    private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, name), type);
    }

    public static void init() {}
}