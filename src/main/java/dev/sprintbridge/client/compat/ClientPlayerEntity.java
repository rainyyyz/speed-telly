package dev.sprintbridge.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;

import java.util.List;
import java.util.Optional;

/**
 * Yarn 1.21 ClientPlayerEntity API on top of EntityPlayerSP. One wrapper per player entity,
 * so `runner == client.player()` identity checks keep working.
 */
public final class ClientPlayerEntity {
    private static ClientPlayerEntity cached;
    public final EntityPlayerSP mc;

    private ClientPlayerEntity(EntityPlayerSP mc) { this.mc = mc; }

    public static ClientPlayerEntity of(EntityPlayerSP player) {
        if (player == null) return null;
        if (cached == null || cached.mc != player) cached = new ClientPlayerEntity(player);
        return cached;
    }

    // ---- Rotation ----

    public float getYaw() { return mc.rotationYaw; }
    public float getPitch() { return mc.rotationPitch; }

    /**
     * Yarn changeLookDirection(dx, dy): 0.15 degrees per unit, positive dy looks down.
     *
     * <p>1.8.9 casts the crosshair ray (EntityLivingBase.getLook) along rotationYawHead, which the
     * player only copies from rotationYaw once per tick, during the world tick. 1.21 casts along the
     * yaw itself. Keep the head yaw with the yaw so a turn made between ticks is the one the use
     * and the crosshair see, as in 1.21. This is the value vanilla would copy on the next tick.
     */
    public void changeLookDirection(double cursorDeltaX, double cursorDeltaY) {
        mc.setAngles((float) cursorDeltaX, (float) -cursorDeltaY);
        mc.prevRotationYawHead += mc.rotationYaw - mc.rotationYawHead;
        mc.rotationYawHead = mc.rotationYaw;
    }

    /** Same table-based math as the 1.8.9 crosshair ray (Entity.getVectorForRotation). */
    public Vec3d getRotationVector(float pitch, float yaw) {
        float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
        float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
        float f2 = -MathHelper.cos(-pitch * 0.017453292F);
        float f3 = MathHelper.sin(-pitch * 0.017453292F);
        return new Vec3d(f1 * f2, f3, f * f2);
    }

    public Vec3d getRotationVec(float tickDelta) { return Vec3d.of(mc.getLook(tickDelta)); }
    public Direction getHorizontalFacing() { return Direction.of(mc.getHorizontalFacing()); }

    // ---- Position and motion ----

    public double getX() { return mc.posX; }
    public double getY() { return mc.posY; }
    public double getZ() { return mc.posZ; }
    public int getBlockX() { return (int) Math.floor(mc.posX); }
    public int getBlockZ() { return (int) Math.floor(mc.posZ); }
    public Vec3d getEntityPos() { return new Vec3d(mc.posX, mc.posY, mc.posZ); }
    public double getEyeY() { return mc.posY + mc.getEyeHeight(); }
    public Vec3d getEyePos() { return new Vec3d(mc.posX, getEyeY(), mc.posZ); }
    public Vec3d getVelocity() { return new Vec3d(mc.motionX, mc.motionY, mc.motionZ); }
    public Box getBoundingBox() { return Box.of(mc.getEntityBoundingBox()); }
    public float getWidth() { return mc.width; }
    public float getHeight() { return mc.height; }

    public boolean isOnGround() { return mc.onGround; }
    public boolean isSprinting() { return mc.isSprinting(); }
    public boolean isUsingItem() { return mc.isUsingItem(); }
    public boolean isAlive() { return mc.isEntityAlive(); }
    public boolean isSpectator() { return mc.isSpectator(); }
    public boolean hasVehicle() { return mc.ridingEntity != null; }

    // ---- Movement constants (1.8.9 values) ----

    /** MOVEMENT_SPEED attribute, including the sprint modifier. */
    public double getMovementSpeed() {
        return mc.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
    }

    /** JUMP_STRENGTH: 1.8.9 always jumps with 0.42. */
    public double getJumpStrength() { return 0.42F; }

