package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;

/** Leaves that decay when their log is gone, unless placed by a player. */
public class TreeLeavesBlock extends Block {
    public static final BooleanProperty PERSISTENT = BooleanProperty.create("persistent");

    private final Supplier<? extends Block> log;
    private final Supplier<? extends ItemLike> sapling;
    private final Supplier<? extends ItemLike> berries;

    public TreeLeavesBlock(Properties properties, Supplier<? extends Block> log,
            Supplier<? extends ItemLike> sapling, Supplier<? extends ItemLike> berries) {
        super(properties);
        this.log = log;
        this.sapling = sapling;
        this.berries = berries;
        registerDefaultState(stateDefinition.any().setValue(PERSISTENT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PERSISTENT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(PERSISTENT, true);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PERSISTENT)) {
            return;
        }
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-4, -4, -4), pos.offset(4, 4, 4))) {
            if (level.getBlockState(other).is(log.get())) {
                return;
            }
        }
        level.destroyBlock(pos, true);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        RandomSource random = params.getLevel().getRandom();
        if (random.nextInt(20) == 0) {
            drops.add(new ItemStack(sapling.get()));
        }
        if (berries != null && random.nextInt(10) == 0) {
            drops.add(new ItemStack(berries.get()));
        }
        return drops;
    }
}
