package fr.sorcellerie;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Acts like bone meal, but mutates wheat into one of the mod crops. */
public class MutandisItem extends Item {
    public MutandisItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        String id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString();
        if (id.equals("minecraft:wheat")) {
            if (!level.isClientSide()) {
                List<Block> results = List.of(Sorcellerie.BELLADONNA_CROP.get(), Sorcellerie.MANDRAKE_CROP.get(),
                        Sorcellerie.WATER_ARTICHOKE_CROP.get(), Sorcellerie.SNOWBELL_CROP.get(),
                        Sorcellerie.WOLFSBANE_CROP.get(), Sorcellerie.WORMWOOD_CROP.get());
                // Only crops that can live here (water, cold...).
                List<Block> possible = results.stream()
                        .filter(block -> block.defaultBlockState().canSurvive(level, pos))
                        .toList();
                if (!possible.isEmpty()) {
                    Block result = possible.get(level.getRandom().nextInt(possible.size()));
                    level.setBlock(pos, result.defaultBlockState(), 3);
                    context.getItemInHand().consume(1, context.getPlayer());
                }
            }
            return InteractionResult.SUCCESS;
        }
        // Grass becomes a Grassper.
        if (id.equals("minecraft:short_grass")) {
            if (!level.isClientSide()) {
                level.setBlock(pos, ModMachines.GRASSPER.get().defaultBlockState(), 3);
                context.getItemInHand().consume(1, context.getPlayer());
            }
            return InteractionResult.SUCCESS;
        }
        // Vines growing on wood become Spanish Moss.
        if (id.equals("minecraft:vine")) {
            BlockState vine = level.getBlockState(pos);
            for (Direction side : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                BooleanProperty attached = switch (side) {
                    case NORTH -> BlockStateProperties.NORTH;
                    case SOUTH -> BlockStateProperties.SOUTH;
                    case EAST -> BlockStateProperties.EAST;
                    default -> BlockStateProperties.WEST;
                };
                if (vine.getValue(attached) && SpanishMossBlock.isWood(level.getBlockState(pos.relative(side)))) {
                    if (!level.isClientSide()) {
                        level.setBlock(pos, ModPlants.SPANISH_MOSS.get().defaultBlockState()
                                .setValue(SpanishMossBlock.FACING, side), 3);
                        context.getItemInHand().consume(1, context.getPlayer());
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        BlockPos below = pos.below();
        String ground = BuiltInRegistries.BLOCK.getKey(level.getBlockState(below).getBlock()).toString();
        boolean vanillaSapling = id.startsWith("minecraft:")
                && (id.endsWith("_sapling") || id.equals("minecraft:mangrove_propagule"));
        boolean mutableMoss = id.equals("sorcellerie:spanish_moss")
                && (ground.equals("minecraft:netherrack") || ground.equals("minecraft:stone"))
                && level.getRawBrightness(pos, 0) < 8;
        if (vanillaSapling || mutableMoss || id.equals("sorcellerie:ember_moss")) {
            if (!level.isClientSide()) {
                Block result;
                if (vanillaSapling) {
                    List<Block> saplings = List.of(ModPlants.ROWAN_SAPLING.get(), ModPlants.ALDER_SAPLING.get(),
                            ModPlants.HAWTHORN_SAPLING.get(), ModPlants.CRITTER_SNARE.get());
                    result = saplings.get(level.getRandom().nextInt(saplings.size()));
                } else {
                    result = mutableMoss ? ModPlants.EMBER_MOSS.get() : ModPlants.GLINTWEED.get();
                }
                level.setBlock(pos, result.defaultBlockState(), 3);
                context.getItemInHand().consume(1, context.getPlayer());
            }
            return InteractionResult.SUCCESS;
        }
        if (BoneMealItem.applyBonemeal(context.getItemInHand(), level, pos, context.getPlayer())) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