    public double getJumpBoostVelocityModifier() {
        return mc.isPotionActive(Potion.jump) ? (mc.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F : 0;
    }

    public double getFinalGravity() { return 0.08; }

    // ---- Reach, items, abilities ----

    public double getBlockInteractionRange() { return Minecraft.getMinecraft().playerController.getBlockReachDistance(); }
    public ItemStack getMainHandStack() { return ItemStack.of(mc.getHeldItem()); }
    /** 1.8.9 has no off hand. */
    public ItemStack getOffHandStack() { return ItemStack.EMPTY; }
    public PlayerInventory getInventory() { return new PlayerInventory(mc.inventory); }
    public Abilities getAbilities() { return new Abilities(mc.capabilities); }
    public ClientWorld getEntityWorld() { return ClientWorld.of((WorldClient) mc.worldObj); }

    // ---- Supporting block (1.20+ concept, rebuilt from collision boxes) ----

    /**
     * The block under the feet, as Yarn's supportingBlockPos: empty while airborne, otherwise the
     * colliding block below the feet whose center is closest to the player position.
     *
     * <p>Like Yarn's updateSupportingBlockPos, when nothing is under the current footprint it looks
     * again at the footprint before this tick's horizontal movement. Collision resolves Y before X/Z,
     * so a landing can be supported by a block the feet have already slid past.
     */
    public Optional<BlockPos> supportingBlockPos() {
        if (!mc.onGround) return Optional.empty();
        Box bb = getBoundingBox();
        Box below = new Box(bb.minX, bb.minY - 1.0E-6, bb.minZ, bb.maxX, bb.minY, bb.maxZ);
        Optional<BlockPos> found = findSupportingBlock(below);
        if (found.isPresent()) return found;
        return findSupportingBlock(below.offset(-(mc.posX - mc.prevPosX), 0, -(mc.posZ - mc.prevPosZ)));
    }

    private Optional<BlockPos> findSupportingBlock(Box below) {
        ClientWorld world = getEntityWorld();
        Vec3d pos = getEntityPos();
        BlockPos best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        int y0 = (int) Math.floor(below.minY) - 1, y1 = (int) Math.floor(below.maxY);
        for (int x = (int) Math.floor(below.minX); x <= (int) Math.floor(below.maxX); x++) {
            for (int z = (int) Math.floor(below.minZ); z <= (int) Math.floor(below.maxZ); z++) {
                for (int y = y0; y <= y1; y++) {
                    BlockPos cell = new BlockPos(x, y, z);
                    boolean touches = false;
                    for (Box box : world.getBlockState(cell).getCollisionShape().getBoundingBoxes()) {
                        if (box.offset(cell).intersects(below)) { touches = true; break; }
                    }
                    if (!touches) continue;
                    double distance = cell.getSquaredDistance(pos);
                    if (distance < bestDistance || distance == bestDistance && best != null && cell.compareTo(best) < 0) {
                        best = cell;
                        bestDistance = distance;
                    }
                }
            }
        }
        return Optional.ofNullable(best);
    }

    /** Yarn getSteppingPos(): the supporting block, or the cell just below the feet. */
    public BlockPos getSteppingPos() {
        Optional<BlockPos> support = supportingBlockPos();
        if (support.isPresent()) return support.get();
        return BlockPos.ofFloored(mc.posX, mc.posY - 1.0E-5, mc.posZ);
    }

    /** The block whose slipperiness 1.8.9 uses for ground friction. */
    public BlockPos getVelocityAffectingPos() {
        return new BlockPos((int) Math.floor(mc.posX), (int) Math.floor(mc.getEntityBoundingBox().minY) - 1,
                (int) Math.floor(mc.posZ));
    }

    // ---- Collision ----

    /**
     * Entity.adjustMovementForCollisions without step-up, using the 1.8.9 order
     * (Y, then X, then Z) against block collision boxes.
     */
    public static Vec3d adjustMovementForCollisions(ClientPlayerEntity player, Vec3d movement, Box bounds, ClientWorld world) {
        double dx = movement.x, dy = movement.y, dz = movement.z;
        AxisAlignedBB bb = bounds.toMc();
        List<AxisAlignedBB> boxes = world.mc.getCollisionBoxes(bb.addCoord(dx, dy, dz));
        for (AxisAlignedBB box : boxes) dy = box.calculateYOffset(bb, dy);
        bb = bb.offset(0, dy, 0);
        for (AxisAlignedBB box : boxes) dx = box.calculateXOffset(bb, dx);
        bb = bb.offset(dx, 0, 0);
        for (AxisAlignedBB box : boxes) dz = box.calculateZOffset(bb, dz);
        return new Vec3d(dx, dy, dz);
    }
}
