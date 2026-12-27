package fr.sorcellerie;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Right-click a living entity with the empty kit to sample it. */
public class TaglockItem extends Item {
    public TaglockItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity,
            InteractionHand hand) {
        if (!player.level().isClientSide()) {
            ItemStack bound = new ItemStack(ModRituals.BOUND_TAGLOCK_KIT.get());
            bind(bound, entity.getStringUUID(), entity.getName().getString());
            if (entity instanceof Player) {
                CustomData.update(DataComponents.CUSTOM_DATA, bound, tag -> tag.putString("player", "true"));
            }
            stack.consume(1, player);
            if (!player.addItem(bound)) {
                net.minecraft.world.level.block.Block.popResource(player.level(), player.blockPosition(), bound);
            }
        }
        return InteractionResult.SUCCESS;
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
