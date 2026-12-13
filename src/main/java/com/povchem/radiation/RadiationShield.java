package com.povchem.radiation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
public interface RadiationShield {
    float getRadiationReductionFactor(int baseDamage, ItemStack armorStack, Player player);
}