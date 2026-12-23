package io.github.xienaoban.biologydictionary.gui.component.property;

import io.github.xienaoban.biologydictionary.gui.component.Widget;
import io.github.xienaoban.biologydictionary.gui.util.Colors;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.TextureInfo;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElement;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElementBox;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenRenderingContext;
import net.minecraft.network.chat.Component;

@ClientOnly
public class EntityPropertyBar extends ScreenElement {
    private static final float BORDER = 6;

    private final TextureInfo texture;
    private final float textureLeft, textureTop;

    public EntityPropertyBar(TextureInfo texture, float textureLeft, float textureTop) {
        this.texture = texture;
        this.textureLeft = textureLeft;
        this.textureTop = textureTop;

        getBox().setSize(Widget.WIDGET_WIDTH * 2, Widget.WIDGET_HEIGHT - 2);
        setSelectable(false);
    }

    public TextureInfo getTexture() { return texture; }
    public float getTextureLeft() { return textureLeft; }
    public float getTextureTop() { return textureTop; }

    @Override
    protected void onResize(int width, int height) {
        super.onResize(width, height);
    }

    /**
     * leftPattern: 1px + 5px, midPattern: 8px * n, rightPattern: 5px + 1px
     */
    protected void renderFullBar(ScreenRenderingContext ctx) {
        ScreenElementBox box = getBox();
        ctx.renderHorizontalSlice(texture,
                textureLeft, textureTop,
                textureLeft + 2 * Widget.WIDGET_WIDTH, textureTop + Widget.WIDGET_HEIGHT,
                BORDER, BORDER,
                ctx.getZ(), box.getLeft() - 1, box.getTop() - 1, box.getRight() + 1, box.getBottom() + 1);
    }

    /**
     * leftPattern: 1px + 5px, midPattern: 8px * n, rightPattern: 5px + 1px
     */
    protected void renderProgressBar(ScreenRenderingContext ctx, float percent) {
        if (percent <= 0) { return; }
        if (percent > 1) { percent = 1; }
        ScreenElementBox box = getBox();
        float left = box.getLeft() - 1;
        float right = box.getRight() + 1;
        float clipRight = percent >= 1 ? right : box.getLeft() + percent * box.getWidth();
        ctx.renderHorizontalSlice(texture,
                textureLeft + 2 * Widget.WIDGET_WIDTH, textureTop,
                textureLeft + 4 * Widget.WIDGET_WIDTH, textureTop + Widget.WIDGET_HEIGHT,
                BORDER, BORDER,
                ctx.getZ(), left, box.getTop() - 1, right, box.getBottom() + 1, clipRight);
    }

    protected void renderInnerText(ScreenRenderingContext ctx, Component text) {
        renderInnerText(ctx, text, Colors.COMMON_LIGHT_TEXT);
    }

    protected void renderInnerText(ScreenRenderingContext ctx, Component text, int color) {
        ctx.renderText(text, color, 0.5F, ctx.getZ(), getBox().getLeft() + 3.0F, getBox().getTop() + 2F + TXT_TO);
    }
}
