package io.github.xienaoban.biologydictionary.platform.util;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ItemUtilsImpl implements ItemUtils.PlatformBridge {
    @Override
    public Item getSpawnEggItem(EntityType<?> entityType) {
        return SpawnEggItem.byId(entityType);
    }
}
