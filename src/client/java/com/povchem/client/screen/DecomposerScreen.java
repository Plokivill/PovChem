package com.povchem.client.screen;

import com.povchem.PovChemMod;
import com.povchem.menu.DecomposerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class DecomposerScreen extends AbstractContainerScreen<DecomposerMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "textures/gui/chemicaldecomposergui.png");

    public DecomposerScreen(DecomposerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 186;
        this.inventoryLabelY = 92;
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        gfx.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0x404040, false);
        int energy = menu.data.get(0);
        int max = menu.data.get(1);
        gfx.drawString(font, "E: " + energy + "/" + max, 8, 48, 0x206020, false);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        renderBackground(gfx, mouseX, mouseY, delta);
        super.render(gfx, mouseX, mouseY, delta);
        renderTooltip(gfx, mouseX, mouseY);
    }
}