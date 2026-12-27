package fr.sorcellerie;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Section 3: stairs, slabs, fences, gates and doors. */
public final class ModWood {
    public static final DeferredBlock<ModStairsBlock> ROWAN_STAIRS = Sorcellerie.BLOCKS.registerBlock("rowan_stairs",
            p -> new ModStairsBlock(ModPlants.ROWAN_PLANKS.get().defaultBlockState(), p), ModWood::wood);
    public static final DeferredBlock<ModSlabBlock> ROWAN_SLAB = Sorcellerie.BLOCKS.registerBlock("rowan_slab",
            ModSlabBlock::new, ModWood::wood);
    public static final DeferredBlock<ModFenceBlock> ROWAN_FENCE = Sorcellerie.BLOCKS.registerBlock("rowan_fence",
            ModFenceBlock::new, ModWood::wood);
    public static final DeferredBlock<ModFenceGateBlock> ROWAN_FENCE_GATE = Sorcellerie.BLOCKS.registerBlock("rowan_fence_gate",
            ModFenceGateBlock::new, ModWood::wood);
    public static final DeferredBlock<ModDoorBlock> ROWAN_DOOR = Sorcellerie.BLOCKS.registerBlock("rowan_door",
            ModDoorBlock::new, p -> wood(p).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<ModStairsBlock> ALDER_STAIRS = Sorcellerie.BLOCKS.registerBlock("alder_stairs",
            p -> new ModStairsBlock(ModPlants.ALDER_PLANKS.get().defaultBlockState(), p), ModWood::wood);
    public static final DeferredBlock<ModSlabBlock> ALDER_SLAB = Sorcellerie.BLOCKS.registerBlock("alder_slab",
            ModSlabBlock::new, ModWood::wood);
    public static final DeferredBlock<ModFenceBlock> ALDER_FENCE = Sorcellerie.BLOCKS.registerBlock("alder_fence",
            ModFenceBlock::new, ModWood::wood);
    public static final DeferredBlock<ModFenceGateBlock> ALDER_FENCE_GATE = Sorcellerie.BLOCKS.registerBlock("alder_fence_gate",
            ModFenceGateBlock::new, ModWood::wood);
    public static final DeferredBlock<ModDoorBlock> ALDER_DOOR = Sorcellerie.BLOCKS.registerBlock("alder_door",
            ModDoorBlock::new, p -> wood(p).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<ModStairsBlock> HAWTHORN_STAIRS = Sorcellerie.BLOCKS.registerBlock("hawthorn_stairs",
            p -> new ModStairsBlock(ModPlants.HAWTHORN_PLANKS.get().defaultBlockState(), p), ModWood::wood);
    public static final DeferredBlock<ModSlabBlock> HAWTHORN_SLAB = Sorcellerie.BLOCKS.registerBlock("hawthorn_slab",
            ModSlabBlock::new, ModWood::wood);
    public static final DeferredBlock<ModFenceBlock> HAWTHORN_FENCE = Sorcellerie.BLOCKS.registerBlock("hawthorn_fence",
            ModFenceBlock::new, ModWood::wood);
    public static final DeferredBlock<ModFenceGateBlock> HAWTHORN_FENCE_GATE = Sorcellerie.BLOCKS.registerBlock("hawthorn_fence_gate",
            ModFenceGateBlock::new, ModWood::wood);
    public static final DeferredBlock<ModDoorBlock> HAWTHORN_DOOR = Sorcellerie.BLOCKS.registerBlock("hawthorn_door",
            ModDoorBlock::new, p -> wood(p).noOcclusion().pushReaction(PushReaction.POPPED));

    private static BlockBehaviour.Properties wood(BlockBehaviour.Properties properties) {
        return properties.strength(2.0F, 3.0F).sound(SoundType.WOOD);
    }

    /** Must be called from the mod constructor, after ModPlants.init(). */
    static void init() {
        for (DeferredBlock<?> block : new DeferredBlock<?>[] {ROWAN_STAIRS,
                ROWAN_SLAB,
                ROWAN_FENCE,
                ROWAN_FENCE_GATE,
                ROWAN_DOOR,
                ALDER_STAIRS,
                ALDER_SLAB,
                ALDER_FENCE,
                ALDER_FENCE_GATE,
                ALDER_DOOR,
                HAWTHORN_STAIRS,
                HAWTHORN_SLAB,
                HAWTHORN_FENCE,
                HAWTHORN_FENCE_GATE,
                HAWTHORN_DOOR}) {
            Sorcellerie.TAB_ITEMS.add(Sorcellerie.ITEMS.registerSimpleBlockItem(block.getId().getPath(), block));
        }
    }

    private ModWood() {}
}
