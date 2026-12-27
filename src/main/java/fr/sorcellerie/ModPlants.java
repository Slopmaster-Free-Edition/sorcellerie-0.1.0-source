package fr.sorcellerie;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Section 3: mosses and trees. */
public final class ModPlants {
    public static final DeferredItem<Item> ROWAN_BERRIES = Sorcellerie.ITEMS.registerSimpleItem("rowan_berries");

    public static final DeferredBlock<SpanishMossBlock> SPANISH_MOSS = Sorcellerie.BLOCKS.registerBlock("spanish_moss",
            SpanishMossBlock::new, p -> plant(p));
    public static final DeferredBlock<MossBlock> EMBER_MOSS = Sorcellerie.BLOCKS.registerBlock("ember_moss",
            p -> new MossBlock(p, MossBlock.Type.EMBER), p -> plant(p).lightLevel(state -> 0));
    public static final DeferredBlock<MossBlock> GLINTWEED = Sorcellerie.BLOCKS.registerBlock("glintweed",
            p -> new MossBlock(p, MossBlock.Type.GLINT), p -> plant(p).lightLevel(state -> 14));
    public static final DeferredBlock<SimpleShapedBlock> ROWAN_PLANKS = Sorcellerie.BLOCKS.registerBlock("rowan_planks",
            p -> new SimpleShapedBlock(p, Block.box(0, 0, 0, 16, 16, 16)), p -> p.strength(2.0F, 3.0F).sound(SoundType.WOOD));
    public static final DeferredBlock<TreeLeavesBlock> ROWAN_LEAVES = Sorcellerie.BLOCKS.registerBlock("rowan_leaves",
            p -> new TreeLeavesBlock(p, () -> Sorcellerie.ROWAN_LOG.get(), () -> ModPlants.ROWAN_SAPLING.get(), () -> ModPlants.ROWAN_BERRIES.get()),
            p -> p.strength(0.2F).randomTicks().noOcclusion().sound(SoundType.GRASS));
    public static final DeferredBlock<TreeSaplingBlock> ROWAN_SAPLING = Sorcellerie.BLOCKS.registerBlock("rowan_sapling",
            p -> new TreeSaplingBlock(p, () -> Sorcellerie.ROWAN_LOG.get(), () -> ModPlants.ROWAN_LEAVES.get()), p -> plant(p));

    public static final DeferredBlock<RowanLogBlock> ALDER_LOG = Sorcellerie.BLOCKS.registerBlock("alder_log",
            RowanLogBlock::new, p -> p.strength(2.0F).sound(SoundType.WOOD));
    public static final DeferredBlock<SimpleShapedBlock> ALDER_PLANKS = Sorcellerie.BLOCKS.registerBlock("alder_planks",
            p -> new SimpleShapedBlock(p, Block.box(0, 0, 0, 16, 16, 16)), p -> p.strength(2.0F, 3.0F).sound(SoundType.WOOD));
    public static final DeferredBlock<TreeLeavesBlock> ALDER_LEAVES = Sorcellerie.BLOCKS.registerBlock("alder_leaves",
            p -> new TreeLeavesBlock(p, () -> ModPlants.ALDER_LOG.get(), () -> ModPlants.ALDER_SAPLING.get(), null),
            p -> p.strength(0.2F).randomTicks().noOcclusion().sound(SoundType.GRASS));
    public static final DeferredBlock<TreeSaplingBlock> ALDER_SAPLING = Sorcellerie.BLOCKS.registerBlock("alder_sapling",
            p -> new TreeSaplingBlock(p, () -> ModPlants.ALDER_LOG.get(), () -> ModPlants.ALDER_LEAVES.get()), p -> plant(p));

    public static final DeferredBlock<RowanLogBlock> HAWTHORN_LOG = Sorcellerie.BLOCKS.registerBlock("hawthorn_log",
            RowanLogBlock::new, p -> p.strength(2.0F).sound(SoundType.WOOD));
    public static final DeferredBlock<SimpleShapedBlock> HAWTHORN_PLANKS = Sorcellerie.BLOCKS.registerBlock("hawthorn_planks",
            p -> new SimpleShapedBlock(p, Block.box(0, 0, 0, 16, 16, 16)), p -> p.strength(2.0F, 3.0F).sound(SoundType.WOOD));
    public static final DeferredBlock<TreeLeavesBlock> HAWTHORN_LEAVES = Sorcellerie.BLOCKS.registerBlock("hawthorn_leaves",
            p -> new TreeLeavesBlock(p, () -> ModPlants.HAWTHORN_LOG.get(), () -> ModPlants.HAWTHORN_SAPLING.get(), null),
            p -> p.strength(0.2F).randomTicks().noOcclusion().sound(SoundType.GRASS));
    public static final DeferredBlock<TreeSaplingBlock> HAWTHORN_SAPLING = Sorcellerie.BLOCKS.registerBlock("hawthorn_sapling",
            p -> new TreeSaplingBlock(p, () -> ModPlants.HAWTHORN_LOG.get(), () -> ModPlants.HAWTHORN_LEAVES.get()), p -> plant(p));

    public static final DeferredBlock<CritterSnareBlock> CRITTER_SNARE = Sorcellerie.BLOCKS.registerBlock("critter_snare",
            CritterSnareBlock::new, p -> p.noCollision().instabreak().sound(SoundType.GRASS));

    private static BlockBehaviour.Properties plant(BlockBehaviour.Properties properties) {
        return properties.noCollision().randomTicks().instabreak()
                .sound(SoundType.GRASS).pushReaction(PushReaction.POPPED);
    }

    /** Must be called from the mod constructor. */
    static void init() {
        for (DeferredBlock<?> block : new DeferredBlock<?>[] {CRITTER_SNARE, SPANISH_MOSS,
                EMBER_MOSS,
                GLINTWEED,
                ALDER_LOG,
                HAWTHORN_LOG,
                ROWAN_PLANKS,
                ROWAN_LEAVES,
                ROWAN_SAPLING,
                ALDER_PLANKS,
                ALDER_LEAVES,
                ALDER_SAPLING,
                HAWTHORN_PLANKS,
                HAWTHORN_LEAVES,
                HAWTHORN_SAPLING}) {
            DeferredItem<BlockItem> item = Sorcellerie.ITEMS.registerSimpleBlockItem(block.getId().getPath(), block);
            Sorcellerie.TAB_ITEMS.add(item);
        }
        Sorcellerie.TAB_ITEMS.add(ROWAN_BERRIES);
    }

    private ModPlants() {}
}
