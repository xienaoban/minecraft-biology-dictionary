package io.github.xienaoban.biologydictionary.gui.component.entitylist;

import io.github.xienaoban.biologydictionary.Lang;
import io.github.xienaoban.biologydictionary.gui.component.Page;
import io.github.xienaoban.biologydictionary.gui.component.ProgressBar;
import io.github.xienaoban.biologydictionary.gui.component.Widget;
import io.github.xienaoban.biologydictionary.gui.util.Colors;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElementBox;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenRenderingContext;
import io.github.xienaoban.biologydictionary.platform.util.TextUtils;
import net.minecraft.network.chat.Component;

/**
 * The discovery progress bar of an entity list, showing how many of the listed entity
 * types are discovered.
 */
@ClientOnly
public final class DiscoveryProgressWidget extends Widget {
    // The middle keeps its drawn width while the atlas tile got shorter, so the last tile is partial.
    private static final int BAR_MIDDLE = 72;
    private static final int BAR_WIDTH = BAR_MIDDLE + 2;

    private final DiscoveryProgressBar progressBar;

    public DiscoveryProgressWidget(int total, int discovered) {
        super(1, Page.COLUMNS);
        progressBar = new DiscoveryProgressBar(total, discovered);
        progressBar.setParent(this);
        setSelectable(false);
    }

    @Override
    protected void onResize(int width, int height) {
        super.onResize(width, height);
        ScreenElementBox box = getBox();
        progressBar.getBox().setPosition(box.getLeft() + (box.getWidth() - BAR_WIDTH) / 2F,
                box.getTop() + (box.getHeight() - ProgressBar.HEIGHT) / 2F);
    }

    @Override
    protected boolean onRenderHovered(ScreenRenderingContext ctx) {
        renderTooltipBelowCentered(ctx, TextUtils.translate(Lang.WIDGET_DISCOVERY_PROGRESS));
        return true;
    }

    /**
     * The bar draws the discovery count on top of its fill.
     */
    private static final class DiscoveryProgressBar extends ProgressBar {
        private final int total;
        private final int discovered;

        private DiscoveryProgressBar(int total, int discovered) {
            this.total = total;
            this.discovered = discovered;
            getBox().setSize(BAR_WIDTH, ProgressBar.HEIGHT);
            setProgress(total <= 0 ? 0F : (float) discovered / total);
        }

        @Override
        protected void onRender(ScreenRenderingContext ctx) {
            super.onRender(ctx);
            Component text = TextUtils.literal(discovered + "/" + total);
            int color = discovered * 2 < total ? Colors.COMMON_DARK_LIGHTER_TEXT : Colors.COMMON_LIGHT_TEXT;
            renderCenteredText(ctx, text, color, 0.5F);
        }
    }
}
