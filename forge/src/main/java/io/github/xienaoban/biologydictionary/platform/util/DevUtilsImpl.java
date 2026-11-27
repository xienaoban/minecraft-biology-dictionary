package io.github.xienaoban.biologydictionary.platform.util;

import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Optional;

public final class DevUtilsImpl implements DevUtils.PlatformBridge {
    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public String getModVersion(String modId) {
        Optional<? extends ModContainer> container = ModList.get().getModContainerById(modId);
        return container.map(modContainer -> modContainer.getModInfo().getVersion().toString())
                .orElse("<unknown>");
    }

    @Override
    public String getModName(String modId) {
        Optional<? extends ModContainer> container = ModList.get().getModContainerById(modId);
        return container.map(modContainer -> modContainer.getModInfo().getDisplayName())
                .orElse("<unknown>");
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }

    @Override
    public Path getConfigDir() {
        // 1.19.2 Forge has no single-argument getOrCreateGameRelativePath, and it does not need
        // one: FMLPaths creates every directory entry (CONFIGDIR included) while loading the
        // absolute paths at startup.
        return FMLPaths.CONFIGDIR.get().toAbsolutePath();
    }
}
