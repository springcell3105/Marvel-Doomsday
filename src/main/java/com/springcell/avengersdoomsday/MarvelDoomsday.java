package com.springcell.avengersdoomsday;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/** Main entry point for the Marvel: Doomsday mod. */
@Mod(MarvelDoomsday.MOD_ID)
public final class MarvelDoomsday {
    public static final String MOD_ID = "avengers_doomsday";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MarvelDoomsday() {
        LOGGER.info("Marvel: Doomsday has been loaded. The multiverse is assembling...");
    }
}
