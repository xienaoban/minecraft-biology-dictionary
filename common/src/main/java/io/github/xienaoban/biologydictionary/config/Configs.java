package io.github.xienaoban.biologydictionary.config;

import io.github.xienaoban.biologydictionary.Lang;
import io.github.xienaoban.biologydictionary.config.annotation.Config;
import io.github.xienaoban.biologydictionary.config.annotation.ConfigCategory;
import io.github.xienaoban.biologydictionary.config.annotation.ConfigEntry;
import io.github.xienaoban.biologydictionary.core.skill.BiologySkills;
import io.github.xienaoban.biologydictionary.core.skill.EntityTargetedSkill;
import io.github.xienaoban.biologydictionary.core.skill.GeneralSkill;
import io.github.xienaoban.biologydictionary.core.skill.SkillCost;

import java.util.*;

/**
 * Main configuration data class for Biology Dictionary.
 * Uses annotations for automatic YAML serialization and Cloth Config generation.
 * <p>
 * I'm not going to use @Environment(EnvType.CLIENT) for client configs here,
 * or things will get too complicated.
 */
@Config(Lang.CONFIG_TITLE)
public final class Configs {

    /**
     * Client-side configuration options.
     * These settings affect local rendering and behavior.
     */
    public static class ClientConfigs implements PostLoader {
        /**
         * Scale factor for Biology Dictionary GUI screens.
         * Does not affect other mod or vanilla interfaces.
         */
        @ConfigEntry(min = 0.1, max = 5.0)
        float screenScale = 1F;

        /**
         * Position where shoulder entities (e.g., parrots) are rendered in first-person view.
         */
        @ConfigEntry
        FirstPersonShoulderEntityPosition firstPersonShoulderEntityPosition = FirstPersonShoulderEntityPosition.BOTTOM;

        /**
         * Hide the entity description widget when no description is available for the current entity.
         */
        @ConfigEntry
        boolean hideEntityDescriptionWidgetIfNotFound = true;

        /**
         * Whether entity lists show only discovered entities when the game starts.
         */
        @ConfigEntry
        boolean showOnlyDiscoveredEntitiesByDefault = false;

        // =========================== Getters ============================

        public float getScreenScale() {
            return screenScale;
        }

        public FirstPersonShoulderEntityPosition getFirstPersonShoulderEntityPosition() {
            return firstPersonShoulderEntityPosition;
        }

        public boolean isHideEntityDescriptionWidgetIfNotFound() {
            return hideEntityDescriptionWidgetIfNotFound;
        }

        public boolean isShowOnlyDiscoveredEntitiesByDefault() {
            return showOnlyDiscoveredEntitiesByDefault;
        }

        // ============================= Misc =============================

        public ClientConfigs() {
            postLoad();
        }

        @Override
        public void postLoad() {}

        public enum FirstPersonShoulderEntityPosition {
            NONE, BOTTOM, SIDES, TOP
        }
    }

    /**
     * Server-side configuration options.
     * These settings are used when running a server or singleplayer.
     */
    public static class ServerConfigs implements PostLoader {
        /**
         * Whether the Biology Dictionary item must be in the player's inventory
         * to open the GUI via keybind in non-creative mode.
         */
        @ConfigEntry
        boolean bookItemRequired = true;

        /**
         * Whether new players receive a Biology Dictionary item when they join the world for the first time.
         */
        @ConfigEntry
        boolean giveBookOnFirstJoin = true;

        /**
         * Whether master-level librarian villagers have a chance to offer
         * an extra Biology Dictionary trade (does not take up a regular trade slot).
         */
        @ConfigEntry
        boolean bookItemObtainableFromMasterLibrarian = true;

        /**
         * Whether wandering traders have a chance to offer the Biology Dictionary item for trade.
         */
        @ConfigEntry
        boolean bookItemObtainableFromWanderingTrader = true;

