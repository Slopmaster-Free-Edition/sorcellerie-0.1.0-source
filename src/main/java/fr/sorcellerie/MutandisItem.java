package fr.sorcellerie;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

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
        if (BoneMealItem.applyBonemeal(context.getItemInHand(), level, pos, context.getPlayer())) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
