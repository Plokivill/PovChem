package com.povchem.client.screen;

import com.povchem.PovChemMod;
import com.povchem.menu.FissionMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class FissionScreen extends AbstractContainerScreen<FissionMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "textures/gui/fissiongui.png");

    public FissionScreen(FissionMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        gfx.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0x404040, false);
        boolean ok = menu.data.get(2) == 1;
        gfx.drawString(font, ok ? "Structure: OK" : "Incomplete 5x5x5", 8, 40, ok ? 0x208020 : 0xAA2020, false);
        gfx.drawString(font, "E: " + menu.data.get(0) + " (Need: " + menu.data.get(3) + ")", 8, 50, 0x303030, false);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        renderBackground(gfx, mouseX, mouseY, delta);
        super.render(gfx, mouseX, mouseY, delta);
        renderTooltip(gfx, mouseX, mouseY);
    }
}