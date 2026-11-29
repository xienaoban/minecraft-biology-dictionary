package io.github.xienaoban.biologydictionary.mixin.entity;

import net.minecraft.world.entity.animal.MushroomCow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MushroomCow.class)
public interface MushroomCowIMixin {
    @Invoker("setMushroomType")
    void biologydictionary$setMushroomType(MushroomCow.MushroomType type);
}