        /**
         * Maximum time in seconds spent analyzing biome and structure spawn information during world startup.
         * Set to 0 to disable this information feature and produce empty data.
         */
        @ConfigEntry(min = 0)
        int entitySpawnAnalysisTimeoutSeconds = 6;

        /**
         * Whether baby entities inherit the "silent" trait when both parents are silent.
         */
        @ConfigEntry
        boolean inheritSilentFromParents = true;

        /**
         * Whether survival players can freely take from and place into the equipment slots
         * of friendly creatures in the stealing screen.
         */
        @ConfigEntry
        boolean allowStealingFriendlyEntityEquipment = false;

        /**
         * Whether survival players can freely take from and place into the equipment slots
         * of hostile creatures in the stealing screen.
         */
        @ConfigEntry
        boolean allowStealingEnemyEntityEquipment = false;

        /**
         * Whether players are allowed to steal items from other players' inventories.
         */
        @ConfigEntry
        boolean allowStealingPlayerInventory = false;

        /**
         * Maximum range (in blocks) for opening and keeping the entity detail screen.
         */
        @ConfigEntry(min = 1, max = 1024)
        int entityDetailScreenRange = 10;

        /**
         * Range (in blocks) used by the far highlight skill action.
         */
        @ConfigEntry(min = 20, max = 1024)
        int highlightEntitiesRange = 100;

        /**
         * Maximum range (in blocks) for telescope entity discovery.
         */
        @ConfigEntry(min = 20, max = 1024)
        int telescopeDiscoveryRange = 160;

        /**
         * Whether undiscovered entities are allowed to be viewed in the overview screen.
         * When false, undiscovered entities cannot be clicked in the home screen
         * and server refuses to send NBT data for entity overview.
         */
        @ConfigEntry
        boolean allowOverviewForUndiscoveredEntities = false;

        /**
         * Discovery strategy. Determines how entities are discovered by each player.
         */
        @ConfigEntry
        DiscoveryStrategyMode discoveryStrategy = DiscoveryStrategyMode.BIOLOGY_DICTIONARY;

        /**
         * Whether discoveries are shared globally: anyone's discovery counts for
         * everyone while this is on. Pure view — nothing is written to the save,
         * and turning it off narrows the view back to each player's own records.
         * Only effective under the BIOLOGY_DICTIONARY discovery strategy.
         */
        @ConfigEntry
        boolean discoveryGlobalShared = false;

        /**
         * Number of genuine discoverers whose discoveries are announced server-wide for each
         * entity type. -1 means unlimited, 0 disables server-wide announcements, and any
         * positive value is the limit. Active and global sharing do not count.
         */
        @ConfigEntry(min = -1)
        int discoveryAnnouncementLimit = 5;

        /**
         * Enable discovery by opening entity detail screen.
         * Only effective if the active strategy supports this method.
         */
        @ConfigEntry
        boolean discoveryByDetailScreen = true;

        /**
         * Enable discovery by highlighting an entity.
         * Only effective if the active strategy supports this method.
         */
        @ConfigEntry
        boolean discoveryByHighlight = true;

        /**
         * Enable discovery by observing with telescope.
         * Only effective if the active strategy supports this method.
         */
        @ConfigEntry
        boolean discoveryByTelescope = true;

        /**
         * Enable discovery by interacting with an entity.
         * Only effective if the active strategy supports this method.
         */
        @ConfigEntry
        boolean discoveryByInteract = true;

        /**
         * Enable discovery by killing an entity.
         * Only effective if the active strategy supports this method.
         */
        @ConfigEntry
        boolean discoveryByKill = true;

        /**
         * Enable discovery by being killed by an entity.
         * Only effective if the active strategy supports this method.
         */
        @ConfigEntry
        boolean discoveryByKilledBy = true;

        /**
         * Entity type IDs excluded from the Biology Dictionary.
         */
        @ConfigEntry
        Set<String> entityTypeBlacklist = Set.of();

