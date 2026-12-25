package io.github.xienaoban.biologydictionary;

import io.github.xienaoban.biologydictionary.api.plugin.BiologyDictionaryPlugin;
import io.github.xienaoban.biologydictionary.api.plugin.BiologySkillsPlugin;
import io.github.xienaoban.biologydictionary.core.skill.BiologySkills;
import io.github.xienaoban.biologydictionary.core.skill.GeneralSkill;
import io.github.xienaoban.biologydictionary.core.skill.SkillCost;
import io.github.xienaoban.biologydictionary.platform.util.IdentifierUtils;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Asserts that the {@link TestPlugin} (discovered via the entrypoint) was dispatched and its marker
 * skill landed in the skill registry.
 */
public final class PluginLookupTest {
    public void testPluginSkillRegistered(GameTestHelper helper) {
        ResourceLocation skillId;
        try {
            skillId = BiologySkills.getSkillId(TestPlugin.MarkerSkill.class);
        } catch (Throwable e) {
            helper.fail("Plugin marker skill not registered (discovery/dispatch failed): " + e);
            return;
        }
        if (skillId.equals(TestPlugin.MARKER_SKILL_ID)) {
            helper.succeed();
        } else {
            helper.fail("Marker skill id mismatch: expected " + TestPlugin.MARKER_SKILL_ID + ", got " + skillId);
        }
    }

    /**
     * Test-only plugin discovered via the {@code "biologydictionary"} entrypoint (declared in the
     * unit-test mod's fabric.mod.json). Registers a marker skill so a game test can assert that
     * third-party plugin discovery, dispatch, and registration actually work end-to-end.
     */
    @BiologyDictionaryPlugin
    public static final class TestPlugin implements BiologySkillsPlugin {
        public static final ResourceLocation MARKER_SKILL_ID =
                IdentifierUtils.create("biologydictionary-unit-test", "marker_skill");

        @Override
        public void registerBiologySkills(BiologySkillsPlugin.Registrar registrar) {
            registrar.register(MarkerSkill.META);
        }

        public record MarkerSkill() implements GeneralSkill {
            public static final GeneralSkill.Meta<MarkerSkill> META = new GeneralSkill.Meta<>() {
                @Override
                public Class<MarkerSkill> getSkillClass() {
                    return MarkerSkill.class;
                }

                @Override
                public ResourceLocation getId() {
                    return MARKER_SKILL_ID;
                }

                @Override
                public MarkerSkill create(FriendlyByteBuf buf) {
                    return new MarkerSkill();
                }

                @Override
                public SkillCost getDefaultCost() {
                    return SkillCost.empty();
                }
            };

            @Override
            public void write(FriendlyByteBuf buf) {}

            @Override
            public void serverDo(GeneralSkill.ServerContext ctx) {}
        }
    }
}
