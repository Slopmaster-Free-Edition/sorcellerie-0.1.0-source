package fr.sorcellerie;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Samples a creature (right-click), a bed's last sleeper, or yourself (sneak + right-click in the air). */
public class TaglockItem extends Item {
    public TaglockItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity,
            InteractionHand hand) {
        if (!player.level().isClientSide()) {
            fill(stack, player, entity);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            fill(player.getItemInHand(hand), player, player);
        }
        return InteractionResult.SUCCESS;
    }

    /** Runs before the bed itself, so that the player does not fall asleep. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        String id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(context.getClickedPos()).getBlock()).getPath();
        if (!id.endsWith("_bed")) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer user) {
            ServerPlayer sleeper = BedMemory.lastSleeper(user, context.getClickedPos());
            if (sleeper == null) {
                user.sendSystemMessage(Component.translatable("message.sorcellerie.taglock.nobody"));
            } else {
                fill(stack, user, sleeper);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static void fill(ItemStack stack, Player user, LivingEntity target) {
        ItemStack bound = new ItemStack(ModRituals.BOUND_TAGLOCK_KIT.get());
        bind(bound, target.getStringUUID(), target.getName().getString());
        if (target instanceof Player) {
            CustomData.update(DataComponents.CUSTOM_DATA, bound, tag -> tag.putString("player", "true"));
        }
        stack.consume(1, user);
        if (!user.addItem(bound)) {
            Block.popResource(user.level(), user.blockPosition(), bound);
        }
    }

    static void bind(ItemStack stack, String uuid, String name) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putString("target", uuid);
            tag.putString("target_name", name);
        });
        stack.set(DataComponents.CUSTOM_NAME,
                Component.translatable("item.sorcellerie.bound_to", stack.getItem().getName(stack), name));
    }

    static String read(ItemStack stack, String key) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(key, "");
    }
}
