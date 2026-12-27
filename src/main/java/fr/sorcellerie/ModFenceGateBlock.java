package fr.sorcellerie;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.state.properties.WoodType;

public class ModFenceGateBlock extends FenceGateBlock {
    public ModFenceGateBlock(Properties properties) {
        super(WoodType.OAK, properties);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }
}
