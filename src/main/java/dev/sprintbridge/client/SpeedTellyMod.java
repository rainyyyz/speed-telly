package dev.sprintbridge.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Forge 1.8.9 entry point for the Speed Telly port.
 * Original mod by DanielAtias (Fabric 1.21.11), GPL-3.0-only.
 */
@Mod(modid = SpeedTellyMod.MODID, useMetadata = true, clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public final class SpeedTellyMod {
    public static final String MODID = "sprintbridge";
    public static final Logger LOG = LogManager.getLogger("Speed Telly");

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LOG.info("Speed Telly (Forge 1.8.9 port) loaded. Bridging logic is not ported yet.");
    }
}
