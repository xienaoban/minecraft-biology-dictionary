package io.github.xienaoban.biologydictionary.platform.gui.screen.util;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import io.github.xienaoban.biologydictionary.BiologyDictionaryClient;
import io.github.xienaoban.biologydictionary.gui.component.Widget;
import io.github.xienaoban.biologydictionary.gui.util.Textures;
import io.github.xienaoban.biologydictionary.mixin.rendering.ScreenIMixin;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.gui.TextureInfo;
import io.github.xienaoban.biologydictionary.platform.gui.screen.CommonScreen;
import io.github.xienaoban.biologydictionary.platform.gui.screen.ElementScreen;
import io.github.xienaoban.biologydictionary.platform.util.ClientUtils;
import io.github.xienaoban.biologydictionary.platform.util.TextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * The single rendering entry point of every Biology Dictionary screen.
 *
 * <p>1.19.2 has no {@code GuiGraphics}, so everything this class drew through it
 * ({@code pose}, {@code bufferSource}, {@code blit}, {@code renderFakeItem}, ...) is
 * reimplemented here directly on top of {@link PoseStack} and the immediate-mode
 * {@link Tesselator} pipeline that {@code GuiGraphics} wrapped.</p>
 */
@ClientOnly
public final class ScreenRenderingContext {
    private static final ResourceLocation BUTTON = new ResourceLocation("textures/gui/widgets.png");
    private static final int BOOK_TOOLTIP_PADDING = 13;
    private static final int BOOK_TOOLTIP_TEXTURE_SIZE = 100;
    private static final int TOOLTIP_Z = 400;

    /** Shared batch target for the text and entity passes; flushed after every primitive. */
    private static final MultiBufferSource.BufferSource BUFFER_SOURCE =
            MultiBufferSource.immediate(new BufferBuilder(1536));

    private final Minecraft client;
    private final Screen screen;
    private PoseStack pose;
    private Font font;
    private float z;
    private float screenScale, reciprocalScreenScale;
    private int rawScreenWidth, rawScreenHeight;
    private int screenWidth, screenHeight;      // scaled
    private float rawMouseX, rawMouseY;
    private float mouseX, mouseY;   // scaled
    private float tickDelta;

    public ScreenRenderingContext() {
        this(null, null);
    }

    public ScreenRenderingContext(Screen screen) {
        this(screen, null);
    }

    public ScreenRenderingContext(PoseStack pose) {
        this(null, pose);
    }

    private ScreenRenderingContext(Screen screen, PoseStack pose) {
        this.client = Objects.requireNonNull(ClientUtils.getClient());
        this.screen = screen;
        this.pose = pose;
        int w = client.getWindow().getGuiScaledWidth();
        int h = client.getWindow().getGuiScaledHeight();
        Font f = screen == null ? client.font : ((ScreenIMixin) screen).biologydictionary$getFont();
        update(w, h, f, 0F, 1F);
    }

    /**
     * Used in init().
     */
    public void update(int width, int height, Font font, float z, float screenScale) {
        this.screenScale = screenScale;
        this.reciprocalScreenScale = 1F / screenScale;
        this.font = font;
        this.z = z;

        this.rawScreenWidth = width;
        this.rawScreenHeight = height;
        this.screenWidth = calcScaledValue(rawScreenWidth);
        this.screenHeight = calcScaledValue(rawScreenHeight);
    }

    /**
     * Used in render().
     * We don't use the mouseX and mouseY parameters because they are int.
     *
     * @see net.minecraft.client.renderer.GameRenderer#render(float, long, boolean)
     *
     * @param mouseX not used
     * @param mouseY not used
     */
    public void update(PoseStack pose, int mouseX, int mouseY, float tickDelta) {
        this.pose = pose;
        this.tickDelta = tickDelta;

        this.rawMouseX = (float) client.mouseHandler.xpos() * (float) client.getWindow().getGuiScaledWidth() / (float) client.getWindow().getScreenWidth();
        this.rawMouseY = (float) client.mouseHandler.ypos() * (float) client.getWindow().getGuiScaledHeight() / (float) client.getWindow().getScreenHeight();
        assert mouseX == (int) this.rawMouseX && mouseY == (int) this.rawMouseY;
        this.mouseX = calcScaledValue(this.rawMouseX);
        this.mouseY = calcScaledValue(this.rawMouseY);
    }

