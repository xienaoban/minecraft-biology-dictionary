package io.github.xienaoban.biologydictionary.core.skill;

import io.github.xienaoban.biologydictionary.BiologyDictionary;
import io.github.xienaoban.biologydictionary.BiologyDictionaryClient;
import io.github.xienaoban.biologydictionary.Lang;
import io.github.xienaoban.biologydictionary.core.session.WorldSession;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.util.IdentifierUtils;
import io.github.xienaoban.biologydictionary.platform.util.StringUtils;
import io.github.xienaoban.biologydictionary.platform.util.TextUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public interface EntityTargetedSkill<E extends Entity> {
    void write(FriendlyByteBuf buf);

    @ClientOnly
    default void clientAdditionalCheck(ClientContext<E> ctx) throws NoPermissionException {}

    default void serverAdditionalCheck(ServerContext<E> ctx) throws NoPermissionException {}

    void serverDo(ServerContext<E> ctx);

    /**
     * Get the real cost for this skill.
     * Returns the cost from server config, which includes all skills with their
     * configured or default costs.
     * <p>
     * Skills can override this method to perform additional cost calculations based on
     * the target entity.
     *
     * @param entity The target entity for this skill
     * @return The real cost for this skill
     */
    default SkillCost getRealCost(E entity) {
        return WorldSession.get().getSkillCostsCache().getSkillCost(this.getClass());
    }

    /**
     * Format the skill id followed by its real cost as tooltip lines.
     */
    @ClientOnly
    default List<Component> toTooltipText(E entity) {
        List<Component> res = new ArrayList<>();
        if (BiologyDictionaryClient.isDebugMode()) {
            res.add(TextUtils.translate(Lang.TEXT_SKILL_ID, BiologySkills.getSkillId(getClass()).toString()));
        }
        res.addAll(getRealCost(entity).toTooltipText());
        return res;
    }

    interface Meta<T extends EntityTargetedSkill<?>> {
        Class<T> getSkillClass();

        ResourceLocation getId();

        SkillCost getDefaultCost();

        T create(FriendlyByteBuf buf);
    }

    /**
     * The built-in {@link Meta} implementation. Only for skills of this mod: the id is generated in
     * this mod's namespace, so third-party skills must implement {@link Meta} themselves.
     */
    final class BuiltInMeta<T extends EntityTargetedSkill<?>> implements Meta<T> {
        private final Class<T> skillClass;
        private final ResourceLocation id;
        private final SkillCost defaultCost;
        private final Function<FriendlyByteBuf, T> creator;

        public BuiltInMeta(Class<T> skillClass, SkillCost defaultCost, Function<FriendlyByteBuf, T> creator) {
            if (!skillClass.getPackageName().startsWith(BiologyDictionary.class.getPackageName() + ".")) {
                throw new IllegalArgumentException("BuiltInMeta is reserved for built-in skills: " + skillClass.getName());
            }
            this.skillClass = skillClass;
            this.id = IdentifierUtils.bd(StringUtils.camelToSnake(skillClass.getSimpleName()));
            this.defaultCost = defaultCost;
            this.creator = creator;
        }

        @Override
        public Class<T> getSkillClass() {
            return skillClass;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public SkillCost getDefaultCost() {
            return defaultCost;
        }

        @Override
        public T create(FriendlyByteBuf buf) {
            return creator.apply(buf);
        }
    }

    @ClientOnly
    record ClientContext<E extends Entity>(LocalPlayer player, E entity) {}
    record ServerContext<E extends Entity>(MinecraftServer server, ServerPlayer player, E entity) {}
}
