package dev.sprintbridge.client.compat;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

/** Null-safe view of a 1.8.9 ItemStack (1.8.9 uses null for an empty slot). */
public final class ItemStack {
    public static final ItemStack EMPTY = new ItemStack(null);
    public final net.minecraft.item.ItemStack mc;

    private ItemStack(net.minecraft.item.ItemStack mc) { this.mc = mc; }

    public static ItemStack of(net.minecraft.item.ItemStack stack) { return stack == null ? EMPTY : new ItemStack(stack); }

    public boolean isEmpty() { return mc == null || mc.stackSize <= 0 || mc.getItem() == null; }
    public Item getItem() { return isEmpty() ? null : mc.getItem(); }
    public int getCount() { return isEmpty() ? 0 : mc.stackSize; }
    /** stack.getItem() instanceof BlockItem */
    public boolean isBlockItem() { return getItem() instanceof ItemBlock; }
    /** Adventure-mode CanPlaceOn check. */
    public boolean canPlaceOn(Block block) { return !isEmpty() && mc.canPlaceOn(block); }

    @Override public String toString() { return isEmpty() ? "empty" : String.valueOf(mc); }
}
