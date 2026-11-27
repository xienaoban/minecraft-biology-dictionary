package io.github.xienaoban.biologydictionary.mixin;

import io.github.xienaoban.biologydictionary.core.BiologyDictionaryItem;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.19.2 has no platform API for adding an item to a vanilla creative tab, and this mod's book is
 * not a registered item, so the only shared entry point is the client-side tab filling.
 */
@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {
    @Inject(method = "fillItemList", at = @At("TAIL"))
    private void biologydictionary$addBiologyDictionaryBook(NonNullList<ItemStack> items, CallbackInfo ci) {
        BiologyDictionaryItem.CreativeTabEntry entry = BiologyDictionaryItem.BIOLOGY_DICTIONARY_BOOK_CREATIVE_TAB_ENTRY;
        if ((Object) this == entry.tab()) {
            items.add(entry.stack().get());
        }
    }
}
