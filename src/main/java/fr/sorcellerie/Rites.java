package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

/** Section 5: circle detection and rites. */
final class Rites {
    static void start(ServerLevel level, BlockPos heart, ServerPlayer player) {
        boolean smallWhite = circle(level, heart, 1, ModRituals.WHITE_GLYPH.get());
        boolean mediumRed = circle(level, heart, 2, ModRituals.RED_GLYPH.get());
        // Ingredients are the items lying inside the circle.
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(heart).inflate(5, 1, 5));

        ItemEntity whiff = find(items, "sorcellerie:jar_of_whiff_of_magic");
        ItemEntity luck = find(items, "sorcellerie:jar_of_drop_of_luck");
        if (whiff != null && luck != null) {
            if (!smallWhite || !mediumRed) {
                tell(player, "message.sorcellerie.rite.circle");
            } else if (altarPower(level, heart) < 3000) {
                tell(player, "message.sorcellerie.rite.power");
            } else {
                take(whiff);
                take(luck);
                level.getServer().getCommands().performPrefixedCommand(
                        level.getServer().createCommandSourceStack().withSuppressedOutput(), "time set night");
                success(level, heart, player);
            }
            return;
        }

        ItemEntity taglock = find(items, "sorcellerie:bound_taglock_kit");
        ItemEntity poppet = find(items, "sorcellerie:poppet");
        if (taglock != null && poppet != null) {
            if (!smallWhite) {
                tell(player, "message.sorcellerie.rite.circle");
                return;
            }
            ItemStack bound = new ItemStack(poppet.getItem().getItem());
            TaglockItem.bind(bound, TaglockItem.read(taglock.getItem(), "target"),
                    TaglockItem.read(taglock.getItem(), "target_name"));
            take(taglock);
            take(poppet);
            Block.popResource(level, heart, bound);
            success(level, heart, player);
            return;
        }
        tell(player, "message.sorcellerie.rite.unknown");
    }

    /**
     * Shapes: small = rows of 3 at distance 2; medium = rows of 5 at distance 4 plus corners;
     * large = rows of 7 at distance 6 plus double corners.
     */
    private static boolean circle(ServerLevel level, BlockPos heart, int size, Block glyph) {
        int distance = size * 2;
        int half = size;
        List<BlockPos> positions = new ArrayList<>();
        for (int i = -half; i <= half; i++) {
            positions.add(heart.offset(i, 0, -distance));
            positions.add(heart.offset(i, 0, distance));
            positions.add(heart.offset(-distance, 0, i));
            positions.add(heart.offset(distance, 0, i));
        }
        int[][] corners = size == 1 ? new int[0][] : size == 2 ? new int[][] {{3, 3}} : new int[][] {{4, 5}, {5, 4}};
        for (int[] corner : corners) {
            positions.add(heart.offset(corner[0], 0, corner[1]));
            positions.add(heart.offset(-corner[0], 0, corner[1]));
            positions.add(heart.offset(corner[0], 0, -corner[1]));
            positions.add(heart.offset(-corner[0], 0, -corner[1]));
        }
        return positions.stream().allMatch(pos -> level.getBlockState(pos).is(glyph));
    }

    /** Power of the first complete altar within 14 blocks, or 0. */
    private static int altarPower(ServerLevel level, BlockPos centre) {
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-14, -14, -14), centre.offset(14, 14, 14))) {
            if (level.getBlockState(pos).is(Sorcellerie.ALTAR.get())) {
                List<BlockPos> altar = AltarBlock.findStructure(level, pos.immutable());
                if (altar != null && altar.stream()
                        .allMatch(p -> level.getBlockState(p).getValue(AltarBlock.CARPET) != 0)) {
                    return AltarPower.compute(level, altar).total();
                }
            }
        }
        return 0;
    }

    private static ItemEntity find(List<ItemEntity> items, String id) {
        for (ItemEntity entity : items) {
            if (BuiltInRegistries.ITEM.getKey(entity.getItem().getItem()).toString().equals(id)) {
                return entity;
            }
        }
        return null;
    }

    private static void take(ItemEntity entity) {
        ItemStack stack = entity.getItem().copy();
        stack.shrink(1);
        if (stack.isEmpty()) {
            entity.discard();
        } else {
            entity.setItem(stack);
        }
    }

    private static void success(ServerLevel level, BlockPos heart, ServerPlayer player) {
        level.sendParticles(ParticleTypes.WITCH, heart.getX() + 0.5, heart.getY() + 0.5, heart.getZ() + 0.5,
                80, 1.5, 0.5, 1.5, 0.05);
        tell(player, "message.sorcellerie.rite.success");
    }

    private static void tell(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable(key));
    }

    private Rites() {}
}
