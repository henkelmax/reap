package de.maxhenkel.reap;

import de.maxhenkel.corelib.config.ConfigBase;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public class ServerConfig extends ConfigBase {

    private final ModConfigSpec.ConfigValue<List<? extends String>> reapWhitelistSpec;
    private final ModConfigSpec.ConfigValue<List<? extends String>> logTypesSpec;
    private final ModConfigSpec.ConfigValue<List<? extends String>> groundTypesSpec;
    private final ModConfigSpec.ConfigValue<List<? extends String>> allowedTreeToolsSpec;
    public final ModConfigSpec.BooleanValue considerTool;
    public final ModConfigSpec.BooleanValue treeHarvest;
    public final ModConfigSpec.IntValue treeHarvestMaxCount;
    public final ModConfigSpec.BooleanValue dynamicTreeBreakingEnabled;
    public final ModConfigSpec.DoubleValue dynamicTreeBreakingMinSpeed;
    public final ModConfigSpec.DoubleValue dynamicTreeBreakingPerLog;

    public List<Predicate<Holder<Block>>> reapWhitelist;
    public List<Predicate<Holder<Block>>> logTypes;
    public List<Predicate<Holder<Block>>> groundTypes;
    public List<Predicate<Holder<Item>>> allowedTreeTools;

    public ServerConfig(ModConfigSpec.Builder builder) {
        super(builder);
        reapWhitelistSpec = builder
                .comment("The blocks that should get harvested by right-clicking")
                .comment("Examples: 'minecraft:wheat', '#c:crops/beetroot")
                .defineList("crop_harvesting.whitelist", List.of(
                        "#reap:harvestable"
                ), () -> "", Objects::nonNull);
        logTypesSpec = builder
                .comment("The log blocks that are allowed to get harvested by the tree harvester")
                .comment("Examples: 'minecraft:oak_log', '#minecraft:logs'")
                .defineList("tree_harvesting.log_types", List.of(
                        "#reap:logs"
                ), () -> "", Objects::nonNull);
        groundTypesSpec = builder
                .comment("The blocks that are allowed below logs that can be harvested")
                .comment("Examples: 'minecraft:dirt', '#c:sands/colorless'")
                .defineList("tree_harvesting.ground_types", List.of(
                        "#reap:tree_ground"
                ), () -> "", Objects::nonNull);
        allowedTreeToolsSpec = builder
                .comment("The tools which the player is allowed to harvest trees")
                .comment("Examples: 'minecraft:diamond_axe', '#c:tools/mining_tool', '#minecraft:axes'")
                .defineList("tree_harvesting.allowed_tree_tools", List.of(
                        "#reap:axes"
                ), () -> "", Objects::nonNull);
        considerTool = builder
                .comment("If the held tool should be considered when right-click harvesting")
                .define("crop_harvesting.consider_tool", true);
        treeHarvest = builder
                .comment("If the tree harvester should be enabled")
                .define("tree_harvesting.enabled", true);
        treeHarvestMaxCount = builder
                .comment("The maximum amount of logs one harvest is allowed to do")
                .defineInRange("tree_harvesting.max_harvesting_count", 128, 0, 1024);
        dynamicTreeBreakingEnabled = builder
                .comment("If bigger trees should be harder to break")
                .define("tree_harvesting.dynamic_breaking_speed.enabled", true);
        dynamicTreeBreakingMinSpeed = builder
                .comment("The maximum amount of time a tree should take to harvest")
                .defineInRange("tree_harvesting.dynamic_breaking_speed.min_speed", 10D, 1D, 100D);
        dynamicTreeBreakingPerLog = builder
                .comment("The amount of breaking time that gets added per harvested log")
                .defineInRange("tree_harvesting.dynamic_breaking_speed.per_log", 0.1D, 0D, 100D);
    }

    @Override
    public void onLoad(ModConfigEvent.Loading evt) {
        super.onLoad(evt);
        onConfigChange();
    }

    @Override
    public void onReload(ModConfigEvent.Reloading event) {
        super.onReload(event);
        onConfigChange();
    }

    private void onConfigChange() {
        reapWhitelist = parseEntries(reapWhitelistSpec.get(), Registries.BLOCK);
        logTypes = parseEntries(logTypesSpec.get(), Registries.BLOCK);
        groundTypes = parseEntries(groundTypesSpec.get(), Registries.BLOCK);
        allowedTreeTools = parseEntries(allowedTreeToolsSpec.get(), Registries.ITEM);
    }

    private static <T> List<Predicate<Holder<T>>> parseEntries(List<? extends String> entries, ResourceKey<? extends Registry<T>> registry) {
        List<Predicate<Holder<T>>> predicates = new ArrayList<>();
        for (String entry : entries) {
            if (entry.startsWith("#")) {
                ResourceLocation id = ResourceLocation.tryParse(entry.substring(1));
                if (id != null) {
                    TagKey<T> tag = TagKey.create(registry, id);
                    predicates.add(holder -> holder.is(tag));
                }
            } else {
                ResourceLocation id = ResourceLocation.tryParse(entry);
                if (id != null) {
                    predicates.add(holder -> holder.is(id));
                }
            }
        }
        return predicates;
    }

}
