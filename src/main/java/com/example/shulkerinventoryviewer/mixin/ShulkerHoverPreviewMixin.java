package com.example.shulkerinventoryviewer.mixin;

import com.example.shulkerinventoryviewer.ShulkerInventoryViewer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class ShulkerHoverPreviewMixin {
    @Shadow protected Slot hoveredSlot;

    /*
     * Render from the tooltip extraction hook instead of extractRenderState.
     * Specialized screens (for example FurnaceScreen) can override their render
     * state extraction, while still using the inherited tooltip path. Drawing
     * here makes the preview work for those screens too and places it over the
     * vanilla shulker tooltip, which is intentionally cancelled.
     */
    @Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
    private void shulkerInventoryViewer$renderAndReplaceShulkerTooltip(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        Slot slot = this.hoveredSlot;
        if (slot == null) return;

        ItemStack shulker = slot.getItem();
        if (!ShulkerInventoryViewer.isShulker(shulker)) return;

        ItemStack[] contents = ShulkerInventoryViewer.readContents(shulker);
        Font font = Minecraft.getInstance().font;
        int slotSize = 18;
        int gridWidth = 9 * slotSize;
        int panelWidth = gridWidth + 16;
        int panelHeight = 3 * slotSize + 24;
        int left = mouseX + 14;
        int top = mouseY + 12;
        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        if (left + panelWidth > screenWidth) left = mouseX - panelWidth - 8;
        if (top + panelHeight > screenHeight) top = screenHeight - panelHeight - 4;
        if (top < 4) top = 4;
        if (left < 4) left = 4;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF0101010);
        graphics.fill(left + 1, top + 1, left + panelWidth - 1, top + panelHeight - 1, 0xFF8B8B8B);
        graphics.fill(left + 3, top + 3, left + panelWidth - 3, top + panelHeight - 3, 0xFF373737);
        graphics.text(font, shulker.getHoverName(), left + 8, top + 7, 0xFFFFFFFF, false);

        int gridLeft = left + 8;
        int gridTop = top + 22;
        for (int i = 0; i < 27; i++) {
            int x = gridLeft + (i % 9) * slotSize;
            int y = gridTop + (i / 9) * slotSize;
            graphics.fill(x, y, x + 17, y + 17, 0xFF171717);
            graphics.fill(x + 1, y + 1, x + 16, y + 16, 0xFF8B8B8B);
            graphics.fill(x + 2, y + 2, x + 15, y + 15, 0xFF3F3F3F);
            ItemStack item = contents[i];
            if (!item.isEmpty()) {
                graphics.item(item, x + 1, y + 1);
                graphics.itemDecorations(font, item, x + 1, y + 1);
            }
        }

        ci.cancel();
    }
}
