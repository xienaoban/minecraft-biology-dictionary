package io.github.xienaoban.biologydictionary.core.skill;

import io.github.xienaoban.biologydictionary.config.Configs;
import io.github.xienaoban.biologydictionary.config.ConfigsManager;
import io.github.xienaoban.biologydictionary.config.ConfigsUpdateCallback;

import java.util.HashMap;
import java.util.Map;

/**
 * Cache of {@link SkillCost} objects by skill class, derived from {@link Configs.ServerConfigs}.
 */
public final class SkillCostsCache implements ConfigsUpdateCallback {
    private volatile Map<Class<?>, SkillCost> cache;

    public SkillCostsCache() {
        onConfigsUpdate(ConfigsManager.getClient(), ConfigsManager.getServer());
    }

    /**
     * Rebuild the cache from the given server configs.
     * Iterates registered skills and builds the map class->SkillCost from the configured costs keyed by skill id.
     */
    @Override
    public void onConfigsUpdate(Configs.ClientConfigs clientConfigs, Configs.ServerConfigs serverConfigs) {
        Map<String, Map<String, Object>> skillCosts = serverConfigs.getSkillCosts();
        Map<Class<?>, SkillCost> newCache = new HashMap<>();
        for (GeneralSkill.Meta<?> meta : BiologySkills.commonSkillMetas()) {
            newCache.put(meta.getSkillClass(), SkillCost.fromMap(skillCosts.get(meta.getId().toString())));
        }
        for (EntityTargetedSkill.Meta<?> meta : BiologySkills.entityTargetedSkillMetas()) {
            newCache.put(meta.getSkillClass(), SkillCost.fromMap(skillCosts.get(meta.getId().toString())));
        }
        cache = newCache;
    }

    public SkillCost getSkillCost(Class<?> skillClass) {
        return cache.get(skillClass);
    }
}
