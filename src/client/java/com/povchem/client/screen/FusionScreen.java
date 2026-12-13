package com.povchem.client.screen;

import com.povchem.PovChemMod;
import com.povchem.menu.FusionMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class FusionScreen extends AbstractContainerScreen<FusionMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "textures/gui/fusionchambergui.png");

    public FusionScreen(FusionMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 187;
        this.inventoryLabelY = 94;
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        gfx.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int energy = menu.data.get(0);
        int max = Math.max(1, menu.data.get(1));
        int bar = (int) (160.0 * energy / max);
        if (bar > 0) gfx.blit(TEX, leftPos + 8, topPos + 38, 0, 187, bar, 3);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0x404040, false);
        boolean ok = menu.data.get(2) == 1;
        gfx.drawString(font, ok ? "Structure: OK" : "Incomplete 13x5x13", 8, 22, ok ? 0x208020 : 0xAA2020, false);
        gfx.drawString(font, "E: " + menu.data.get(0) + " / Need: " + menu.data.get(3), 8, 46, 0x303030, false);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        renderBackground(gfx, mouseX, mouseY, delta);
        super.render(gfx, mouseX, mouseY, delta);
        renderTooltip(gfx, mouseX, mouseY);
    }
}