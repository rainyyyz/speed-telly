package dev.sprintbridge.client.compat;

import net.minecraft.entity.player.InventoryPlayer;

/** Hotbar access with the Yarn PlayerInventory names. */
public final class PlayerInventory {
    public final InventoryPlayer mc;

    PlayerInventory(InventoryPlayer mc) { this.mc = mc; }

    public static int getHotbarSize() { return InventoryPlayer.getHotbarSize(); }
    public int getSelectedSlot() { return mc.currentItem; }
    /** The client sends the slot change on the next controller update or use. */
    public void setSelectedSlot(int slot) { mc.currentItem = slot; }
    public ItemStack getStack(int slot) { return ItemStack.of(mc.getStackInSlot(slot)); }
}
