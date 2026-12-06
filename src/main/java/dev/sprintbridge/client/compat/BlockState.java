package dev.sprintbridge.client.compat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * A block state at a position. Yarn states are position-free, but 1.8.9 needs the world and
 * position for bounds, so this wrapper carries them. Equality compares the state only.
 */
public final class BlockState {
    private final World world;
    private final net.minecraft.util.BlockPos pos;
    private final IBlockState state;

    BlockState(World world, net.minecraft.util.BlockPos pos, IBlockState state) {
        this.world = world;
        this.pos = pos;
        this.state = state;
    }

    public IBlockState mc() { return state; }
    public Block getBlock() { return state.getBlock(); }
    public boolean isAir() { return state.getBlock().getMaterial() == Material.air; }
    public boolean isReplaceable() { return state.getBlock().isReplaceable(world, pos); }
    public float getSlipperiness() { return state.getBlock().slipperiness; }

    public boolean isBottomSlab() {
        Block block = state.getBlock();
        return block instanceof BlockSlab && !((BlockSlab) block).isDouble()
                && state.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.BOTTOM;
    }

    /** Collision boxes in block-local coordinates (stairs give several). */
    public VoxelShape getCollisionShape() {
        List<AxisAlignedBB> found = new ArrayList<AxisAlignedBB>();
        AxisAlignedBB mask = new AxisAlignedBB(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1,
                pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
        state.getBlock().addCollisionBoxesToList(world, pos, state, mask, found, null);
        if (found.isEmpty()) return VoxelShape.EMPTY;
        List<Box> local = new ArrayList<Box>(found.size());
        for (AxisAlignedBB bb : found) local.add(Box.of(bb).offset(-pos.getX(), -pos.getY(), -pos.getZ()));
        return new VoxelShape(local);
    }

    /** Selection box in block-local coordinates. Air and liquids have none, as in 1.21. */
    public VoxelShape getOutlineShape() {
        Block block = state.getBlock();
        Material material = block.getMaterial();
        if (material == Material.air || material.isLiquid()) return VoxelShape.EMPTY;
        block.setBlockBoundsBasedOnState(world, pos);
        AxisAlignedBB bb = block.getSelectedBoundingBox(world, pos);
        if (bb == null) return VoxelShape.EMPTY;
        List<Box> local = new ArrayList<Box>(1);
        local.add(Box.of(bb).offset(-pos.getX(), -pos.getY(), -pos.getZ()));
        return new VoxelShape(local);
    }

    @Override public boolean equals(Object o) {
        return o instanceof BlockState && ((BlockState) o).state == state;
    }

    @Override public int hashCode() { return System.identityHashCode(state); }

    @Override public String toString() { return String.valueOf(state); }
}
