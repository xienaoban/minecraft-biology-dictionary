package io.github.xienaoban.biologydictionary.mixin.entity;

import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ArmorStand.class)
public interface ArmorStandIMixin {
    @Invoker("setShowArms")
    void biologydictionary$setShowArms(boolean showArms);
}
