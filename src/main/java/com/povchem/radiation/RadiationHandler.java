package com.povchem.radiation;

import com.povchem.chemistry.*;
import com.povchem.component.*;
import com.povchem.item.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RadiationHandler {
    public static RadiationLevel getRadioactivity(ItemStack stack) {
        if (stack.isEmpty()) return RadiationLevel.STABLE;
        if (stack.getItem() instanceof ElementTubeItem) return ElementTubeItem.getElement(stack).radioactivity;
        if (stack.getItem() instanceof MoleculeTubeItem) return MoleculeTubeItem.getMolecule(stack).radioactivity();
        return RadiationLevel.STABLE;
    }

    public static float getStackRadiationPerSecond(ItemStack stack) {
        RadiationLevel rad = getRadioactivity(stack);
        if (!rad.isRadioactive()) return 0f;
        float perItem = switch (rad) {
            case SLIGHTLY_RADIOACTIVE -> 0.5f;
            case RADIOACTIVE -> 1.5f;
            case HIGHLY_RADIOACTIVE -> 2.5f;
            case EXTREMELY_RADIOACTIVE -> 4.0f;
            default -> 0f;
        };
        return perItem * stack.getCount();
    }

    public static void tickPlayerInventory(ServerPlayer player) {
        Level level = player.level();
        if (level.isClientSide || level.getGameTime() % 20 != 0) return;

        Inventory inv = player.getInventory();
        long now = level.getGameTime();
        String dim = level.dimension().location().toString();
        float totalDamagePerSec = 0f;

        for (int i = 0; i != inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            RadiationLevel rad = getRadioactivity(stack);
            if (!rad.isRadioactive()) continue;

            totalDamagePerSec += getStackRadiationPerSecond(stack);

            RadiationData data = stack.get(PovChemDataComponents.RADIATION_DATA);
            if (data == null || !data.dimension().equals(dim)) {
                long start = data == null ? now : data.decayStart();
                stack.set(PovChemDataComponents.RADIATION_DATA, new RadiationData(start, now, dim));
                continue;
            }

            if (now - data.decayStart() >= rad.halfLifeTicks) {
                Component before = stack.getHoverName();
                if (stack.getItem() instanceof ElementTubeItem) {
                    ElementEnum el = ElementTubeItem.getElement(stack);
                    if (el.atomicNumber > 1) {
                        ElementEnum next = ElementEnum.getById(el.atomicNumber - 1);
                        stack.set(PovChemDataComponents.ELEMENT_ID, next.atomicNumber);
                        if (next.radioactivity.isRadioactive()) {
                            stack.set(PovChemDataComponents.RADIATION_DATA, new RadiationData(now, now, dim));
                        } else {
                            stack.remove(PovChemDataComponents.RADIATION_DATA);
                        }
                    }
                } else if (stack.getItem() instanceof MoleculeTubeItem) {
                    ElementEnum radEl = findRadioactiveElement(MoleculeTubeItem.getMolecule(stack));
                    if (radEl != null && radEl.atomicNumber > 1) {
                        ItemStack decayed = ElementTubeItem.createStack(ElementEnum.getById(radEl.atomicNumber - 1), stack.getCount());
                        decayed.set(PovChemDataComponents.RADIATION_DATA, new RadiationData(now, now, dim));
                        inv.setItem(i, decayed);
                        stack = decayed;
                    }
                }
                player.sendSystemMessage(Component.translatable("message.povchem.radiation_decay", before, stack.getHoverName()));
            } else {
                stack.set(PovChemDataComponents.RADIATION_DATA, new RadiationData(data.decayStart(), now, dim));
            }
        }

        // Нанесение суммарного (стакнутого) урона каждую секунду в Выживании/Приключении
        if (totalDamagePerSec > 0f && !player.isCreative() && !player.isSpectator()) {
            int rawInt = Math.max(1, Math.round(totalDamagePerSec));
            float factor = getShieldFactor(player, rawInt);
            float finalDamage = totalDamagePerSec * factor;
            if (finalDamage >= 0.25f) {
                player.hurt(player.damageSources().magic(), finalDamage);
            }
            if (finalDamage >= 1.0f) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, true, false));
            }
            if (finalDamage >= 3.0f) {
                player.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0, true, false));
            }
        }
    }

    private static ElementEnum findRadioactiveElement(MoleculeEnum mol) {
        if (mol == null) return null;
        for (ChemicalComponent c : mol.components) {
            if (c instanceof ChemicalComponent.ElementPart ep && ep.element().radioactivity.isRadioactive()) return ep.element();
            if (c instanceof ChemicalComponent.MoleculePart mp && mp.molecule().radioactivity().isRadioactive()) {
                ElementEnum nested = findRadioactiveElement(mp.molecule());
                if (nested != null) return nested;
            }
        }
        return null;
    }

    public static float getShieldFactor(ServerPlayer player, int baseDamage) {
        float factor = 1.0f;
        for (ItemStack armor : player.getArmorSlots()) {
            if (!armor.isEmpty() && armor.getItem() instanceof RadiationShield shield) {
                factor -= shield.getRadiationReductionFactor(baseDamage, armor, player);
            }
        }
        return Math.max(0f, factor);
    }

    public static void applyRadiationDamage(ServerPlayer player, int baseDamage) {
        float factor = getShieldFactor(player, baseDamage);
        int finalDamage = Math.round(baseDamage * factor);
        if (finalDamage > 0) player.hurt(player.damageSources().magic(), finalDamage);
    }

    public static String formatTicks(long ticks) {
        long sec = Math.max(0L, ticks / 20L);
        long m = sec / 60L, s = sec % 60L;
        return m > 0 ? m + "m " + s + "s" : s + "s";
    }
}