package io.github.xienaoban.biologydictionary.platform.util;

/**
 * Implemented by {@code EntityMixin} for entities rendered outside a level. Such entities never
 * update their fluid interaction, so {@link net.minecraft.world.entity.Entity#isInWater()} would
 * always be false and the entity would be displayed as beached.
 */
public interface InWaterOverridable {
    void biologydictionary$setInWater(boolean inWater);
}
