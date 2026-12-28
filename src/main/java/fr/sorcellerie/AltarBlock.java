package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

public class AltarBlock extends Block {
    /** 0 = bare altar, 1..16 = carpet colour (index in COLORS + 1). */
    public static final IntegerProperty CARPET = IntegerProperty.create("carpet", 0, 16);

    private static final List<String> COLORS = List.of(
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");

    /** True when the carpet continues on that side. */
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    public AltarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CARPET, 0).setValue(NORTH, false)
                .setValue(SOUTH, false).setValue(EAST, false).setValue(WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CARPET, NORTH, SOUTH, EAST, WEST);
    }

    private BlockState connect(BlockState state, LevelReader level, BlockPos pos) {
        return state.setValue(NORTH, carpeted(level.getBlockState(pos.north())))
                .setValue(SOUTH, carpeted(level.getBlockState(pos.south())))
                .setValue(EAST, carpeted(level.getBlockState(pos.east())))
                .setValue(WEST, carpeted(level.getBlockState(pos.west())));
    }

    private boolean carpeted(BlockState state) {
        return state.is(this) && state.getValue(CARPET) != 0;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return connect(state, level, pos);
    }

    /** Right-click on the top face with a carpet dresses one altar block. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        int carpet = carpetIndex(stack);
        if (carpet == 0 || state.getValue(CARPET) != 0 || hit.getDirection() != Direction.UP) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (findStructure(level, pos) == null) {
            tell(level, player, Component.translatable("message.sorcellerie.altar.incomplete"));
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, connect(state.setValue(CARPET, carpet), level, pos), 3);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    /** Right-click with an empty hand shows the altar power. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        // Let held items (torch, candle, skull, chalice...) be placed on top of the altar.
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            List<BlockPos> altar = findStructure(level, pos);
            if (altar == null) {
                tell(level, player, Component.translatable("message.sorcellerie.altar.incomplete"));
            } else if (altar.stream().anyMatch(p -> level.getBlockState(p).getValue(CARPET) == 0)) {
                tell(level, player, Component.translatable("message.sorcellerie.altar.no_carpet"));
            } else {
                AltarPower.Result r = AltarPower.compute(level, altar);
                tell(level, player, Component.translatable("message.sorcellerie.altar.power",
                        r.total(), r.nature(), r.bonus(), r.multiplier()));
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Returns the 6 positions of a 2x3 horizontal altar, or null if the shape is wrong. */
    static List<BlockPos> findStructure(Level level, BlockPos start) {
        List<BlockPos> found = new ArrayList<>();
        found.add(start.immutable());
        for (int i = 0; i < found.size() && found.size() <= 6; i++) {
            for (Direction direction : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                BlockPos next = found.get(i).relative(direction);
                if (!found.contains(next) && level.getBlockState(next).is(Sorcellerie.ALTAR.get())) {
                    found.add(next);
                }
            }
        }
        if (found.size() != 6) {
            return null;
        }
        int width = found.stream().mapToInt(BlockPos::getX).max().getAsInt()
                - found.stream().mapToInt(BlockPos::getX).min().getAsInt() + 1;
        int depth = found.stream().mapToInt(BlockPos::getZ).max().getAsInt()
                - found.stream().mapToInt(BlockPos::getZ).min().getAsInt() + 1;
        return (width == 2 && depth == 3) || (width == 3 && depth == 2) ? found : null;
    }

    private static int carpetIndex(ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        for (int i = 0; i < COLORS.size(); i++) {
            if (id.equals("minecraft:" + COLORS.get(i) + "_carpet")) {
                return i + 1;
            }
        }
        return 0;
    }

    private static void tell(Level level, Player player, Component message) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(message);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this));
        int carpet = state.getValue(CARPET);
        if (carpet > 0) {
            Identifier id = Identifier.withDefaultNamespace(COLORS.get(carpet - 1) + "_carpet");
            drops.add(new ItemStack(BuiltInRegistries.ITEM.getValue(id)));
        }
        return drops;
    }
}
