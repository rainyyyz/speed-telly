package dev.sprintbridge.client.compat;

/** Yarn-style block hit. A miss keeps the segment end, its nearest block and the travel side. */
public final class BlockHitResult extends HitResult {
    private final Direction side;
    private final BlockPos blockPos;
    private final boolean insideBlock;

    public BlockHitResult(Vec3d pos, Direction side, BlockPos blockPos, boolean insideBlock) {
        this(Type.BLOCK, pos, side, blockPos, insideBlock);
    }

    private BlockHitResult(Type type, Vec3d pos, Direction side, BlockPos blockPos, boolean insideBlock) {
        super(type, pos);
        this.side = side;
        this.blockPos = blockPos;
        this.insideBlock = insideBlock;
    }

    public static BlockHitResult createMissed(Vec3d pos, Direction side, BlockPos blockPos) {
        return new BlockHitResult(Type.MISS, pos, side, blockPos, false);
    }

    public Direction getSide() { return side; }
    public BlockPos getBlockPos() { return blockPos; }
    public boolean isInsideBlock() { return insideBlock; }
}
