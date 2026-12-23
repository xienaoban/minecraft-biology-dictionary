package io.github.xienaoban.biologydictionary.gui.component;

import io.github.xienaoban.biologydictionary.gui.util.Colors;
import io.github.xienaoban.biologydictionary.gui.util.Textures;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElement;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElementBox;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenRenderingContext;
import net.minecraft.network.chat.Component;

/**
 * The small chip skin: a nine-slice frame with normal and hovered states. The box
 * is the visible chip area; the art is drawn one transparent pixel beyond each
 * side, so resource packs may fill that ring. Subclasses handle clicks in
 * {@code onMouseDown} and draw the label by calling {@link #renderCenteredText} from
 * {@code onRender}.
 */
@ClientOnly
public class Chip extends ScreenElement {
    private static final int TEXTURE_X = 150, HOVERED_TEXTURE_X = 170, TEXTURE_Y = 230;
    private static final int TEXTURE_WIDTH = 20, TEXTURE_HEIGHT = 10;
    private static final int BORDER = 2;

    public Chip() {
        super(true, true);
    }

    protected void renderLabel(ScreenRenderingContext ctx, Component label, float textScale) {
        renderCenteredText(ctx, label, Colors.COMMON_LIGHT_TEXT, textScale);
    }

    @Override
    protected void onRender(ScreenRenderingContext ctx) {
        super.onRender(ctx);
        ScreenElementBox box = getBox();
        boolean hovered = ctx.getElementScreen().getHoveredElement() == this;
        int textureX = hovered ? HOVERED_TEXTURE_X : TEXTURE_X;
        float top = box.getTop() + (box.getHeight() - TEXTURE_HEIGHT) / 2F;
        ctx.renderNineSlice(Textures.ICONS, textureX, TEXTURE_Y,
                textureX + TEXTURE_WIDTH, TEXTURE_Y + TEXTURE_HEIGHT,
                BORDER, 0, BORDER, 0,
                ctx.getZ(), box.getLeft() - 1, top, box.getRight() + 1, top + TEXTURE_HEIGHT);
    }
}
