package fr.sorcellerie;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TreeSaplingBlock extends Block {
    private final Supplier<? extends Block> log;
    private final Supplier<? extends Block> leaves;

    public TreeSaplingBlock(Properties properties, Supplier<? extends Block> log, Supplier<? extends Block> leaves) {
        super(properties);
        this.log = log;
        this.leaves = leaves;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(2, 0, 2, 14, 12, 14);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        String soil = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos.below()).getBlock()).toString();
        return soil.equals("minecraft:dirt") || soil.equals("minecraft:grass_block") || soil.equals("minecraft:podzol")
                || soil.equals("minecraft:coarse_dirt") || soil.equals("minecraft:farmland");
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9 && random.nextInt(7) == 0) {
            grow(level, pos, random);
        }
    }

    /** Bone meal and Mutandis both speed up growth. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (!item.equals("minecraft:bone_meal") && !item.equals("sorcellerie:mutandis")) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level instanceof ServerLevel serverLevel) {
            stack.consume(1, player);
            if (serverLevel.getRandom().nextFloat() < 0.45F) {
                grow(serverLevel, pos, serverLevel.getRandom());
            }
        }
        return InteractionResult.SUCCESS;
    }

    private void grow(ServerLevel level, BlockPos pos, RandomSource random) {
        int height = 4 + random.nextInt(3);
        for (int y = 1; y <= height; y++) {
            BlockState there = level.getBlockState(pos.above(y));
            if (!there.isAir() && !there.canBeReplaced()) {
                return;
            }
        }
        for (int y = 0; y < height; y++) {
            level.setBlock(pos.above(y), log.get().defaultBlockState(), 3);
        }
        for (int y = height - 2; y <= height + 1; y++) {
            int radius = y < height ? 2 : 1;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos leaf = pos.offset(x, y, z);
                    if ((Math.abs(x) != radius || Math.abs(z) != radius) && level.getBlockState(leaf).isAir()) {
                        level.setBlock(leaf, leaves.get().defaultBlockState(), 3);
                    }
                }
            }
        }
        // Some Spanish Moss under the new leaves.
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos moss = pos.offset(x, height - 3, z);
                if (level.getBlockState(moss).isAir() && level.getBlockState(moss.above()).is(leaves.get())
                        && random.nextInt(8) == 0) {
                    level.setBlock(moss, ModPlants.SPANISH_MOSS.get().defaultBlockState(), 3);
                }
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }
}
