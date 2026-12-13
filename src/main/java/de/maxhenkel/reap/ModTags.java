package de.maxhenkel.reap;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {

    public static final TagKey<Block> HARVESTABLE = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ReapMod.MODID, "harvestable"));
    public static final TagKey<Block> TREE_GROUND = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ReapMod.MODID, "tree_ground"));
    public static final TagKey<Block> LOGS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ReapMod.MODID, "logs"));
    public static final TagKey<Item> AXES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ReapMod.MODID, "axes"));

}
