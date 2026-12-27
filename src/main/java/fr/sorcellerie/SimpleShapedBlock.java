package fr.sorcellerie;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Small altar ornament that drops itself. An empty chalice on an altar can also be filled. */
public class SimpleShapedBlock extends Block {
    private final VoxelShape shape;

    public SimpleShapedBlock(Properties properties, VoxelShape shape) {
        super(properties);
        this.shape = shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    /** Redstone in the main hand + water bucket in the off hand. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack water = player.getOffhandItem();
        if (!state.is(Sorcellerie.CHALICE.get())
                || hand != InteractionHand.MAIN_HAND
                || !level.getBlockState(pos.below()).is(Sorcellerie.ALTAR.get())
                || !itemId(stack).equals("minecraft:redstone")
                || !itemId(water).equals("minecraft:water_bucket")) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, Sorcellerie.FILLED_CHALICE.get().defaultBlockState(), 3);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                ItemStack bucket = new ItemStack(BuiltInRegistries.ITEM.getValue(
                        net.minecraft.resources.Identifier.withDefaultNamespace("bucket")));
                player.setItemInHand(InteractionHand.OFF_HAND, bucket);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }
}
