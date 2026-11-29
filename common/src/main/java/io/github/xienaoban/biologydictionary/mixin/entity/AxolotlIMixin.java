package io.github.xienaoban.biologydictionary.mixin.entity;

import net.minecraft.world.entity.animal.axolotl.Axolotl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Axolotl.class)
public interface AxolotlIMixin {
    @Invoker("setVariant")
    void biologydictionary$setVariant(Axolotl.Variant variant);
}
