package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/** Ingredients are thrown in one by one, in the exact order of the recipe. */
public class KettleBlockEntity extends BlockEntity {
    record Recipe(List<String> steps, String result, int count) {}

    static final List<Recipe> RECIPES = List.of(
            new Recipe(List.of("minecraft:lava_bucket", "minecraft:redstone", "minecraft:glowstone_dust",
                    "minecraft:quartz", "minecraft:stone"), "sorcellerie:attuned_stone", 1),
            new Recipe(List.of("minecraft:gold_ingot", "minecraft:gold_ingot", "minecraft:gold_ingot"),
                    "sorcellerie:chalice", 1),
            new Recipe(List.of("sorcellerie:ritual_chalk", "sorcellerie:jar_of_spirit_of_otherworld",
                    "sorcellerie:mandrake_root"), "sorcellerie:otherworld_chalk", 1),
            new Recipe(List.of("sorcellerie:ritual_chalk", "minecraft:nether_wart", "sorcellerie:jar_of_tear_of_the_goddess",
                    "minecraft:blaze_powder"), "sorcellerie:nether_chalk", 1),
            new Recipe(List.of("sorcellerie:nether_chalk", "sorcellerie:demon_heart", "sorcellerie:jar_of_focused_will",
                    "minecraft:gold_ingot"), "sorcellerie:infernal_chalk", 1));

    private String thrown = "";
    private String result = "";
    private int cooldown;

    public KettleBlockEntity(BlockPos pos, BlockState state) {
        super(ModMachines.KETTLE_ENTITY.get(), pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("thrown", thrown);
        output.putString("result", result);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        thrown = input.getStringOr("thrown", "");
        result = input.getStringOr("result", "");
    }

    InteractionResult use(ItemStack stack, Player player, InteractionHand hand) {
        int content = getBlockState().getValue(KettleBlock.CONTENT);
        String item = stack.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (content == 0 && item.equals("minecraft:water_bucket")) {
            if (!level.isClientSide()) {
                setContent(1);
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(BuiltInRegistries.ITEM.getValue(
                            Identifier.withDefaultNamespace("bucket"))));
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (content == 3 && (item.isEmpty() || item.equals("minecraft:glass_bottle"))) {
            if (!level.isClientSide()) {
                for (Recipe recipe : RECIPES) {
                    if (recipe.result().equals(result)) {
                        Block.popResource(level, worldPosition.above(), new ItemStack(
                                BuiltInRegistries.ITEM.getValue(Identifier.parse(result)), recipe.count()));
                    }
                }
                reset();
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    void tick() {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        int content = getBlockState().getValue(KettleBlock.CONTENT);
        if (content == 0 || !heated()) {
            return;
        }
        double x = worldPosition.getX() + 0.5;
        double z = worldPosition.getZ() + 0.5;
        if (server.getGameTime() % 10 == 0) {
            server.sendParticles(ParticleTypes.CLOUD, x, worldPosition.getY() + 0.9, z, 1, 0.15, 0.0, 0.15, 0.01);
        }
        if (content == 3 || cooldown-- > 0) {
            return;
        }
        AABB inside = new AABB(worldPosition);
        for (ItemEntity entity : server.getEntitiesOfClass(ItemEntity.class, inside)) {
            ItemStack stack = entity.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            stack.shrink(1);
            if (stack.isEmpty()) {
                entity.discard();
            } else {
                entity.setItem(stack.copy());
            }
            cooldown = 20;
            accept(server, id);
            return;
        }
    }

    private void accept(ServerLevel server, String id) {
        List<String> steps = new ArrayList<>();
        if (!thrown.isEmpty()) {
            steps.addAll(List.of(thrown.split(",")));
        }
        steps.add(id);
        if (!MachineBlockEntity.altarNear(server, worldPosition)) {
            fail(server, steps.size(), "message.sorcellerie.kettle.no_power");
            return;
        }
        for (Recipe recipe : RECIPES) {
            if (recipe.steps().size() >= steps.size() && recipe.steps().subList(0, steps.size()).equals(steps)) {
                server.sendParticles(ParticleTypes.WITCH, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                        worldPosition.getZ() + 0.5, 20, 0.2, 0.2, 0.2, 0.05);
                if (recipe.steps().size() == steps.size()) {
                    thrown = "";
                    result = recipe.result();
                    setContent(3);
                } else {
                    thrown = String.join(",", steps);
                    setContent(2);
                }
                setChanged();
                return;
            }
        }
        fail(server, steps.size(), "message.sorcellerie.kettle.fizzle");
    }

    /** Everything thrown in turns into ash. */
    private void fail(ServerLevel server, int count, String message) {
        Block.popResource(server, worldPosition.above(), new ItemStack(
                BuiltInRegistries.ITEM.getValue(Identifier.parse("sorcellerie:wood_ash")), count));
        for (Player player : server.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(8))) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable(message));
            }
        }
        reset();
    }

    private void reset() {
        thrown = "";
        result = "";
        setContent(0);
        setChanged();
    }

    private void setContent(int content) {
        level.setBlock(worldPosition, getBlockState().setValue(KettleBlock.CONTENT, content), 3);
    }

    private boolean heated() {
        String below = BuiltInRegistries.BLOCK.getKey(level.getBlockState(worldPosition.below()).getBlock()).toString();
        return below.equals("minecraft:fire") || below.equals("minecraft:soul_fire") || below.equals("minecraft:lava")
                || below.equals("minecraft:magma_block") || below.equals("minecraft:campfire")
                || below.equals("minecraft:soul_campfire");
    }
}