        /**
         * Skill costs configuration in YAML-friendly format.
         * Maps skill ids (e.g. {@code biologydictionary:highlight_entities_skill}) to their cost
         * data (from SkillCost.toMap()). Always contains all registered skills after initialization.
         * <p>
         * To configure skill costs, edit the YAML config file directly:
         * <pre>
         * server:
         *   skill_costs:
         *     "biologydictionary:entity_set_invulnerable_skill":
         *       experience_points: 5
         *     "biologydictionary:highlight_entities_skill":
         *       experience_levels: 1
         *       items:
         *         - item: minecraft:iron_ingot
         *           count: 1
         * </pre>
         */
        @ConfigEntry
        Map<String, Map<String, Object>> skillCosts = new HashMap<>();

        // =========================== Getters ============================

        public boolean isBookItemRequired() {
            return bookItemRequired;
        }

        public boolean isGiveBookOnFirstJoin() {
            return giveBookOnFirstJoin;
        }

        public boolean isBookItemObtainableFromMasterLibrarian() {
            return bookItemObtainableFromMasterLibrarian;
        }

        public boolean isBookItemObtainableFromWanderingTrader() {
            return bookItemObtainableFromWanderingTrader;
        }

        public int getEntitySpawnAnalysisTimeoutSeconds() {
            return entitySpawnAnalysisTimeoutSeconds;
        }

        public boolean isInheritSilentFromParents() {
            return inheritSilentFromParents;
        }

        public boolean isAllowStealingFriendlyEntityEquipment() {
            return allowStealingFriendlyEntityEquipment;
        }

        public boolean isAllowStealingEnemyEntityEquipment() {
            return allowStealingEnemyEntityEquipment;
        }

        public boolean isAllowStealingPlayerInventory() {
            return allowStealingPlayerInventory;
        }

        public int getEntityDetailScreenRange() {
            return entityDetailScreenRange;
        }

        public int getHighlightEntitiesRange() {
            return highlightEntitiesRange;
        }

        public int getTelescopeDiscoveryRange() {
            return telescopeDiscoveryRange;
        }

        public boolean isAllowOverviewForUndiscoveredEntities() {
            return allowOverviewForUndiscoveredEntities;
        }

        public DiscoveryStrategyMode getDiscoveryStrategy() {
            return discoveryStrategy;
        }

        public boolean isDiscoveryGlobalShared() {
            return discoveryGlobalShared;
        }

        public int getDiscoveryAnnouncementLimit() {
            return discoveryAnnouncementLimit;
        }

        public boolean isDiscoveryByDetailScreen() {
            return discoveryByDetailScreen;
        }

        public boolean isDiscoveryByHighlight() {
            return discoveryByHighlight;
        }

        public boolean isDiscoveryByTelescope() {
            return discoveryByTelescope;
        }

        public boolean isDiscoveryByInteract() {
            return discoveryByInteract;
        }

        public boolean isDiscoveryByKill() {
            return discoveryByKill;
        }

        public boolean isDiscoveryByKilledBy() {
            return discoveryByKilledBy;
        }

        public boolean isEntityTypeBlacklisted(String entityTypeId) {
            return entityTypeBlacklist.contains(entityTypeId);
        }

        public Map<String, Map<String, Object>> getSkillCosts() {
            return skillCosts;
        }

        // ============================= Misc =============================

        public ServerConfigs() {
            postLoad();
        }

        @Override
        public void postLoad() {
            completeSkillCosts();
        }

        /**
         * Ensure all registered skills are present in skillCosts.
         * Missing skills are added with their default costs; costs configured under a legacy
         * short-name key are migrated to the skill id.
         */
        private void completeSkillCosts() {
            Map<String, Map<String, Object>> newCosts = new LinkedHashMap<>();
            for (GeneralSkill.Meta<?> meta : BiologySkills.commonSkillMetas()) {
                newCosts.put(meta.getId().toString(),
                        resolveSkillCost(meta.getId().toString(), meta.getDefaultCost()));
            }
            for (EntityTargetedSkill.Meta<?> meta : BiologySkills.entityTargetedSkillMetas()) {
                newCosts.put(meta.getId().toString(),
                        resolveSkillCost(meta.getId().toString(), meta.getDefaultCost()));
            }
            // Reduce the possibility of concurrency issues.
            skillCosts = newCosts;
        }

