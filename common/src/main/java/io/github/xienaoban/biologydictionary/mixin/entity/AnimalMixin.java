package io.github.xienaoban.biologydictionary.mixin.entity;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.xienaoban.biologydictionary.config.ConfigsManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Animal.class)
public class AnimalMixin {

    /**
     * Make the baby inherit the silent status of both parents.
     * 1.20.1 has a standalone {@code finalizeSpawnChildFromBreeding} to hook; 1.19.2 does the whole
     * thing inside {@code spawnChildFromBreeding}, so we hook the moment the baby enters the world.
     */
    @Inject(method = "spawnChildFromBreeding",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)V"))
    private void biologydictionary$inheritSilentFromParents(ServerLevel serverLevel, Animal otherParent,
                                                            CallbackInfo ci, @Local AgeableMob ageableMob) {
        // Check if the config is enabled
        if (!ConfigsManager.getServer().isInheritSilentFromParents()) {
            return;
        }

        // Check if both parents are silent
        Animal self = (Animal) (Object) this;
        if (!self.isSilent() || !otherParent.isSilent()) {
            return;
        }

        // Check if baby exists and set it to silent
        if (ageableMob != null) {
            ageableMob.setSilent(true);
        }
    }
}
