package io.github.xienaoban.biologydictionary.platform.util;

import io.github.xienaoban.biologydictionary.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Function;

public final class TextUtils {
    public static MutableComponent empty() {
        return Component.empty();
    }

    public static MutableComponent space() {
        return literal(" ");
    }

    public static MutableComponent comma() {
        return translate(Lang.TEXT_COMMA);
    }

    public static MutableComponent newline() {
        return literal("\n");
    }

    public static MutableComponent literal(String text) {
        return Component.literal(text);
    }

    public static MutableComponent translate(String key) {
        return Component.translatable(key);
    }

    public static MutableComponent translate(String key, Object... args) {
        return Component.translatable(key, args);
    }

    public static boolean hasTranslation(String key) {
        return Language.getInstance().has(key);
    }

    @SafeVarargs
    public static <T extends Component> MutableComponent concat(T... texts) {
        return concat(Arrays.asList(texts), empty());
    }

    public static <T extends Component> MutableComponent concat(Collection<? extends T> collection) {
        return concat(collection, empty());
    }

    public static <T extends Component> MutableComponent concat(Collection<? extends T> collection, Component separator) {
        return concat(collection, separator, Function.identity());
    }

    public static <T extends Component> MutableComponent concat(Collection<? extends T> collection, Component separator, Function<T, Component> function) {
        return ComponentUtils.formatList(collection, separator, function);
    }

    public static MutableComponent withClickRunCommand(Component component, String command) {
        return component.copy().withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    public static MutableComponent withClickSuggestCommand(Component component, String command) {
        return component.copy().withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command)));
    }

    public static MutableComponent withClickOpenUrl(Component component, String url) {
        return component.copy().withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)));
    }

    public static MutableComponent withHoverShowText(Component component, Component text) {
        return component.copy().withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, text)));
    }

    /**
     * Fallback text is a 1.19.3+ feature: {@code TranslatableContents} only gained the
     * {@code (key, fallback, args)} shape there, so on 1.19.2 the server cannot ship a
     * ready-made sentence to clients missing this mod's language file. Translation stays
     * client-side instead, which already falls back to en_us when the player's language
     * has no such key.
     *
     * <p>Kept as pass-throughs with the same signatures as the other versions so that every
     * call site and {@link FallbackCache} read identically across versions.
     */
    public static MutableComponent withFallbacks(Component input) {
        return input.copy();
    }

    public static MutableComponent withFallbacks(Component input, String language) {
        return input.copy();
    }

    public static MutableComponent withFallbacks(Component input, ServerPlayer player) {
        return input.copy();
    }

    public static MutableComponent modLog(Component message) {
        return concat(translate(Lang.TEXT_INFO_FROM_THIS_MOD).withStyle(ChatFormatting.DARK_GREEN), message);
    }

    /**
     * Per-player view of one server-built message. Nothing is per-language on 1.19.2,
     * so the cache holds a single component; the shape matches the other versions.
     */
    public static final class FallbackCache {
        private final Component source;

        public FallbackCache(Component source) {
            this.source = source;
        }

        public Component get(String language) {
            return withFallbacks(source);
        }

        public Component get(ServerPlayer player) {
            return withFallbacks(source);
        }
    }
}
