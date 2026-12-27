package fr.sorcellerie;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Belladonna seeds (hoe) and Mandrake seeds from grass. */
public final class GrassDrops {
    private static final float CHANCE = 0.05F;

    public static void onBlockDrops(BlockDropsEvent event) {
        String id = BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()).toString();
        if (!(event.getBreaker() instanceof Player)
                || !(id.equals("minecraft:short_grass") || id.equals("minecraft:tall_grass"))) {
            return;
        }
        String tool = BuiltInRegistries.ITEM.getKey(event.getTool().getItem()).toString();
        if (tool.endsWith("_hoe") && event.getLevel().getRandom().nextFloat() < CHANCE) {
            add(event, Sorcellerie.BELLADONNA_SEEDS.get());
        }
        if (event.getLevel().getRandom().nextFloat() < CHANCE) {
            add(event, Sorcellerie.MANDRAKE_SEEDS.get());
        }
    }

    private static void add(BlockDropsEvent event, ItemLike item) {
        BlockPos pos = event.getPos();
        event.getDrops().add(new ItemEntity(event.getLevel(),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(item)));
    }

    private GrassDrops() {}
}
