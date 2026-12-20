package io.github.xienaoban.biologydictionary.platform.util;

import io.github.xienaoban.biologydictionary.platform.Platform;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public final class ItemUtils {
    private static final PlatformBridge PB = Platform.load(PlatformBridge.class);

    private ItemUtils() {}

    /**
     * Get the spawn egg item of the given entity type.
     * <p>
     * Lives in the platform layer because mod loaders do not agree on how to look up a
     * spawn egg, and callers should not have to care.
     *
     * @return the spawn egg item, or null if the entity type has none
     */
    public static Item getSpawnEggItem(EntityType<?> entityType) {
        return PB.getSpawnEggItem(entityType);
    }

    interface PlatformBridge {
        Item getSpawnEggItem(EntityType<?> entityType);
    }
}
