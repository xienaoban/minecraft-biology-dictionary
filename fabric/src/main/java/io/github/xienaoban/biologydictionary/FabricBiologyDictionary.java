package io.github.xienaoban.biologydictionary;

import io.github.xienaoban.biologydictionary.platform.net.ServerNetRegistrar;
import io.github.xienaoban.biologydictionary.platform.server.CommandRegistrar;
import io.github.xienaoban.biologydictionary.platform.server.ServerEventRegistrar;
import net.fabricmc.api.ModInitializer;

public final class FabricBiologyDictionary implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerNetRegistrar.registerCommonPayloads();
        ServerEventRegistrar.register();
        CommandRegistrar.register();
        BiologyDictionary.forceInitialize();
    }
}
