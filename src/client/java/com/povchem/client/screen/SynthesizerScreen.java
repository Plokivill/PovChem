package com.povchem.client.screen;

import com.povchem.PovChemMod;
import com.povchem.menu.SynthesizerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SynthesizerScreen extends AbstractContainerScreen<SynthesizerMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "textures/gui/synthesisgui.png");

    public SynthesizerScreen(SynthesizerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 205;
        this.inventoryLabelY = 113;
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        gfx.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0x404040, false);
        int energy = menu.data.get(0);
        int cost = menu.data.get(2);
        gfx.drawString(font, "E: " + energy, 8, 60, 0x206020, false);
        if (cost > 0) gfx.drawString(font, "Cost: " + cost, 8, 70, 0x602020, false);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        renderBackground(gfx, mouseX, mouseY, delta);
        super.render(gfx, mouseX, mouseY, delta);
        renderTooltip(gfx, mouseX, mouseY);
    }
}