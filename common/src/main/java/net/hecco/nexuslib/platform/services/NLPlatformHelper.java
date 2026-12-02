package net.hecco.nexuslib.platform.services;

import net.hecco.nexuslib.NexusLib;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

import java.nio.file.Path;

public interface NLPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given id is loaded.
     *
     * @param modId The mod to check if it is loaded.
     * @return True if the mod is loaded, false otherwise.
     */
    boolean isModLoaded(String modId);

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Gets the game directory for the current loader.
     */
    Path gameDir();

    boolean isDatagen();
    /**
     * Gets the name of the environment type as a string.
     *
     * @return The name of the environment type.
     */
    default String getEnvironmentName() {

        return isDevelopmentEnvironment() ? "development" : "production";
    }

    boolean isClientSide();

    /**
     * Sets the loot table ID - only works on specific platforms, i.e. NeoForge.
     */
    default void setLootTableID(LootTable table, ResourceLocation id) {
        try {
            throw new IllegalArgumentException("This method doesn't work on this platform - please don't use this");
        }
        catch (IllegalArgumentException exc) {
            NexusLib.LOGGER.error("Cannot invoke setLootTableID, see below:", exc);
        }
    }
}