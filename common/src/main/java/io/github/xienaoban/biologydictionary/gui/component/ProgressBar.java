package io.github.xienaoban.biologydictionary.gui.component;

import io.github.xienaoban.biologydictionary.gui.util.Textures;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElement;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElementBox;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenRenderingContext;

/**
 * A horizontal progress bar drawn as a horizontal three-slice from the icon atlas.
 * The box is the visible bar area; the art is drawn one transparent pixel beyond each
 * side, so resource packs may fill that ring. The filled part is clipped at the
 * progress position and never stretched. It draws no text itself.
 */
@ClientOnly
public class ProgressBar extends ScreenElement {
    public static final float HEIGHT = 8;
    public static final float MIN_WIDTH = 2;

    private static final int EMPTY_TEXTURE_X = 150, FILLED_TEXTURE_X = 170, TEXTURE_Y = 220;
    private static final int TEXTURE_WIDTH = 20, TEXTURE_HEIGHT = 10;
    private static final int BORDER = 2;

    private float progress;

    public ProgressBar() {
        super(false, false);
    }

    public void setProgress(float progress) { this.progress = progress; }

    @Override
    protected void onRender(ScreenRenderingContext ctx) {
        super.onRender(ctx);
        ScreenElementBox box = getBox();
        float left = box.getLeft() - 1;
        float right = box.getRight() + 1;
        float top = box.getTop() + (box.getHeight() - TEXTURE_HEIGHT) / 2F;
        float bottom = top + TEXTURE_HEIGHT;
        float z = ctx.getZ();
        ctx.renderHorizontalSlice(Textures.ICONS, EMPTY_TEXTURE_X, TEXTURE_Y,
                EMPTY_TEXTURE_X + TEXTURE_WIDTH, TEXTURE_Y + TEXTURE_HEIGHT,
                BORDER, BORDER, z, left, top, right, bottom);
        if (progress <= 0) { return; }
        float clipRight = progress >= 1 ? right : box.getLeft() + progress * box.getWidth();
        ctx.renderHorizontalSlice(Textures.ICONS, FILLED_TEXTURE_X, TEXTURE_Y,
                FILLED_TEXTURE_X + TEXTURE_WIDTH, TEXTURE_Y + TEXTURE_HEIGHT,
                BORDER, BORDER, z, left, top, right, bottom, clipRight);
    }
}