    public Minecraft getClient()            { return client; }
    public Screen getScreen()               { return screen; }
    public int getRawScreenWidth()          { return rawScreenWidth; }
    public int getRawScreenHeight()         { return rawScreenHeight; }
    public int getScreenWidth()             { return screenWidth; }
    public int getScreenHeight()            { return screenHeight; }
    public float getRawMouseX()             { return rawMouseX; }
    public float getRawMouseY()             { return rawMouseY; }
    public float getMouseX()                { return mouseX; }
    public float getMouseY()                { return mouseY; }
    public float getScreenScale()           { return screenScale; }
    public float getReciprocalScreenScale() { return reciprocalScreenScale; }
    public float getTickDelta()             { return tickDelta; }
    public Font getFont()                   { return font; }
    public float getZ()                     { return z; }

    public CommonScreen getCommonScreen()   { return (CommonScreen) screen; }
    public ElementScreen getElementScreen() { return (ElementScreen) screen; }

    public PoseStack getPose() {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return BUFFER_SOURCE;
    }

    public int calcScaledValue(int value) {
        return Mth.ceil(value * reciprocalScreenScale);
    }

    public float calcScaledValue(float value) {
        return value * reciprocalScreenScale;
    }

    public ScaleRAII scaleOnce(float size) {
        if (size == 1) { return ScaleRAII.DO_NOTHING; }
        return new ScaleRAII(this, size);
    }

    public ScaleRAII scaleOnce(float size, float z) {
        if (size == 1 && z == 0) { return ScaleRAII.DO_NOTHING; }
        return new ScaleRAII(this, size, z);
    }

    public ScaleRAII scaleToOriginalOnce() {
        return scaleOnce(reciprocalScreenScale);
    }

    //=======================================================================================
    // Rendering texts.
    //=======================================================================================

    public int calcTextWidth(Component component) {
        return getFont().width(component);
    }

    public int calcTextWidth(FormattedCharSequence text) {
        return getFont().width(text);
    }

    /**
     * Render text with float precision.
     *
     * @see net.minecraft.client.gui.Font#draw(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.util.FormattedCharSequence, float, float, int)
     */
    public void renderText(FormattedCharSequence text, int color, float z, float x, float y) {
        Font font = getFont();
        PoseStack pose = getPose();
        pose.pushPose();
        pose.translate(0, 0, z);
        font.draw(pose, text, x, y, color);
        pose.popPose();
    }

