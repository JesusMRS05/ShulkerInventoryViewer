package com.example.shulkerinventoryviewer;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public final class ShulkerInventoryViewer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The preview is rendered by ShulkerHoverPreviewMixin while the cursor is over a shulker.
    }

    public static boolean isShulker(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    public static ItemStack[] readContents(ItemStack shulker) {
        ItemStack[] result = new ItemStack[27];
        for (int i = 0; i < result.length; i++) result[i] = ItemStack.EMPTY;

        ItemContainerContents contents = shulker.get(DataComponents.CONTAINER);
        if (contents != null) {
            NonNullList<ItemStack> slots = NonNullList.withSize(27, ItemStack.EMPTY);
            contents.copyInto(slots);
            for (int i = 0; i < result.length; i++) {
                ItemStack stack = slots.get(i);
                result[i] = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
            }
        }
        return result;
    }
}
