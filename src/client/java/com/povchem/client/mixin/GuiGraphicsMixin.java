package com.povchem.client.mixin;

import com.povchem.chemistry.ElementEnum;
import com.povchem.item.ElementTubeItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    private void povchem(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        if (!stack.isEmpty() && stack.getItem() instanceof ElementTubeItem) {
            ElementEnum el = ElementTubeItem.getElement(stack);
            GuiGraphics self = (GuiGraphics) (Object) this;
            self.pose().pushPose();
            self.pose().translate(x + 1, y + 1, 250.0f);
            self.pose().scale(0.65f, 0.65f, 1.0f);
            self.drawString(font, el.symbol, 0, 0, 0xFFFFFFFF, true);
            self.pose().popPose();
        }
    }
}