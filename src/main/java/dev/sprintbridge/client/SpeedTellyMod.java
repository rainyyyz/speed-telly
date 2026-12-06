package dev.sprintbridge.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/**
 * Forge 1.8.9 entry point for the Speed Telly port.
 * Original mod by DanielAtias (Fabric 1.21.11), GPL-3.0-only.
 */
@Mod(modid = SpeedTellyMod.MODID, useMetadata = true, clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public final class SpeedTellyMod {
    public static final String MODID = "sprintbridge";
    public static final Logger LOG = LogManager.getLogger("Speed Telly");
    private static File configDir;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        configDir = event.getModConfigurationDirectory();
        SprintBridge.init(configDir);
        MinecraftForge.EVENT_BUS.register(new ControlsButton());
        LOG.info("Speed Telly (Forge 1.8.9 port) loaded.");
    }

    static File configDir() { return configDir; }
}
