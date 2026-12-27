package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.neoforged.neoforge.common.Tags;

/** Section 3 crops. */
public class ModCropBlock extends CropBlock {
    public enum Soil { NORMAL, NEXT_TO_WATER, COLD_OR_SNOW }

    private final Soil soil;
    private final Supplier<? extends ItemLike> seeds;
    private final List<Supplier<? extends ItemLike>> produce;

    public ModCropBlock(Properties properties, Soil soil, Supplier<? extends ItemLike> seeds,
            List<Supplier<? extends ItemLike>> produce) {
        super(properties);
        this.soil = soil;
        this.seeds = seeds;
        this.produce = produce;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seeds.get();
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || soil == Soil.COLD_OR_SNOW && isSnowOrIce(state);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!super.canSurvive(state, level, pos)) {
            return false;
        }
        BlockPos below = pos.below();
        if (soil == Soil.NEXT_TO_WATER) {
            for (Direction direction : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                if (level.getFluidState(below.relative(direction)).is(FluidTags.WATER)
                        && level.getFluidState(below.relative(direction)).isSource()) {
                    return true;
                }
            }
            return false;
        }
        if (soil == Soil.COLD_OR_SNOW) {
            return isSnowOrIce(level.getBlockState(below)) || level.getBiome(pos).is(Tags.Biomes.IS_COLD);
        }
        return true;
    }

    private static boolean isSnowOrIce(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        return id.equals("minecraft:snow_block") || id.equals("minecraft:ice")
                || id.equals("minecraft:packed_ice") || id.equals("minecraft:blue_ice");
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        if (!isMaxAge(state)) {
            drops.add(new ItemStack(seeds.get()));
            return drops;
        }
        RandomSource random = params.getLevel().getRandom();
        drops.add(new ItemStack(seeds.get(), 1 + random.nextInt(3)));
        for (Supplier<? extends ItemLike> item : produce) {
            Item result = item.get().asItem();
            drops.add(new ItemStack(result));
        }
        return drops;
    }
}
