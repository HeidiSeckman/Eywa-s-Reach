package io.github.heidi.eywasreach;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class EywasReachBlocks {
    public static final String MOD_ID = "eywas-reach";

    public static final Block MOTHER_TREE_BARK = register("mother_tree_bark",
        new PillarBlock(AbstractBlock.Settings.create()
            .strength(3.0f).sounds(BlockSoundGroup.WOOD).luminance(s -> 6)));

    public static final Block GLOWING_ROOT_WOOD = register("glowing_root_wood",
        new PillarBlock(AbstractBlock.Settings.create()
            .strength(3.0f).sounds(BlockSoundGroup.WOOD).luminance(s -> 12)));

    public static final Block SPIRIT_LEAVES_CYAN = register("spirit_leaves_cyan",
        new Block(AbstractBlock.Settings.create()
            .strength(0.3f).sounds(BlockSoundGroup.GRASS).luminance(s -> 13)));

    public static final Block SPIRIT_LEAVES_MAGENTA = register("spirit_leaves_magenta",
        new Block(AbstractBlock.Settings.create()
            .strength(0.3f).sounds(BlockSoundGroup.GRASS).luminance(s -> 13)));

    public static final Block HANGING_SPIRIT_TENDRIL = register("hanging_spirit_tendril",
        new Block(AbstractBlock.Settings.create()
            .noCollision().breakInstantly().sounds(BlockSoundGroup.WEEPING_VINES)
            .luminance(s -> 15)));

    public static final Block PANDORA_MOSS_BLOCK = register("pandora_moss_block",
        new Block(AbstractBlock.Settings.create()
            .strength(0.5f).sounds(BlockSoundGroup.MOSS_BLOCK).luminance(s -> 9)));

    public static final Block BIOLUMINESCENT_MUSHROOM = register("bioluminescent_mushroom",
        new Block(AbstractBlock.Settings.create()
            .noCollision().breakInstantly().sounds(BlockSoundGroup.FUNGUS)
            .luminance(s -> 14)));

    public static final Block PANDORA_PORTAL_BLOCK = register("pandora_portal_block",
        new Block(AbstractBlock.Settings.create()
            .noCollision().strength(-1.0f).sounds(BlockSoundGroup.AMETHYST_BLOCK)
            .luminance(s -> 15)));

    private static Block register(String name, Block block) {
        Identifier id = Identifier.of(MOD_ID, name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static void init() {
        Registry.register(Registries.ITEM_GROUP, Identifier.of(MOD_ID, "eywas_reach_tab"),
            FabricItemGroup.builder()
                .icon(() -> new ItemStack(SPIRIT_LEAVES_CYAN))
                .displayName(Text.literal("Eywa's Reach"))
                .entries((ctx, entries) -> {
                    entries.add(MOTHER_TREE_BARK);
                    entries.add(GLOWING_ROOT_WOOD);
                    entries.add(SPIRIT_LEAVES_CYAN);
                    entries.add(SPIRIT_LEAVES_MAGENTA);
                    entries.add(HANGING_SPIRIT_TENDRIL);
                    entries.add(PANDORA_MOSS_BLOCK);
                    entries.add(BIOLUMINESCENT_MUSHROOM);
                    entries.add(PANDORA_PORTAL_BLOCK);
                }).build());
    }
}
