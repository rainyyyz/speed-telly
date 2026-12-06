package dev.sprintbridge.client.compat;

import net.minecraft.item.ItemBlock;

/** ItemPlacementContext replacements, following 1.8.9 ItemBlock placement rules. */
public final class Placement {
    private Placement() {}

    /** ItemPlacementContext.getBlockPos(): a replaceable target is replaced, otherwise the neighbor is used. */
    public static BlockPos destination(ClientWorld world, BlockHitResult hit) {
        return world.getBlockState(hit.getBlockPos()).isReplaceable() ? hit.getBlockPos() : hit.getBlockPos().offset(hit.getSide());
    }

    /**
     * ItemBlock.canPlaceBlockOnSide: the check PlayerControllerMP runs before it sends the use.
     * It includes entity collision with the destination, the player included.
     */
    public static boolean canPlace(ClientPlayerEntity player, ClientWorld world, BlockHitResult hit) {
        ItemStack stack = player.getMainHandStack();
        if (!stack.isBlockItem()) return false;
        return ((ItemBlock) stack.getItem()).canPlaceBlockOnSide(world.mc, hit.getBlockPos().toMc(),
                hit.getSide().toMc(), player.mc, stack.mc);
    }
}
