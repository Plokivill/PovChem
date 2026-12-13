package com.povchem.chemistry;

public enum ElementClassification {
    NONMETAL("Non-metal", 0xFF44FF44),
    INERT_GAS("Inert gas", 0xFF8844FF),
    HALOGEN("Halogen", 0xFFFFFF44),
    ALKALI_METAL("Alkali metal", 0xFFFF4444),
    ALKALINE_EARTH_METAL("Alkaline earth metal", 0xFFFF8844),
    METALLOID("Metalloid", 0xFF44FFFF),
    OTHER_METAL("Other metal", 0xFF4488FF),
    TRANSITION_METAL("Transition metal", 0xFFFFAA66),
    LANTHANIDE("Lanthanide", 0xFF88FFAA),
    ACTINIDE("Actinide", 0xFF88AAFF);

    public final String displayName;
    public final int color;

    ElementClassification(String displayName, int color) {
        this.displayName = displayName;
        this.color = color;
    }
}