package fr.sorcellerie;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Shears give the moss or the leaf block itself. */
public final class PlantDrops {
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getState().getBlock() instanceof MossBlock
                || event.getState().getBlock() instanceof SpanishMossBlock
                || event.getState().getBlock() instanceof TreeLeavesBlock)) {
            return;
        }
        if (!BuiltInRegistries.ITEM.getKey(event.getTool().getItem()).toString().equals("minecraft:shears")) {
            return;
        }
        BlockPos pos = event.getPos();
        event.getDrops().clear();
        event.getDrops().add(new ItemEntity(event.getLevel(), pos.getX() + 0.5, pos.getY() + 0.5,
                pos.getZ() + 0.5, new ItemStack(event.getState().getBlock())));
    }

    private PlantDrops() {}
}
