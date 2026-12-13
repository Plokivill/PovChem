package com.povchem.item;

import com.povchem.chemistry.*;
import com.povchem.component.*;
import com.povchem.registry.PovChemItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public class MoleculeTubeItem extends Item {
    public MoleculeTubeItem(Properties p) { super(p); }

    public static ItemStack createStack(MoleculeEnum mol, int count) {
        ItemStack s = new ItemStack(PovChemItems.MOLECULE_TUBE, count);
        s.set(PovChemDataComponents.MOLECULE_ID, mol.id);
        return s;
    }

    public static MoleculeEnum getMolecule(ItemStack s) {
        Integer id = s.get(PovChemDataComponents.MOLECULE_ID);
        return id == null ? MoleculeEnum.water : MoleculeEnum.getById(id);
    }

    @Override
    public Component getName(ItemStack s) {
        MoleculeEnum mol = getMolecule(s);
        Component loc = Component.translatable(mol.getTranslationKey());
        return loc.getString().equals(mol.getTranslationKey()) ? Component.literal(mol.keyName) : loc;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return 16; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        MoleculeEnum mol = getMolecule(stack);
        if (!level.isClientSide) {
            PharmacologyEffects.apply(mol, entity);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5f, 0.95f);
        }
        if (!(entity instanceof Player p) || !p.isCreative()) {
            stack.shrink(1);
            if (entity instanceof Player p) p.getInventory().add(new ItemStack(PovChemItems.EMPTY_TUBE));
        }
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack s, Level lvl, Entity e, int slot, boolean sel) {
        if (!lvl.isClientSide && getMolecule(s).radioactivity().isRadioactive() && !s.has(PovChemDataComponents.RADIATION_DATA)) {
            long t = lvl.getGameTime();
            s.set(PovChemDataComponents.RADIATION_DATA, new RadiationData(t, t, lvl.dimension().location().toString()));
        }
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        MoleculeEnum mol = getMolecule(s);
        tip.add(Component.literal(mol.getSubscriptFormula()).withStyle(ChatFormatting.BLUE));
        tip.add(Component.literal(mol.radioactivity().displayName).withStyle(mol.radioactivity().color));
        tip.add(Component.literal(mol.roomState.displayName).withStyle(ChatFormatting.DARK_GRAY));
        if (PharmacologyEffects.hasEffects(mol)) {
            tip.add(Component.literal("Drinkable (Right-Click)").withStyle(ChatFormatting.DARK_GREEN));
        }
    }
}