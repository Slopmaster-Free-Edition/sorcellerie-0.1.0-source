package fr.sorcellerie;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;

/** Asks the vanilla furnace how long a fuel burns, so the oven accepts exactly the same fuels. */
final class FuelProbe extends FurnaceBlockEntity {
    private FuelProbe(BlockPos pos) {
        super(pos, Blocks.FURNACE.defaultBlockState());
    }

    static int burnTicks(ServerLevel level, BlockPos pos, ItemStack fuel) {
        FuelProbe probe = new FuelProbe(pos);
        probe.setLevel(level);
        return probe.getBurnDuration(level, fuel);
    }
}