        private Map<String, Object> resolveSkillCost(String idString, SkillCost defaultCost) {
            Map<String, Object> cost = skillCosts.get(idString);
            if (cost == null) {
                String legacyKey = LEGACY_SKILL_COST_KEYS.get(idString);
                if (legacyKey != null) { cost = skillCosts.get(legacyKey); }
            }
            return Objects.requireNonNullElseGet(cost, defaultCost::toMap);
        }

        /**
         * Legacy skill_costs keys of built-in skills, mapped from the id that replaced them.
         * Configs up to 1.5.2 keyed skills by hand-written short names; newer ones use skill ids.
         */
        private static final Map<String, String> LEGACY_SKILL_COST_KEYS = Map.ofEntries(
                Map.entry("biologydictionary:highlight_entities_skill", "highlight_entities"),
                Map.entry("biologydictionary:get_spawn_egg_skill", "get_spawn_egg"),
                Map.entry("biologydictionary:entity_set_variant_skill", "set_variant"),
                Map.entry("biologydictionary:entity_set_invulnerable_skill", "set_invulnerable"),
                Map.entry("biologydictionary:entity_set_sound_skill", "set_sound"),
                Map.entry("biologydictionary:entity_set_portal_cooldown_skill", "set_portal_cooldown"),
                Map.entry("biologydictionary:mob_set_no_ai_skill", "set_no_ai"),
                Map.entry("biologydictionary:mob_force_persistent_skill", "force_persistent"),
                Map.entry("biologydictionary:living_entity_steal_inventory_skill", "steal_inventory"),
                Map.entry("biologydictionary:sheep_force_eat_grass_skill", "force_eat_grass"),
                Map.entry("biologydictionary:ageable_mob_set_breeding_cooldown_skill", "set_breeding_cooldown"),
                Map.entry("biologydictionary:ageable_mob_set_age_locked_skill", "set_age_locked"),
                Map.entry("biologydictionary:tadpole_set_age_locked_skill", "set_tadpole_age_locked"),
                Map.entry("biologydictionary:bee_clear_hive_skill", "clear_hive"),
                Map.entry("biologydictionary:entity_gift_pet_skill", "gift_pet"),
                Map.entry("biologydictionary:villager_force_restock_skill", "force_restock"),
                Map.entry("biologydictionary:wandering_trader_retain_skill", "retain")
        );

        public enum DiscoveryStrategyMode {
            ALWAYS_UNLOCKED,
            VANILLA_KILL,
            BIOLOGY_DICTIONARY
        }
    }

    @ConfigCategory(Lang.CONFIG_CATEGORY_CLIENT)
    private final ClientConfigs client = new ClientConfigs();

    @ConfigCategory(Lang.CONFIG_CATEGORY_SERVER)
    private final ServerConfigs server = new ServerConfigs();

    public ClientConfigs getClient() {
        return client;
    }

    public ServerConfigs getServer() {
        return server;
    }

    // ==================== Translation Key Utilities ====================

    public static String getConfigNameTranslationKey(String fieldName) {
        return Lang.CONFIG_ENTRY_PREFIX + fieldName;
    }

    public static String getEnumValueTranslationKey(Enum<?> enumValue) {
        return "enum." + enumValue.getClass().getName().replace('$', '.') + "." + enumValue.name();
    }

    /**
     * Called after configuration is loaded from YAML or deserialized from network.
     * This is the place to perform validation, fill in missing values, or build derived data structures.
     */
    @FunctionalInterface
    public interface PostLoader {
        void postLoad();
    }
}
