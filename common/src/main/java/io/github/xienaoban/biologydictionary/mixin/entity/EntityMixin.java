package io.github.xienaoban.biologydictionary.mixin.entity;

import io.github.xienaoban.biologydictionary.core.skill.entity.EntitySetPortalCooldownSkill;
import io.github.xienaoban.biologydictionary.platform.util.InWaterOverridable;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin implements InWaterOverridable {
    @Shadow
    private int portalCooldown;

    @Unique
    private boolean biologydictionary$inWater;

    @Override
    public void biologydictionary$setInWater(boolean inWater) {
        biologydictionary$inWater = inWater;
    }

    @Inject(method = "isInWater()Z", at = @At(value = "HEAD"), cancellable = true)
    private void biologydictionary$overrideInWater(CallbackInfoReturnable<Boolean> cir) {
        if (biologydictionary$inWater) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "setPortalCooldown()V", at = @At(value = "HEAD"), cancellable = true)
    private void biologydictionary$lockSetPortalCooldown(CallbackInfo ci) {
        if (portalCooldown == EntitySetPortalCooldownSkill.ENTITY_PORTAL_COOLDOWN_INFINITY) {
            ci.cancel();
        }
    }

    @Inject(method = "processPortalCooldown()V", at = @At(value = "HEAD"), cancellable = true)
    private void biologydictionary$lockTickPortalCooldown(CallbackInfo ci) {
        if (portalCooldown == EntitySetPortalCooldownSkill.ENTITY_PORTAL_COOLDOWN_INFINITY) {
            ci.cancel();
        }
    }
}
