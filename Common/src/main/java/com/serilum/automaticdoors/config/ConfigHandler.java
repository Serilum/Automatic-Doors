package com.serilum.automaticdoors.config;

import com.serilum.collective.config.DuskConfig;
import com.serilum.automaticdoors.util.Reference;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<String, List<String>>();

	@Entry(min = 0, max = 10000) public static int doorOpenTime = 2500;
	@Entry public static boolean shouldOpenIronDoors = true;
	@Entry public static boolean preventOpeningOnSneak = true;
	@Entry public static boolean shouldOpenFenceGates = false;

	public static void initConfig() {
		configMetaData.put("doorOpenTime", Arrays.asList(
			"The time in ms the door should stay open."
		));
		configMetaData.put("shouldOpenIronDoors", Arrays.asList(
			"When enabled, iron doors will also be opened automatically."
		));
		configMetaData.put("preventOpeningOnSneak", Arrays.asList(
			"When enabled, doors won't be opened automatically when the player is sneaking."
		));
		configMetaData.put("shouldOpenFenceGates", Arrays.asList(
			"When enabled, fence gates will also be opened automatically."
		));

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}