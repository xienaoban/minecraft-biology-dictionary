package io.github.xienaoban.biologydictionary;

import io.github.xienaoban.biologydictionary.platform.util.LootTableUtils;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static io.github.xienaoban.biologydictionary.util.GameTestAssertions.assertTrue;

public class LootTableUtilsTest {
    private static final Logger LOGGER = LogManager.getLogger();

    public void testParseAllBuiltInLootTables(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        if (server == null) {
            helper.fail("Server is not available");
            return;
        }

        LivingEntity probe = helper.makeMockPlayer();
        List<String> failures = new ArrayList<>();
        int nonEmptyTables = 0;
        int parsedEntries = 0;

        for (ResourceLocation key : BuiltInLootTables.all()) {
            try {
                LootTable lootTable = server.getLootTables().get(key);
                List<LootTableUtils.LootEntry> entries = LootTableUtils.parseLootEntries(lootTable, probe);

                for (LootTableUtils.LootEntry entry : entries) {
                    if (entry.item() == null) { throw new AssertionError("Loot entry has null item"); }
                    if (entry.minCount() < 1 || entry.maxCount() < entry.minCount()) {
                        throw new AssertionError("Invalid count range: " + entry.minCount() + ".." + entry.maxCount());
                    }
                    if (Float.isNaN(entry.dropChance())) { throw new AssertionError("Drop chance is NaN"); }
                    if (entry.conditions() == null) { throw new AssertionError("Conditions are null"); }
                }

                if (!entries.isEmpty()) { nonEmptyTables++; }
                parsedEntries += entries.size();
            } catch (Throwable throwable) {
                failures.add(key + ": " + throwable);
            }
        }

        LOGGER.info("Parsed {} non-empty built-in loot tables, {} entries total", nonEmptyTables, parsedEntries);

        if (!failures.isEmpty()) {
            helper.fail("Failed to parse " + failures.size() + " built-in loot tables: " + failures.stream().limit(10).toList());
            return;
        }
        if (nonEmptyTables == 0) {
            helper.fail("No non-empty built-in loot tables were parsed");
            return;
        }

        assertLootTableContainsItems(helper, server, probe, EntityType.ZOMBIE.getDefaultLootTable(), Items.ROTTEN_FLESH);
        assertLootTableContainsItems(helper, server, probe, EntityType.COW.getDefaultLootTable(), Items.BEEF, Items.LEATHER);
        assertLootTableHasEntries(helper, server, probe, BuiltInLootTables.SIMPLE_DUNGEON, 1);
        assertLootTableHasEntries(helper, server, probe, BuiltInLootTables.ABANDONED_MINESHAFT, 1);

        helper.succeed();
    }

    private void assertLootTableContainsItems(
            GameTestHelper helper, MinecraftServer server, LivingEntity probe, ResourceLocation key, Item... expectedItems) {
        List<LootTableUtils.LootEntry> entries = LootTableUtils.parseLootEntries(
                server.getLootTables().get(key), probe);
        for (Item expectedItem : expectedItems) {
            assertTrue(entries.stream().anyMatch(entry -> entry.item() == expectedItem),
                    "Loot table " + key + " should contain " + expectedItem);
        }
    }

    private void assertLootTableHasEntries(
            GameTestHelper helper, MinecraftServer server, LivingEntity probe, ResourceLocation key, int minEntries) {
        List<LootTableUtils.LootEntry> entries = LootTableUtils.parseLootEntries(
                server.getLootTables().get(key), probe);
        assertTrue(entries.size() >= minEntries,
                "Loot table " + key + " should have at least " + minEntries + " entries, got " + entries.size());
    }
}
