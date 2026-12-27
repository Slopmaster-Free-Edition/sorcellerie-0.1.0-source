package fr.sorcellerie;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;

/** Captures one bat or frog. The animal is released when the snare is broken. */
public class CritterSnareBlock extends Block {
    /** 0 = empty, 1 = bat, 2 = frog. */
    public static final IntegerProperty CAPTURED = IntegerProperty.create("captured", 0, 2);

    public CritterSnareBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CAPTURED, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CAPTURED);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
            InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (level.isClientSide() || !entity.isAlive() || level.getBlockState(pos).getValue(CAPTURED) != 0) {
            return;
        }
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        int captured = id.equals("minecraft:bat") ? 1 : id.equals("minecraft:frog") ? 2 : 0;
        if (captured != 0) {
            entity.discard();
            level.setBlock(pos, state.setValue(CAPTURED, captured), 3);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }
}
