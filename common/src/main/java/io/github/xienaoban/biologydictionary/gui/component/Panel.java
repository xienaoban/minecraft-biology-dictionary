package io.github.xienaoban.biologydictionary.gui.component;

import io.github.xienaoban.biologydictionary.gui.util.Textures;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElement;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElementBox;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenRenderingContext;

/**
 * A plain bordered panel drawn as a nine-slice from the icon atlas. It only draws
 * itself; laying out any content inside it is up to the owner. The box spans the
 * whole atlas cell, including the transparent outer ring a resource pack may fill.
 */
@ClientOnly
public class Panel extends ScreenElement {
    public static final float MIN_WIDTH = 16, MIN_HEIGHT = 16;

    private static final int TEXTURE_X = 150, TEXTURE_Y = 200;
    private static final int TEXTURE_WIDTH = 40, TEXTURE_HEIGHT = 20;
    private static final int BORDER = 8;

    public Panel() {
        super(false, false);
    }

    @Override
    protected void onRender(ScreenRenderingContext ctx) {
        super.onRender(ctx);
        ScreenElementBox box = getBox();
        ctx.renderNineSlice(Textures.ICONS,
                TEXTURE_X, TEXTURE_Y, TEXTURE_X + TEXTURE_WIDTH, TEXTURE_Y + TEXTURE_HEIGHT,
                BORDER, BORDER, BORDER, BORDER,
                ctx.getZ(), box.getLeft(), box.getTop(), box.getRight(), box.getBottom());
    }
}
