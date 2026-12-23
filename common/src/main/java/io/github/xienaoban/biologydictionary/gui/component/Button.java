package io.github.xienaoban.biologydictionary.gui.component;

import io.github.xienaoban.biologydictionary.gui.util.Colors;
import io.github.xienaoban.biologydictionary.gui.util.Textures;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElement;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElementBox;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenRenderingContext;
import net.minecraft.network.chat.Component;

/**
 * The generic button skin: a nine-slice frame with normal and hovered states.
 * Subclasses handle clicks in {@code onMouseDown} and draw the label by calling
 * {@link #renderCenteredText} from {@code onRender}.
 */
@ClientOnly
public class Button extends ScreenElement {
    public static final float WIDTH = 60, HEIGHT = 10;

    private static final int TEXTURE_X = 150, HOVERED_TEXTURE_X = 170, TEXTURE_Y = 240;
    private static final int TEXTURE_WIDTH = 20, TEXTURE_HEIGHT = 10;
    private static final int BORDER = 2;
    private static final float TEXT_SIZE = 0.5F;

    public Button() {
        super(true, true);
        getBox().setSize(WIDTH, HEIGHT);
    }

    protected void renderLabel(ScreenRenderingContext ctx, Component label) {
        renderCenteredText(ctx, label, Colors.WHITE, TEXT_SIZE);
    }

    @Override
    protected void onRender(ScreenRenderingContext ctx) {
        super.onRender(ctx);
        ScreenElementBox box = getBox();
        boolean hovered = ctx.getElementScreen().getHoveredElement() == this;
        int textureX = hovered ? HOVERED_TEXTURE_X : TEXTURE_X;
        ctx.renderNineSlice(Textures.ICONS, textureX, TEXTURE_Y,
                textureX + TEXTURE_WIDTH, TEXTURE_Y + TEXTURE_HEIGHT,
                BORDER, 0, BORDER, 0,
                ctx.getZ(), box.getLeft(), box.getTop(), box.getRight(), box.getBottom());
    }
}
