package fr.sorcellerie;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Spanish Moss (hanging), Ember Moss and Glintweed (ground). Harvested with shears. */
public class MossBlock extends Block {
    public enum Type { SPANISH, EMBER, GLINT }

    private final Type type;

    public MossBlock(Properties properties, Type type) {
        super(properties);
        this.type = type;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return type == Type.SPANISH ? Block.box(2, 2, 2, 14, 16, 14) : Block.box(1, 0, 1, 15, 3, 15);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        String ground = id(level.getBlockState(below));
        boolean rock = ground.equals("minecraft:netherrack") || ground.equals("minecraft:stone");
        return switch (type) {
            // On rock only so that it can be mutated into Ember Moss there.
            case SPANISH -> underTree(level, pos) || rock;
            case EMBER -> rock;
            case GLINT -> level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
        };
    }

    private static boolean underTree(LevelReader level, BlockPos pos) {
        String above = id(level.getBlockState(pos.above()));
        return above.equals("minecraft:oak_leaves") || above.equals("sorcellerie:rowan_leaves")
                || above.equals("sorcellerie:alder_leaves") || above.equals("sorcellerie:hawthorn_leaves");
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    /** Slow natural spreading. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) != 0 || type == Type.EMBER && level.getRawBrightness(pos, 0) >= 8) {
            return;
        }
        int nearby = 0;
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            if (level.getBlockState(other).is(this)) {
                nearby++;
            }
        }
        if (nearby >= 5) {
            return;
        }
        BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
        if (level.getBlockState(target).isAir() && canSurvive(state, level, target)
                && (type != Type.SPANISH || underTree(level, target))) {
            level.setBlock(target, defaultBlockState(), 3);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
            InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (type == Type.EMBER && !level.isClientSide()) {
            entity.igniteForSeconds(3.0F);
        }
    }

    /** Nothing without shears: see PlantDrops. */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    private static String id(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }
}
