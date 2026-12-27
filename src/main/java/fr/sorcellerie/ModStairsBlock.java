package fr.sorcellerie;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

public class ModStairsBlock extends StairBlock {
    public ModStairsBlock(BlockState base, Properties properties) {
        super(base, properties);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }
}
