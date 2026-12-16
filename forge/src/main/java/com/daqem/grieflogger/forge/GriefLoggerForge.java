package com.daqem.grieflogger.forge;

import com.daqem.grieflogger.GriefLogger;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(GriefLogger.MOD_ID)
public class GriefLoggerForge {

    public GriefLoggerForge() {
        // Forge 1.20.1 also constructs the mod on clients, where Knot and YAML Config can be missing.
        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
            GriefLogger.init();
        }
    }
}
