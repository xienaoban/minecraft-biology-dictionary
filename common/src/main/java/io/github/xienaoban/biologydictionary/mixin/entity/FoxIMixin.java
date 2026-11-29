package io.github.xienaoban.biologydictionary.mixin.entity;

import net.minecraft.world.entity.animal.Fox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Fox.class)
public interface FoxIMixin {
    @Invoker("setFoxType")
    void biologydictionary$setFoxType(Fox.Type type);
}
