package com.povchem.item;

import com.povchem.radiation.RadiationShield;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

public class HazmatArmorItem extends ArmorItem implements RadiationShield {
    private final float shieldFactor;

    public HazmatArmorItem(Holder<ArmorMaterial> material, Type type, float shieldFactor, Properties p) {
        super(material, type, p);
        this.shieldFactor = shieldFactor;
    }

    @Override
    public float getRadiationReductionFactor(int baseDamage, ItemStack armorStack, Player player) {
        int wear = Math.max(1, baseDamage / 8);
        armorStack.hurtAndBreak(wear, player, this.type.getSlot());
        return shieldFactor;
    }
}