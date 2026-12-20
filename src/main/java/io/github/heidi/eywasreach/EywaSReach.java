package io.github.heidi.eywasreach;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EywaSReach implements ModInitializer {
	public static final String MOD_ID = "eywas-reach";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		EywasReachBlocks.init();
		EywasReachDimension.init();
		EywasReachPortal.init();
		IkranMountManager.init();
		NaviAvatarManager.init();
		TulkunManager.init();
		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
