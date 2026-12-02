package io.github.xienaoban.biologydictionary.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.xienaoban.biologydictionary.client.BiologyDictionaryEvent;
import io.github.xienaoban.biologydictionary.core.BiologyDictionaryItem;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.client.ClientEvents;
import io.github.xienaoban.biologydictionary.platform.util.ClientUtils;
import io.github.xienaoban.biologydictionary.platform.util.PlayerUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
@ClientOnly
public class MinecraftMixin {

    /**
     * 1.20.1 anchors this at the {@code ItemStack#isItemEnabled} call that sits right after the
     * held stack is fetched; 1.19.2 has no feature-flag gating, so we hook the fetch itself and
     * read the stack again ({@code getItemInHand} is a plain getter).
     */
    @Inject(method = "startUseItem",
            at = @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"),
            cancellable = true)
    private void biologydictionary$useBiologyDictionaryScreen(CallbackInfo ci, @Local InteractionHand interactionHand) {
        Minecraft client = (Minecraft) (Object) this;
        LocalPlayer player = ClientUtils.getClientPlayer(client);
        if (player == null) return;
        if (!BiologyDictionaryItem.isBook(player.getItemInHand(interactionHand))) return;
        PlayerUtils.swingHand(player, interactionHand);
        BiologyDictionaryEvent.openBookScreen(client);
        ci.cancel();
    }

    @Inject(method = "updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;)V", at = @At("TAIL"))
    private void biologydictionary$onWorldLeave(ClientLevel level, CallbackInfo ci) {
        if (level != null) { return; }
        for (ClientEvents.ClientListener listener : ClientEvents.WORLD_DISCONNECTING) {
            listener.run((Minecraft) (Object) this);
        }
    }
}
