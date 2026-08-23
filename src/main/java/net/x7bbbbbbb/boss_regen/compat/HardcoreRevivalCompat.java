package net.x7bbbbbbb.boss_regen.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;

public class HardcoreRevivalCompat {
    private static final boolean IS_MOD_LOADED = FabricLoader.getInstance().isModLoaded("hardcorerevival");

    /**
     * Checks if a player is knocked out via Hardcore Revival API.
     * Returns false if Hardcore Revival is not loaded.
     */
    public static boolean isPlayerKnockedOut(PlayerEntity player) {
        if (!IS_MOD_LOADED) {
            return false;
        }
        return HardcoreRevivalHelper.isKnockedOut(player);
    }

    private static class HardcoreRevivalHelper {
        private static boolean isKnockedOut(PlayerEntity player) {
            return net.blay09.mods.hardcorerevival.api.HardcoreRevivalAPI.isKnockedOut(player);
        }
    }
}