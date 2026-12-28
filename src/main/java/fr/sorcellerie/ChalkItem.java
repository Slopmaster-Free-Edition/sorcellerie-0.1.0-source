package fr.sorcellerie;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Draws a glyph on top of a block. Only the gold chalk draws the heart (centre) glyph. */
public class ChalkItem extends Item {
    private final Supplier<GlyphBlock> glyph;
    private final boolean stoneOrDirtOnly;

    public ChalkItem(Properties properties, Supplier<GlyphBlock> glyph, boolean stoneOrDirtOnly) {
        super(properties);
        this.glyph = glyph;
        this.stoneOrDirtOnly = stoneOrDirtOnly;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos ground = context.getClickedPos();
        BlockPos pos = ground.above();
        Player player = context.getPlayer();
        if (context.getClickedFace() != Direction.UP || !level.getBlockState(pos).isAir()) {
            return InteractionResult.PASS;
        }
        BlockState state = glyph.get().defaultBlockState()
                .setValue(GlyphBlock.HEART, glyph.get() == ModRituals.GOLD_GLYPH.get());
        if (!state.canSurvive(level, pos) || stoneOrDirtOnly && !isStoneOrDirt(level.getBlockState(ground))) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state, 3);
            if (player != null) {
                context.getItemInHand().hurtAndBreak(1, player,
                        context.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isStoneOrDirt(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return id.contains("stone") || id.contains("dirt") || id.contains("deepslate") || id.contains("granite")
                || id.contains("diorite") || id.contains("andesite") || id.contains("tuff")
                || id.equals("grass_block") || id.equals("podzol") || id.equals("mycelium") || id.equals("farmland");
    }
}
