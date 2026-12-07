package io.github.xienaoban.biologydictionary.fabric;

import io.github.xienaoban.biologydictionary.LootTableUtilsTest;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class LootTableUtilsTestImpl implements FabricGameTest {
    private final LootTableUtilsTest test = new LootTableUtilsTest();

    @GameTest(template = EMPTY_STRUCTURE)
    public void testParseAllBuiltInLootTables(GameTestHelper helper) {
        test.testParseAllBuiltInLootTables(helper);
    }
}
