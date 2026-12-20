package io.github.xienaoban.biologydictionary.platform.util;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;

public final class ItemUtilsImpl implements ItemUtils.PlatformBridge {
    @Override
    public Item getSpawnEggItem(EntityType<?> entityType) {
        return ForgeSpawnEggItem.fromEntityType(entityType);
    }
}
