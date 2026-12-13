package com.povchem.recipe;

import com.povchem.chemistry.ElementEnum;
import com.povchem.chemistry.MoleculeEnum;
import com.povchem.item.ElementTubeItem;
import com.povchem.item.MoleculeTubeItem;
import net.minecraft.world.item.ItemStack;

public sealed interface ChemStack permits ChemStack.El, ChemStack.Mol {
    int count();
    ItemStack toItemStack();
    boolean matches(ItemStack stack);

    record El(ElementEnum element, int count) implements ChemStack {
        public El(ElementEnum e) { this(e, 1); }
        @Override public ItemStack toItemStack() { return ElementTubeItem.createStack(element, count); }
        @Override public boolean matches(ItemStack s) {
            return s.getItem() instanceof ElementTubeItem && ElementTubeItem.getElement(s) == element && s.getCount() >= count;
        }
    }

    record Mol(MoleculeEnum molecule, int count) implements ChemStack {
        public Mol(MoleculeEnum m) { this(m, 1); }
        @Override public ItemStack toItemStack() { return MoleculeTubeItem.createStack(molecule, count); }
        @Override public boolean matches(ItemStack s) {
            return s.getItem() instanceof MoleculeTubeItem && MoleculeTubeItem.getMolecule(s) == molecule && s.getCount() >= count;
        }
    }
}