    public void renderText(FormattedCharSequence text, int color, float size, float z, float x, float y) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            renderText(text, color, z, x / size, y / size);
        }
    }

    public void renderText(Component component, int color, float z, float x, float y) {
        renderText(component.getVisualOrderText(), color, z, x, y);
    }

    public void renderText(Component component, int color, float size, float z, float x, float y) {
        renderText(component.getVisualOrderText(), color, size, z, x, y);
    }

    public void renderCenteredText(Component component, int color, float z, float x, float y) {
        renderText(component, color, z, x - calcTextWidth(component) / 2.0F, y);
    }

    public void renderCenteredText(Component component, int color, float size, float z, float x, float y) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            renderCenteredText(component, color, z, x / size, y / size);
        }
    }

    public void renderRightAlignedText(Component component, int color, float z, float x, float y) {
        renderText(component, color, z, x - calcTextWidth(component), y);
    }

    public void renderRightAlignedText(Component component, int color, float size, float z, float x, float y) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            renderRightAlignedText(component, color, z, x / size, y / size);
        }
    }

    //=======================================================================================
    // Rendering geometries.
    //=======================================================================================

    public void renderHorizontalLine(int color, float width, float z, float y, float left, float right) {
        renderRectangle(color, z, left, y - width / 2.0F, right, y + width / 2.0F);
    }

    public void renderVerticalLine(int color, float width, float z, float x, float top, float bottom) {
        renderRectangle(color, z, x - width / 2.0F, top, x + width / 2.0F, bottom);
    }

    /**
     * Another choice is:
     * {@snippet :
     *     renderHorizontalLine(color, width, z, top, left, right);
     *     renderHorizontalLine(color, width, z, bottom - width, left, right);
     *     renderVerticalLine(color, width, z, left, top, bottom);
     *     renderVerticalLine(color, width, z, right - width, top, bottom);
     * }
     */
    public void renderRectangle(int color, float width, float z, float left, float top, float right, float bottom) {
         renderRectangle(color, z, left, top, right, top + width);
         renderRectangle(color, z, left, bottom - width, right, bottom);
         renderRectangle(color, z, left, top + width, left + width, bottom - width);
         renderRectangle(color, z, right - width, top + width, right, bottom - width);
    }

    /**
     * Render a filled rectangle with float precision.
     *
     * @see net.minecraft.client.gui.GuiComponent#fill(com.mojang.blaze3d.vertex.PoseStack, int, int, int, int, int)
     */
    public void renderRectangle(int color, float z, float left, float top, float right, float bottom) {
        Matrix4f matrix4f = getPose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(matrix4f, left, top, z).color(color).endVertex();
        bufferBuilder.vertex(matrix4f, left, bottom, z).color(color).endVertex();
        bufferBuilder.vertex(matrix4f, right, bottom, z).color(color).endVertex();
        bufferBuilder.vertex(matrix4f, right, top, z).color(color).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    public void renderButtonBackground(boolean highlighted, float left, float top, float width, float height) {
        // Match the raw GUI coordinates used by vanilla input widgets.
        int x = Math.round(left * screenScale);
        int y = Math.round(top * screenScale);
        int right = Math.round((left + width) * screenScale);
        int bottom = Math.round((top + height) * screenScale);
        try (ScaleRAII ignored = scaleToOriginalOnce()) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            blitNineSliced(BUTTON, x, y, right - x, bottom - y,
                    20, 4, 200, 20, 0, highlighted ? 86 : 66);
        }
    }

    public void renderTexture(TextureInfo texture, float left, float top) {
        renderTexture(texture, left, top, texture.width(), texture.height());
    }

    public void renderTexture(TextureInfo texture, float left, float top, float width, float height) {
        renderTexture(texture, 0.0F, 0.0F, texture.width(), texture.height(),
                getZ(), left, top, left + width, top + height);
    }

    public void renderTexture(TextureInfo texture, float left, float top, float u0, float v0, float u1, float v1) {
        renderTexture(texture, u0, v0, u1, v1,
                getZ(), left, top, left + u1 - u0, top + v1 - v0);
    }

    public void renderTexture(TextureInfo texture,
                              float textureLeft, float textureTop,
                              float z, float left, float top, float width, float height) {
        renderTexture(texture,
                textureLeft, textureTop, textureLeft + width, textureTop + height,
                z, left, top, left + width,  top + height);
    }

    /**
     * Render a textured rectangle with float precision.
     *
     * @see net.minecraft.client.gui.GuiComponent#innerBlit(com.mojang.blaze3d.vertex.PoseStack, int, int, int, int, int, int, int, float, float, int, int)
     */
    public void renderTexture(TextureInfo texture,
                              float textureLeft, float textureTop, float textureRight, float textureBottom,
                              float z, float left, float top, float right, float bottom) {
        // Calculate UV coordinates
        float u0 = textureLeft / texture.width();
        float v0 = textureTop / texture.height();
        float u1 = textureRight / texture.width();
        float v1 = textureBottom / texture.height();

        // Set texture and shader
        bindTexture(texture.location());

        // Build vertices using Tesselator (same as innerBlit)
        Matrix4f matrix4f = getPose().last().pose();
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(matrix4f, left, top, z).uv(u0, v0).endVertex();
        bufferBuilder.vertex(matrix4f, left, bottom, z).uv(u0, v1).endVertex();
        bufferBuilder.vertex(matrix4f, right, bottom, z).uv(u1, v1).endVertex();
        bufferBuilder.vertex(matrix4f, right, top, z).uv(u1, v0).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
    }

    //=======================================================================================
    // Rendering items and sprites.
    //=======================================================================================

    public void renderItem(ItemStack itemStack, float left, float top) {
        // 1.19.2's ItemRenderer takes no PoseStack: it draws at absolute GUI coordinates through
        // the model view matrix, so the current GUI pose has to be folded into it by hand.
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.mulPoseMatrix(getPose().last().pose());
        RenderSystem.applyModelViewMatrix();
        try {
            getClient().getItemRenderer().renderGuiItem(itemStack, (int) left, (int) top);
        } finally {
            modelView.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    public void renderItem(ItemStack itemStack, float size, float left, float top) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            renderItem(itemStack, left / size, top / size);
        }
    }

    /**
     * @see net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen#renderIcons(com.mojang.blaze3d.vertex.PoseStack, int, int, java.lang.Iterable, boolean)
     */
    public void renderEffect(Holder<MobEffect> effect, float left, float top) {
        TextureAtlasSprite sprite = getClient().getMobEffectTextures().get(effect.value());
        bindTexture(sprite.atlas().location());
        GuiComponent.blit(getPose(), (int) left, (int) top, 0, 18, 18, sprite);
    }

    public void renderEffect(Holder<MobEffect> effect, float size, float left, float top) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            renderEffect(effect, left / size, top / size);
        }
    }

    //=======================================================================================
    // Rendering tooltips.
    //=======================================================================================

    public void renderComponentTooltip(List<Component> texts, float leftX, float topY) {
        renderTooltipTexts(texts, 1F, leftX, topY);
    }

    public void renderComponentTooltip(List<Component> texts, float size, float leftX, float topY) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            renderTooltipTexts(texts, size, leftX, topY);
        }
    }

    public void renderComponentTooltipCentered(List<Component> texts, float midX, float topY) {
        int maxLength = texts.stream().mapToInt(this::calcTextWidth).max().orElse(20);
        renderComponentTooltip(texts, midX - (maxLength + 6) / 2F, topY);
    }

    public void renderComponentTooltipCentered(List<Component> texts, float size, float midX, float topY) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            int maxLength = texts.stream().mapToInt(this::calcTextWidth).max().orElse(20);
            renderTooltipTexts(texts, size, midX - (maxLength + 6) * size / 2F, topY);
        }
    }

    public void renderLinedTooltip(List<FormattedCharSequence> lines, float leftX, float topY) {
        renderTooltipLines(lines, 1F, leftX, topY);
    }

    public void renderLinedTooltip(List<FormattedCharSequence> lines, float size, float leftX, float topY) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            renderTooltipLines(lines, size, leftX, topY);
        }
    }

    public void renderLinedTooltipCentered(List<FormattedCharSequence> lines, float midX, float topY) {
        int maxLength = lines.stream().mapToInt(this::calcTextWidth).max().orElse(20);
        renderTooltipLines(lines, 1F, midX - (maxLength + 6) / 2F, topY);
    }

    public void renderLinedTooltipCentered(List<FormattedCharSequence> lines, float size, float midX, float topY) {
        try (ScaleRAII ignored = scaleOnce(size)) {
            int maxLength = lines.stream().mapToInt(this::calcTextWidth).max().orElse(20);
            renderTooltipLines(lines, size, midX - (maxLength + 6) * size / 2F, topY);
        }
    }

    private void renderTooltipTexts(List<Component> texts, float size, float x, float y) {
        Font font = getFont();
        List<FormattedCharSequence> list = texts.stream()
                .flatMap(c -> {
                    List<FormattedCharSequence> lines = font.split(c, Widget.TOOLTIP_WIDTH);
                    return lines.isEmpty() ? Stream.of(TextUtils.empty().getVisualOrderText()) : lines.stream();
                })
                .toList();
        renderTooltipLines(list, size, x, y);
    }

    /**
     * Similar to Screen#renderTooltip.
     * The only difference is that we give the argument {@code size}
     * to calculate the real gui width and gui height.
     *
     * @see net.minecraft.client.gui.screens.Screen#renderTooltip(com.mojang.blaze3d.vertex.PoseStack, java.util.List, int, int)
     * @see net.minecraft.client.gui.screens.Screen#renderTooltipInternal(com.mojang.blaze3d.vertex.PoseStack, java.util.List, int, int)
     */
    private void renderTooltipLines(List<FormattedCharSequence> lines, float size, float x, float y) {
        Font font = getFont();
        List<ClientTooltipComponent> list = lines.stream()
                .map(ClientTooltipComponent::create)
                .toList();

        if (!list.isEmpty()) {
            int width = 0;
            int height = list.size() == 1 ? -2 : 0;

            for (ClientTooltipComponent clientTooltipComponent : list) {
                int m = clientTooltipComponent.getWidth(font);
                if (m > width) {
                    width = m;
                }
                height += clientTooltipComponent.getHeight();
            }

            int n = width;
            int o = height;
            int screenWidth = (int) (getScreenWidth() / size);
            int screenHeight = (int) (getScreenHeight() / size);
            // 1.19.2 has no ClientTooltipPositioner; inline DefaultTooltipPositioner's vertical
            // rule (place at y - 12, then push back inside the screen).
            int tooltipY = (int) (y / size + 16) - 12;
            int requiredHeight = o + 3;
            if (tooltipY + requiredHeight > screenHeight) {
                tooltipY = screenHeight - requiredHeight;
            }
            int p = clampTooltipTextPosition((int) (x / size), n, screenWidth);
            int q = clampTooltipTextPosition(tooltipY, o, screenHeight);
            getPose().pushPose();
            renderTooltipBackground(p, q, n, o, TOOLTIP_Z);
            getPose().translate(0.0F, 0.0F, TOOLTIP_Z);
            int s = q;

            for (int t = 0; t < list.size(); t++) {
                ClientTooltipComponent clientTooltipComponent2 = list.get(t);
                clientTooltipComponent2.renderText(font, p, s, getPose().last().pose(), bufferSource());
                s += clientTooltipComponent2.getHeight() + (t == 0 ? 2 : 0);
            }
            bufferSource().endBatch();

            s = q;

            for (int t = 0; t < list.size(); t++) {
                ClientTooltipComponent clientTooltipComponent2 = list.get(t);
                clientTooltipComponent2.renderImage(font, p, s, getPose(), getClient().getItemRenderer(), TOOLTIP_Z);
                s += clientTooltipComponent2.getHeight() + (t == 0 ? 2 : 0);
            }

            getPose().popPose();
        }
    }

    private int clampTooltipTextPosition(int position, int contentSize, int screenSize) {
        int min = 0;
        int max = screenSize - contentSize;
        if (max < min) {
            return min;
        }
        return Mth.clamp(position, min, max);
    }

    private void renderTooltipBackground(int x, int y, int width, int height, int z) {
        int left = x - BOOK_TOOLTIP_PADDING;
        int top = y - BOOK_TOOLTIP_PADDING;
        int fullWidth = width + BOOK_TOOLTIP_PADDING * 2;
        int fullHeight = height + BOOK_TOOLTIP_PADDING * 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        renderNineSlicedTooltipTexture(new TextureInfo(Textures.BOOK_TOOLTIP_BACKGROUND, BOOK_TOOLTIP_TEXTURE_SIZE, BOOK_TOOLTIP_TEXTURE_SIZE),
                9, false, z, left, top, fullWidth, fullHeight);
        renderNineSlicedTooltipTexture(new TextureInfo(Textures.BOOK_TOOLTIP_FRAME, BOOK_TOOLTIP_TEXTURE_SIZE, BOOK_TOOLTIP_TEXTURE_SIZE),
                10, true, z, left, top, fullWidth, fullHeight);
        RenderSystem.defaultBlendFunc();
    }

    private void renderNineSlicedTooltipTexture(TextureInfo texture, int border, boolean stretchInner,
                                                float z, int left, int top, int width, int height) {
        int right = left + width;
        int bottom = top + height;
        int textureRight = BOOK_TOOLTIP_TEXTURE_SIZE;
        int textureBottom = BOOK_TOOLTIP_TEXTURE_SIZE;
        int innerTextureSize = BOOK_TOOLTIP_TEXTURE_SIZE - border * 2;

        renderTexture(texture, 0, 0, border, border, z, left, top, left + border, top + border);
        renderTexture(texture, textureRight - border, 0, textureRight, border, z, right - border, top, right, top + border);
        renderTexture(texture, 0, textureBottom - border, border, textureBottom, z, left, bottom - border, left + border, bottom);
        renderTexture(texture, textureRight - border, textureBottom - border, textureRight, textureBottom, z, right - border, bottom - border, right, bottom);

        renderTooltipTextureSlice(texture, border, 0, textureRight - border, border, z,
                left + border, top, right - border, top + border, !stretchInner, false);
        renderTooltipTextureSlice(texture, border, textureBottom - border, textureRight - border, textureBottom, z,
                left + border, bottom - border, right - border, bottom, !stretchInner, false);
        renderTooltipTextureSlice(texture, 0, border, border, textureBottom - border, z,
                left, top + border, left + border, bottom - border, false, !stretchInner);
        renderTooltipTextureSlice(texture, textureRight - border, border, textureRight, textureBottom - border, z,
                right - border, top + border, right, bottom - border, false, !stretchInner);
        renderTooltipTextureSlice(texture, border, border, border + innerTextureSize, border + innerTextureSize, z,
                left + border, top + border, right - border, bottom - border, !stretchInner, !stretchInner);
    }

    private void renderTooltipTextureSlice(TextureInfo texture,
                                           int textureLeft, int textureTop, int textureRight, int textureBottom,
                                           float z, int left, int top, int right, int bottom,
                                           boolean tileX, boolean tileY) {
        int sourceWidth = textureRight - textureLeft;
        int sourceHeight = textureBottom - textureTop;
        if (sourceWidth <= 0 || sourceHeight <= 0 || right <= left || bottom <= top) {
            return;
        }
        if (!tileX && !tileY) {
            renderTexture(texture, textureLeft, textureTop, textureRight, textureBottom, z, left, top, right, bottom);
            return;
        }

        int yStep = tileY ? sourceHeight : bottom - top;
        int xStep = tileX ? sourceWidth : right - left;
        for (int y = top; y < bottom; y += yStep) {
            int targetBottom = tileY ? Math.min(y + sourceHeight, bottom) : bottom;
            int sourceBottom = tileY ? textureTop + (targetBottom - y) : textureBottom;
            for (int x = left; x < right; x += xStep) {
                int targetRight = tileX ? Math.min(x + sourceWidth, right) : right;
                int sourceRight = tileX ? textureLeft + (targetRight - x) : textureRight;
                renderTexture(texture, textureLeft, textureTop, sourceRight, sourceBottom,
                        z, x, y, targetRight, targetBottom);
            }
        }
    }

    //=======================================================================================
    // Rendering entities.
    //=======================================================================================

    public void renderEntityBottomed(Entity entity, float left, float top, float right, float bottom,
                                     float rotateX, float rotateY, float forceScale) {
        renderEntity(entity, left, top, right, bottom, rotateX, rotateY, forceScale, 1F);
    }

    public void renderEntityCentered(Entity entity, float left, float top, float right, float bottom,
                                     float rotateX, float rotateY) {
        renderEntity(entity, left, top, right, bottom, rotateX, rotateY, -1, 1.9F);
    }

    public void renderEntityCentered(Entity entity, float left, float top, float right, float bottom,
                                     float rotateX, float rotateY, float forceScale) {
        renderEntity(entity, left, top, right, bottom, rotateX, rotateY, forceScale, 1.9F);
    }

    public void renderEntityCentered(Entity entity, float left, float top, float right, float bottom,
                                     float rotateX, float rotateY, int silhouetteColor) {
        renderEntity(entity, left, top, right, bottom, rotateX, rotateY, -1, 1.9F, silhouetteColor);
    }

    public void renderEntityCentered(Entity entity, float left, float top, float right, float bottom,
                                     float rotateX, float rotateY, float forceScale, int silhouetteColor) {
        renderEntity(entity, left, top, right, bottom, rotateX, rotateY, forceScale, 1.9F, silhouetteColor);
    }

    private void renderEntity(Entity entity, float left, float top, float right, float bottom,
                              float rotateX, float rotateY, float forceScale, float internalOffset) {
        renderEntity(entity, left, top, right, bottom, rotateX, rotateY, forceScale, internalOffset, 0);
    }

    /**
     * @see net.minecraft.client.gui.screens.inventory.InventoryScreen#renderEntityInInventory(int, int, int, float, float, net.minecraft.world.entity.LivingEntity)
     */
    @SuppressWarnings("deprecation")  // RenderSystem#runAsFancy is what vanilla 1.19.2 itself uses here.
    private void renderEntity(Entity entity, float left, float top, float right, float bottom,
                              float rotateX, float rotateY, float forceScale, float internalOffset, int silhouetteColor) {
        final float width = right - left;
        final float height = bottom - top;
        final float entityWidth = entity.getBbWidth();
        final float entityHeight = entity.getBbHeight();

        // This function does not compatible with guiGraphics.pose().scale(size, size).
        GuiComponent.enableScissor((int) (left * screenScale), (int) (top * screenScale), (int) (right * screenScale), (int) (bottom * screenScale));

        final float scale;
        if (forceScale < 0) {
            float vw;
            if (entityWidth > 1.8F) {
                vw = entityWidth / 1.4F;
            } else {
                vw = (float) Math.log(1.1F + entityWidth);
            }
            float vh;
            if (entityHeight > 2.2F) {
                vh = entityHeight / 1.8F;
            } else {
                vh = (float) Math.log(1.1F + entityHeight);
            }
            scale = Math.min(width / vw, height / vh) / 2.2F;
        } else {
            scale = Math.min(width / entityWidth, height / entityHeight) / 1.5F * forceScale;
        }

        float posX = (left + right) / 2.0F;
        float posY = (top + bottom) / 2.0F;

        float sc = 1F;
        float finalScale = scale / sc;

        final float degreesToRadians = (float) (Math.PI / 180F);
        Quaternion quaternion = Vector3f.XP.rotation(-rotateY * 20F * degreesToRadians);
        quaternion.mul(Vector3f.YP.rotation(rotateX * 20F * degreesToRadians));
        quaternion.mul(Vector3f.ZP.rotation((float) Math.PI));

        Vector3f vector3f = new Vector3f(0F, entity.getBbHeight() / internalOffset + 0.0625F * sc, 0F);

        PoseStack poseStack = getPose();
        poseStack.pushPose();
        poseStack.translate(posX, posY, 50F);
        poseStack.scale(finalScale, finalScale, finalScale);
        poseStack.translate(vector3f.x(), vector3f.y(), vector3f.z());
        poseStack.mulPose(quaternion);

        Lighting.setupForFlatItems();
        Vector3f light0 = new Vector3f(-1.5F, -2.0F, -2F);
        Vector3f light1 = new Vector3f(-1.5F, -2.0F, 2F);
        light0.normalize();
        light1.normalize();
        RenderSystem.setShaderLights(light0, light1);
        EntityRenderDispatcher entityRenderDispatcher = getClient().getEntityRenderDispatcher();

        float prevYRot = entity.getYRot();
        float prevXRot = entity.getXRot();
        float prevYBodyRot = 0, prevYBodyRotO = 0, prevYHeadRot = 0, prevYHeadRotO = 0;
        if (entity instanceof LivingEntity living) {
            prevYBodyRot = living.yBodyRot;
            prevYBodyRotO = living.yBodyRotO;
            prevYHeadRot = living.yHeadRot;
            prevYHeadRotO = living.yHeadRotO;
            living.yBodyRot = 0F;
            living.yBodyRotO = 0F;
            living.yHeadRot = 0F;
            living.yHeadRotO = 0F;
        }
        entity.setYRot(0F);
        entity.setXRot(0F);

        entityRenderDispatcher.setRenderShadow(false);
        if (silhouetteColor == 0) {
            RenderSystem.runAsFancy(
                    () -> entityRenderDispatcher.render(entity, 0D, 0D, 0D, 0F, 1F, getPose(), bufferSource(), 15728880)
            );
        } else {
            SilhouetteMultiBufferSource silhouetteBuffer = new SilhouetteMultiBufferSource(silhouetteColor);
            try {
                RenderSystem.runAsFancy(
                        () -> entityRenderDispatcher.render(entity, 0D, 0D, 0D, 0F, 1F, getPose(), silhouetteBuffer, 15728880)
                );
                bufferSource().endBatch();
            } finally {
                silhouetteBuffer.end();
            }
        }
        bufferSource().endBatch();
        entityRenderDispatcher.setRenderShadow(true);

        entity.setYRot(prevYRot);
        entity.setXRot(prevXRot);
        if (entity instanceof LivingEntity living) {
            living.yBodyRot = prevYBodyRot;
            living.yBodyRotO = prevYBodyRotO;
            living.yHeadRot = prevYHeadRot;
            living.yHeadRotO = prevYHeadRotO;
        }
        poseStack.popPose();
        Lighting.setupFor3DItems();

        GuiComponent.disableScissor();

        if (BiologyDictionaryClient.isDebugMode() && width > 0 && height > 0) {
            final int color = 0xFFAAAAAA;
            renderRectangle(color, 0.6F, getZ(), left, top, right, bottom);
        }
    }

    public void renderPlayerFace(AbstractClientPlayer player, float left, float top) {
        renderPlayerFace(player, left, top, 8F);
    }

    /**
     * @see net.minecraft.client.gui.components.PlayerTabOverlay#render(com.mojang.blaze3d.vertex.PoseStack, int, net.minecraft.world.scores.Scoreboard, net.minecraft.world.scores.Objective)
     */
    public void renderPlayerFace(AbstractClientPlayer player, float left, float top, float size) {
        bindTexture(player.getSkinTextureLocation());
        PlayerFaceRenderer.draw(getPose(), (int) left, (int) top, (int) size, /* show hat */ true, /* upsideDown */ false);
    }

    //=======================================================================================
    // Raw blit helpers. 1.19.2 has none of the GuiGraphics blit / blitNineSliced family.
    //=======================================================================================

    private void bindTexture(ResourceLocation texture) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private void blit(ResourceLocation texture, int left, int top, int u, int v, int width, int height) {
        blit(texture, left, top, u, v, width, height, 256, 256);
    }

    private void blit(ResourceLocation texture, int left, int top, int u, int v,
                      int width, int height, int textureWidth, int textureHeight) {
        blit(texture, left, top, u, v, width, height, width, height, textureWidth, textureHeight);
    }

    /**
     * @see net.minecraft.client.gui.GuiComponent#blit(com.mojang.blaze3d.vertex.PoseStack, int, int, int, int, float, float, int, int, int, int)
     */
    private void blit(ResourceLocation texture, int left, int top, int u, int v,
                      int width, int height, int sourceWidth, int sourceHeight,
                      int textureWidth, int textureHeight) {
        bindTexture(texture);
        GuiComponent.blit(getPose(), left, top, width, height, u, v, sourceWidth, sourceHeight, textureWidth, textureHeight);
    }

    /**
     * @see net.minecraft.client.gui.GuiGraphics#blitNineSliced(net.minecraft.resources.ResourceLocation, int, int, int, int, int, int, int, int, int, int, int, int)
     */
    private void blitNineSliced(ResourceLocation texture, int x, int y, int width, int height,
                                int leftSlice, int topSlice, int textureWidth, int textureHeight,
                                int uOffset, int vOffset) {
        int sliceX = Math.min(leftSlice, width / 2);
        int sliceY = Math.min(topSlice, height / 2);
        if (width == textureWidth && height == textureHeight) {
            blit(texture, x, y, uOffset, vOffset, width, height);
        } else if (height == textureHeight) {
            blit(texture, x, y, uOffset, vOffset, sliceX, height);
            blitRepeating(texture, x + sliceX, y, width - sliceX * 2, height,
                    uOffset + sliceX, vOffset, textureWidth - sliceX * 2, textureHeight);
            blit(texture, x + width - sliceX, y, uOffset + textureWidth - sliceX, vOffset, sliceX, height);
        } else if (width == textureWidth) {
            blit(texture, x, y, uOffset, vOffset, width, sliceY);
            blitRepeating(texture, x, y + sliceY, width, height - sliceY * 2,
                    uOffset, vOffset + sliceY, textureWidth, textureHeight - sliceY * 2);
            blit(texture, x, y + height - sliceY, uOffset, vOffset + textureHeight - sliceY, width, sliceY);
        } else {
            blit(texture, x, y, uOffset, vOffset, sliceX, sliceY);
            blitRepeating(texture, x + sliceX, y, width - sliceX * 2, sliceY,
                    uOffset + sliceX, vOffset, textureWidth - sliceX * 2, sliceY);
            blit(texture, x + width - sliceX, y, uOffset + textureWidth - sliceX, vOffset, sliceX, sliceY);
            blit(texture, x, y + height - sliceY, uOffset, vOffset + textureHeight - sliceY, sliceX, sliceY);
            blitRepeating(texture, x + sliceX, y + height - sliceY, width - sliceX * 2, sliceY,
                    uOffset + sliceX, vOffset + textureHeight - sliceY, textureWidth - sliceX * 2, sliceY);
            blit(texture, x + width - sliceX, y + height - sliceY,
                    uOffset + textureWidth - sliceX, vOffset + textureHeight - sliceY, sliceX, sliceY);
            blitRepeating(texture, x, y + sliceY, sliceX, height - sliceY * 2,
                    uOffset, vOffset + sliceY, sliceX, textureHeight - sliceY * 2);
            blitRepeating(texture, x + sliceX, y + sliceY, width - sliceX * 2, height - sliceY * 2,
                    uOffset + sliceX, vOffset + sliceY, textureWidth - sliceX * 2, textureHeight - sliceY * 2);
            blitRepeating(texture, x + width - sliceX, y + sliceY, sliceX, height - sliceY * 2,
                    uOffset + textureWidth - sliceX, vOffset + sliceY, sliceX, textureHeight - sliceY * 2);
        }
    }

    /**
     * @see net.minecraft.client.gui.GuiGraphics#blitRepeating(net.minecraft.resources.ResourceLocation, int, int, int, int, int, int, int, int)
     */
    private void blitRepeating(ResourceLocation texture, int x, int y, int width, int height,
                               int u, int v, int sourceWidth, int sourceHeight) {
        int currentX = x;
        for (int sliceWidth : slices(width, sourceWidth)) {
            int sliceU = u + (sourceWidth - sliceWidth) / 2;
            int currentY = y;
            for (int sliceHeight : slices(height, sourceHeight)) {
                int sliceV = v + (sourceHeight - sliceHeight) / 2;
                blit(texture, currentX, currentY, sliceU, sliceV, sliceWidth, sliceHeight);
                currentY += sliceHeight;
            }
            currentX += sliceWidth;
        }
    }

    /**
     * Split {@code total} into the fewest nearly-equal parts that all fit in {@code maxPart}.
     */
    private static int[] slices(int total, int maxPart) {
        int count = Mth.positiveCeilDiv(total, maxPart);
        if (count <= 0) {
            return new int[0];
        }
        int[] parts = new int[count];
        int quotient = total / count;
        int mod = total % count;
        int remainder = 0;
        for (int i = 0; i < count; i++) {
            parts[i] = quotient;
            remainder += mod;
            if (remainder >= count) {
                remainder -= count;
                parts[i]++;
            }
        }
        return parts;
    }
}
