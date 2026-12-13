package com.povchem.item;
import com.povchem.chemistry.*;
import com.povchem.component.*;
import com.povchem.registry.PovChemItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public class ElementTubeItem extends Item {
    public ElementTubeItem(Properties p) { super(p); }

    public static ItemStack createStack(ElementEnum el, int count) {
        ItemStack s = new ItemStack(PovChemItems.ELEMENT_TUBE, count);
        s.set(PovChemDataComponents.ELEMENT_ID, el.atomicNumber);
        return s;
    }

    public static ElementEnum getElement(ItemStack s) {
        Integer id = s.get(PovChemDataComponents.ELEMENT_ID);
        ElementEnum el = id == null ? ElementEnum.H : ElementEnum.getById(id);
        return el != null ? el : ElementEnum.H;
    }

    @Override
    public Component getName(ItemStack s) {
        ElementEnum el = getElement(s);
        Component loc = Component.translatable(el.getTranslationKey());
        return loc.getString().equals(el.getTranslationKey()) ? Component.literal(el.englishName) : loc;
    }

    @Override
    public void inventoryTick(ItemStack s, Level lvl, Entity e, int slot, boolean sel) {
        if (!lvl.isClientSide && getElement(s).radioactivity.isRadioactive() && !s.has(PovChemDataComponents.RADIATION_DATA)) {
            long t = lvl.getGameTime();
            s.set(PovChemDataComponents.RADIATION_DATA, new RadiationData(t, t, lvl.dimension().location().toString()));
        }
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        ElementEnum el = getElement(s);
        tip.add(Component.literal(el.symbol + " (" + el.atomicNumber + ")").withStyle(ChatFormatting.BLUE));
        tip.add(Component.literal(el.radioactivity.displayName).withStyle(el.radioactivity.color));
        tip.add(Component.literal(el.classification.displayName).withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal(el.roomState.displayName).withStyle(ChatFormatting.DARK_GRAY));
    }
}