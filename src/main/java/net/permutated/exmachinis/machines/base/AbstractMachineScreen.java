package net.permutated.exmachinis.machines.base;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.permutated.exmachinis.util.ResourceUtil;
import net.permutated.exmachinis.util.TextureHolder;
import net.permutated.exmachinis.util.WorkStatus;

import java.util.List;

import static net.permutated.exmachinis.util.TranslationKey.translateTooltip;

public class AbstractMachineScreen<T extends AbstractMachineMenu> extends AbstractContainerScreen<T> {
    protected final Identifier gui;

    protected AbstractMachineScreen(T container, Inventory inv, Component name, String machine) {
        super(container, inv, name);
        this.gui = ResourceUtil.gui(machine);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        renderBg(graphics);
        super.extractContents(graphics, mouseX, mouseY, partialTicks);
    }

    private void blit(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, gui, x, y, u, v, width, height, 256, 256);
    }

    protected void renderBg(GuiGraphicsExtractor graphics) {
        int relX = this.leftPos;
        int relY = this.topPos;
        blit(graphics, relX, relY, 0, 0, this.imageWidth, this.imageHeight);


        int statusOffsetX = this.menu.enableComparatorSlot ? 134 : 116;
        // render work status texture
        if (this.menu.getWorkStatus() == WorkStatus.WORKING) {
            blit(graphics, relX + statusOffsetX, relY + 36, 224, 0, 16, 16);
        } else if(this.menu.getWorkStatus() == WorkStatus.REDSTONE_DISABLED) {
            blit(graphics, relX + statusOffsetX, relY + 36, 240, 0, 16, 16);
        } else {
            blit(graphics, relX + statusOffsetX, relY + 36, 208, 0, 16, 16);
        }

        // texture offset - addon texture
        if (!this.menu.enableComparatorSlot) {
            float energyFraction = this.menu.dataHolder.getEnergyFraction();
            var energyHolder = new TextureHolder(152, 18, 176, 0, 16, 52);
            blit(graphics,
                relX + energyHolder.progressOffsetX(),
                relY + energyHolder.progressHeightOffset(energyFraction),
                energyHolder.textureOffsetX(),
                energyHolder.textureOffsetY(),
                energyHolder.textureWidth(),
                energyHolder.getHeightFraction(energyFraction)
            );
        }

        // work progress
        float workFraction = this.menu.dataHolder.getWorkFraction();
        int progressOffsetX = this.menu.enableComparatorSlot ? 152 : 134;
        var progressHolder = new TextureHolder(progressOffsetX, 18, 192, 0, 16, 52);
        blit(graphics,
            relX + progressHolder.progressOffsetX(),
            relY + progressHolder.progressHeightOffset(workFraction),
            progressHolder.textureOffsetX(),
            progressHolder.textureOffsetY(),
            progressHolder.textureWidth(),
            progressHolder.getHeightFraction(workFraction)
        );
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        super.extractTooltip(graphics, x, y);

        int upgradeOffsetX = this.menu.enableComparatorSlot ? 134 : 116;
        int progressOffsetX = this.menu.enableComparatorSlot ? 152 : 134;

        if (this.isHovering(upgradeOffsetX, 36, 16, 16, x, y)) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(this.menu.getWorkStatus().getTranslation()), x, y);
        }

        if (this.isHovering(152, 18, 16, 52, x, y) && !this.menu.enableComparatorSlot) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(
                translateTooltip("fluxBar"),
                translateTooltip("fluxData", this.menu.dataHolder.getEnergy(), this.menu.dataHolder.getMaxEnergy())
            ), x, y);
        }

        if (this.isHovering(progressOffsetX, 18, 16, 52, x, y)) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(
                translateTooltip("workBar"),
                translateTooltip("workData", this.menu.dataHolder.getWork(), this.menu.dataHolder.getMaxWork())
            ), x, y);
        }

        if (this.isHovering(upgradeOffsetX, 54, 16, 16, x, y) && shouldShowSlotTooltip()) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(translateTooltip("upgradeSlot")), x, y);
        }

        if (this.isHovering(upgradeOffsetX, 18, 16, 16, x, y) && this.menu.enableComparatorSlot && shouldShowSlotTooltip()) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(translateTooltip("comparatorSlot")), x, y);
        }

        if (this.isHovering(80, 36, 16, 16, x, y) && this.menu.enableMeshSlot && shouldShowSlotTooltip()) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(translateTooltip("meshSlot")), x, y);
        }
    }

    private boolean shouldShowSlotTooltip() {
        return this.menu.getCarried().isEmpty() && this.hoveredSlot != null && !this.hoveredSlot.hasItem();
    }
}
