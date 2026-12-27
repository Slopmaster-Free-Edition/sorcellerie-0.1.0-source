package fr.sorcellerie;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class ModDoorBlock extends DoorBlock {
    public ModDoorBlock(Properties properties) {
        super(BlockSetType.OAK, properties);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? List.of(new ItemStack(this)) : List.of();
    }
}
