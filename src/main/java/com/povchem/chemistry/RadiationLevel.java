package com.povchem.chemistry;

import net.minecraft.ChatFormatting;

public enum RadiationLevel {
    STABLE(0L, 0, ChatFormatting.GRAY, "Stable"),
    HARDLY_RADIOACTIVE(1728000L, 1, ChatFormatting.GREEN, "Hardly Radioactive"),
    SLIGHTLY_RADIOACTIVE(864000L, 2, ChatFormatting.DARK_GREEN, "Slightly Radioactive"),
    RADIOACTIVE(432000L, 6, ChatFormatting.YELLOW, "Radioactive"),
    HIGHLY_RADIOACTIVE(216000L, 8, ChatFormatting.GOLD, "Highly Radioactive"),
    EXTREMELY_RADIOACTIVE(72000L, 16, ChatFormatting.DARK_RED, "Extremely Radioactive");

    public final long halfLifeTicks;
    public final int damage;
    public final ChatFormatting color;
    public final String displayName;

    RadiationLevel(long halfLifeTicks, int damage, ChatFormatting color, String displayName) {
        this.halfLifeTicks = halfLifeTicks;
        this.damage = damage;
        this.color = color;
        this.displayName = displayName;
    }

    public boolean isRadioactive() {
        return this != STABLE;
    }
}