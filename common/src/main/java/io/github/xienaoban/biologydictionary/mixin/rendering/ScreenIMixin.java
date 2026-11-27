package io.github.xienaoban.biologydictionary.mixin.rendering;

import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 1.19.2 has no {@code Screen#getFont()}. The field itself is still there, just protected,
 * so an accessor is all this needs. {@code Screen#clearFocus()} is private in this version
 * and reached through {@code ComponentPath}, which does not exist yet, so
 * {@code CommonScreen} walks the focus path by hand instead.
 */
@ClientOnly
@Mixin(Screen.class)
public interface ScreenIMixin {
    @Accessor("font")
    Font biologydictionary$getFont();
}
