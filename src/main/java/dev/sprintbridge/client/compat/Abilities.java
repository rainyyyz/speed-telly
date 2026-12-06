package dev.sprintbridge.client.compat;

import net.minecraft.entity.player.PlayerCapabilities;

/** Snapshot of PlayerCapabilities with the Yarn field names. */
public final class Abilities {
    public final boolean flying, creativeMode, allowModifyWorld;

    Abilities(PlayerCapabilities c) {
        flying = c.isFlying;
        creativeMode = c.isCreativeMode;
        allowModifyWorld = c.allowEdit;
    }
}
