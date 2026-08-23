package net.x7bbbbbbb.boss_regen;

import net.fabricmc.api.ModInitializer;

import net.x7bbbbbbb.boss_regen.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BossRegeneration implements ModInitializer {
	public static final String MOD_ID = "boss_regen";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[Boss Health Tweaks] Don't forget to add bosses to the tags from boss_regen.");
        ConfigManager.load();
	}
}