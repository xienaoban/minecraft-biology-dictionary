package io.github.xienaoban.biologydictionary.core.skill;

import io.github.xienaoban.biologydictionary.BiologyDictionaryClient;
import io.github.xienaoban.biologydictionary.Lang;
import io.github.xienaoban.biologydictionary.api.plugin.BiologySkillsPlugin;
import io.github.xienaoban.biologydictionary.core.skill.entity.*;
import io.github.xienaoban.biologydictionary.core.skill.general.GetSpawnEggSkill;
import io.github.xienaoban.biologydictionary.core.skill.general.HighlightEntitiesSkill;
import io.github.xienaoban.biologydictionary.net.ClientNetManager;
import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import io.github.xienaoban.biologydictionary.platform.PluginLookup;
import io.github.xienaoban.biologydictionary.platform.util.ClientUtils;
import io.github.xienaoban.biologydictionary.platform.util.EntityUtils;
import io.github.xienaoban.biologydictionary.platform.util.Misc;
import io.github.xienaoban.biologydictionary.platform.util.TextUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class BiologySkills {
    public static void registerBuiltIn(BiologySkillsPlugin.Registrar registrar) {
        registrar.register(HighlightEntitiesSkill.META);
        registrar.register(GetSpawnEggSkill.META);

        registrar.register(EntitySetVariantSkill.META);
        registrar.register(EntitySetInvulnerableSkill.META);
        registrar.register(EntitySetSoundSkill.META);
        registrar.register(EntitySetPortalCooldownSkill.META);
        registrar.register(MobSetNoAiSkill.META);
        registrar.register(MobForcePersistentSkill.META);
        registrar.register(LivingEntityStealInventorySkill.META);
        registrar.register(SheepForceEatGrassSkill.META);
        registrar.register(AgeableMobSetBreedingCooldownSkill.META);
        registrar.register(AgeableMobSetAgeLockedSkill.META);
        registrar.register(TadpoleSetAgeLockedSkill.META);
        registrar.register(BeeClearHiveSkill.META);
        registrar.register(EntityGiftPetSkill.META);
        registrar.register(VillagerForceRestockSkill.META);
        registrar.register(WanderingTraderRetainSkill.META);
    }

    private static final Map<String, GeneralSkill.Meta<?>> commonSkills = new LinkedHashMap<>();
    private static final Map<String, EntityTargetedSkill.Meta<?>> entityTargetedSkills = new LinkedHashMap<>();
    private static final Set<Identifier> skillIds = new HashSet<>();

    public static void init() {
        BiologySkillsPlugin.Registrar registrar = new BiologySkillsPlugin.Registrar() {
            @Override
            public void register(GeneralSkill.Meta<?> meta) {
                String key = key(meta.getSkillClass());
                if (commonSkills.containsKey(key)) {
                    throw new RuntimeException("Duplicate skill registered: " + key);
                }
                registerSkillId(meta.getId());
                commonSkills.put(key, meta);
            }

            @Override
            public void register(EntityTargetedSkill.Meta<?> meta) {
                String key = key(meta.getSkillClass());
                if (entityTargetedSkills.containsKey(key)) {
                    throw new RuntimeException("Duplicate skill registered: " + key);
                }
                registerSkillId(meta.getId());
                entityTargetedSkills.put(key, meta);
            }
        };

        registerBuiltIn(registrar);
        for (BiologySkillsPlugin plugin : PluginLookup.find(BiologySkillsPlugin.class)) {
            try {
                plugin.registerBiologySkills(registrar);
            } catch (RuntimeException e) {
                throw new IllegalStateException("Failed to register skills from plugin "
                        + plugin.getClass().getName(), e);
            }
        }
    }

    private static void registerSkillId(Identifier id) {
        if (!skillIds.add(id)) {
            throw new RuntimeException("Duplicate skill id: " + id);
        }
    }

    public static GeneralSkill.Meta<?> getCommonSkillMeta(String key) {
        GeneralSkill.Meta<?> res = commonSkills.get(key);
        if (res == null) { throw new RuntimeException("No such key: " + key); }
        return res;
    }

    public static EntityTargetedSkill.Meta<?> getEntityTargetedSkillMeta(String key) {
        EntityTargetedSkill.Meta<?> res = entityTargetedSkills.get(key);
        if (res == null) { throw new RuntimeException("No such key: " + key); }
        return res;
    }

    public static Identifier getSkillId(Class<?> skillClass) {
        String key = key(skillClass);
        GeneralSkill.Meta<?> common = commonSkills.get(key);
        if (common != null) { return common.getId(); }
        EntityTargetedSkill.Meta<?> targeted = entityTargetedSkills.get(key);
        if (targeted != null) { return targeted.getId(); }
        throw new RuntimeException("No such skill class: " + key);
    }

    /**
     * Read-only snapshot of all registered common-skill metas. Only valid after {@link #init()}.
     */
    public static Collection<GeneralSkill.Meta<?>> commonSkillMetas() {
        return Collections.unmodifiableCollection(commonSkills.values());
    }

    /**
     * Read-only snapshot of all registered entity-targeted-skill metas. Only valid after {@link #init()}.
     */
    public static Collection<EntityTargetedSkill.Meta<?>> entityTargetedSkillMetas() {
        return Collections.unmodifiableCollection(entityTargetedSkills.values());
    }

    public static String key(Object skill) {
        return skill.getClass().getName();
    }

    public static String key(Class<?> skillClass) {
        return skillClass.getName();
    }

    @ClientOnly
    public static boolean activate(GeneralSkill skill) {
        @ClientOnly final class CO { static boolean activate(GeneralSkill skill) {
            try {
                LocalPlayer player = ClientUtils.getClientPlayer();
                skill.clientAdditionalCheck(new GeneralSkill.ClientContext(player));
                SkillCost cost = skill.getRealCost();
                cost.clientCheck(new SkillCost.ClientContext(player));
                ClientNetManager.sendCommonSkill(skill);
                return true;
            } catch (NoPermissionException e) {
                BiologyDictionaryClient.sendCenteredWarning(e.getGameMessage());
            } catch (Exception e) {
                BiologyDictionaryClient.printThrowableToLoggerAndGame(
                        "Failed to activate skill \"" + skill.getClass() + "\"", e);
            }
            return false;
        }}
        return CO.activate(skill);
    }

    @ClientOnly
    public static boolean activate(Entity entity, EntityTargetedSkill<?> skill) {
        @ClientOnly final class CO { static boolean activate(Entity entity, EntityTargetedSkill<?> skill) {
            try {
                if (EntityUtils.isFakeEntity(entity)) {
                    // Entity displayed in overview screen, not a real entity in world.
                    BiologyDictionaryClient.sendCenteredWarning(
                            TextUtils.translate(Lang.TEXT_OVERVIEW_ENTITY_NOT_REAL));
                    return true;
                }
                LocalPlayer player = ClientUtils.getClientPlayer();
                skill.clientAdditionalCheck(new EntityTargetedSkill.ClientContext<>(player, Misc.cast(entity)));
                SkillCost cost = skill.getRealCost(Misc.cast(entity));
                cost.clientCheck(new SkillCost.ClientContext(player));
                ClientNetManager.sendEntityTargetedSkill(entity, skill);
                return true;
            } catch (NoPermissionException e) {
                BiologyDictionaryClient.sendCenteredWarning(e.getGameMessage());
            } catch (Exception e) {
                BiologyDictionaryClient.printThrowableToLoggerAndGame(
                        "Failed to activate skill \"" + skill.getClass()
                                + "\" of entity \"" + EntityUtils.getEntityTypeIdName(entity) + "\"", e);
            }
            return false;
        }}
        return CO.activate(entity, skill);
    }
}
