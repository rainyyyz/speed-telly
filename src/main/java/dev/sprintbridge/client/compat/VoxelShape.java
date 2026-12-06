package dev.sprintbridge.client.compat;

import java.util.Collections;
import java.util.List;

/** A block shape as local (0..1) boxes, like Yarn's VoxelShape.getBoundingBoxes(). */
public final class VoxelShape {
    public static final VoxelShape EMPTY = new VoxelShape(Collections.<Box>emptyList());
    private final List<Box> boxes;

    public VoxelShape(List<Box> boxes) { this.boxes = Collections.unmodifiableList(boxes); }

    public List<Box> getBoundingBoxes() { return boxes; }
    public boolean isEmpty() { return boxes.isEmpty(); }

    /** Block.isShapeFullCube: exactly one unit cube. */
    public boolean isFullCube() {
        if (boxes.size() != 1) return false;
        Box b = boxes.get(0);
        return b.minX <= 0 && b.minY <= 0 && b.minZ <= 0 && b.maxX >= 1 && b.maxY >= 1 && b.maxZ >= 1;
    }
}
