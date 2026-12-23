package io.github.xienaoban.biologydictionary.gui.component.entitylist;

import io.github.xienaoban.biologydictionary.gui.component.Page;
import io.github.xienaoban.biologydictionary.gui.component.ProgressBar;
import io.github.xienaoban.biologydictionary.gui.component.Widget;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.screen.util.ScreenElementBox;

/**
 * The small decorative bar at the bottom of the right page of an entity list.
 */
@ClientOnly
public final class DecorativeBarWidget extends Widget {
    private static final int BAR_WIDTH = 4;

    private final ProgressBar bar;

    public DecorativeBarWidget(boolean filled) {
        super(1, Page.COLUMNS);
        bar = new ProgressBar();
        bar.getBox().setSize(BAR_WIDTH, ProgressBar.HEIGHT);
        bar.setProgress(filled ? 1F : 0F);
        bar.setParent(this);
        setHoverable(false);
        setSelectable(false);
    }

    @Override
    protected void onResize(int width, int height) {
        super.onResize(width, height);
        ScreenElementBox box = getBox();
        bar.getBox().setPosition(box.getLeft() + (box.getWidth() - BAR_WIDTH) / 2F,
                box.getTop() + (box.getHeight() - ProgressBar.HEIGHT) / 2F);
    }
}
