package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** 27 slots shown with the vanilla 3-row chest screen (slot numbers 0-26, left to right). */
public class MachineBlockEntity extends BaseContainerBlockEntity {
    private static final int SIZE = 27;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int progress;
    private int litTime;
    private int litDuration;
    private boolean altarBoost;
    private int altarTimer;

    /** Sent to the open screen. */
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index == 0) {
                return progress;
            }
            if (index == 1) {
                return duration();
            }
            // Flame: remaining burn time on a scale of 1000.
            return litDuration == 0 ? 0 : (int) (litTime * 1000L / litDuration);
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    private int duration() {
        if (getBlockState().getBlock() instanceof MachineBlock block) {
            if (block.kind == MachineBlock.Kind.SPINNING_WHEEL) {
                return 100;
            }
            // A nearby altar doubles the speed of the distillery.
            if (block.kind == MachineBlock.Kind.DISTILLERY && altarBoost) {
                return 100;
            }
        }
        return 200;
    }

    static boolean accepts(MachineBlock.Kind kind, int slot, ItemStack stack) {
        if (kind == MachineBlock.Kind.OVEN) {
            if (slot == 0) {
                return stack.is(ItemTags.LOGS) || stack.is(ItemTags.SAPLINGS) || id(stack).equals("minecraft:calcite");
            }
            if (slot == 18) {
                return stack.has(DataComponents.COOKING_FUEL);
            }
            return id(stack).equals("sorcellerie:clay_jar");
        }
        return kind != MachineBlock.Kind.DISTILLERY || slot != 18 || id(stack).equals("sorcellerie:clay_jar");
    }

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModMachines.MACHINE_ENTITY.get(), pos, state);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> newItems) {
        items = newItems;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        MachineBlock.Kind kind = ((MachineBlock) getBlockState().getBlock()).kind;
        return new MachineMenu(ModMachines.menu(kind), containerId, inventory, kind, this, data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("progress", progress);
        output.putInt("lit_time", litTime);
        output.putInt("lit_duration", litDuration);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        progress = input.getIntOr("progress", 0);
        litTime = input.getIntOr("lit_time", 0);
        litDuration = input.getIntOr("lit_duration", 0);
    }

    void tick() {
        if (!(getBlockState().getBlock() instanceof MachineBlock block)) {
            return;
        }
        switch (block.kind) {
            case OVEN -> tickOven();
            case DISTILLERY -> tickRecipes(MachineRecipes.DISTILLING, new int[] {1, 2, 3},
                    new int[] {7, 8, 16, 17}, true);
            case SPINNING_WHEEL -> tickRecipes(MachineRecipes.SPINNING, new int[] {1, 9, 11, 19},
                    new int[] {10}, false);
            default -> { }
        }
    }

    /** Input 0, fuel 18, jars 26, ash 13, fume 16. Fuel burns like in a furnace. */
    private void tickOven() {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (litTime > 0) {
            litTime--;
        }
        ItemStack input = items.get(0);
        String tree = null;
        for (String name : new String[] {"rowan", "alder", "hawthorn"}) {
            if (id(input).startsWith("sorcellerie:" + name)) {
                tree = name;
            }
        }
        String ash = "sorcellerie:" + (tree == null ? "wood_ash" : tree + "_wood_ash");
        boolean calcite = id(input).equals("minecraft:calcite");
        if (calcite) {
            ash = "sorcellerie:quicklime";
        }
        if (!(calcite || input.is(ItemTags.LOGS) || input.is(ItemTags.SAPLINGS)) || !fits(13, ash)) {
            progress = 0;
            return;
        }
        if (litTime == 0 && !light(server)) {
            progress = Math.max(0, progress - 2);
            return;
        }
        if (++progress < 200) {
            return;
        }
        progress = 0;
        input.shrink(1);
        insert(13, ash);
        if (tree != null) {
            String fume = "sorcellerie:jar_of_" + (tree.equals("rowan") ? "foul_fume"
                    : tree.equals("alder") ? "whiff_of_magic" : "odor_of_purity");
            if (id(items.get(26)).equals("sorcellerie:clay_jar") && fits(16, fume)
                    && level.getRandom().nextFloat() < captureChance()) {
                items.get(26).shrink(1);
                insert(16, fume);
            }
        }
        setChanged();
    }

    /** Burns one fuel item. */
    private boolean light(ServerLevel server) {
        ItemStack fuel = items.get(18);
        if (fuel.isEmpty()) {
            return false;
        }
        int ticks = FuelProbe.burnTicks(server, worldPosition, fuel);
        if (ticks <= 0) {
            return false;
        }
        litTime = ticks;
        litDuration = ticks;
        boolean lava = id(fuel).equals("minecraft:lava_bucket");
        fuel.shrink(1);
        if (lava) {
            items.set(18, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:bucket"))));
        }
        setChanged();
        return true;
    }

    private float captureChance() {
        int funnels = 0;
        int filtered = 0;
        for (Direction side : new Direction[] {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockState state = level.getBlockState(worldPosition.relative(side));
            if (state.is(ModMachines.FUME_FUNNEL.get())) {
                funnels++;
            } else if (state.is(ModMachines.FILTERED_FUME_FUNNEL.get())) {
                funnels++;
                filtered++;
            }
        }
        if (filtered >= 2) {
            return 1.0F;
        }
        return funnels >= 2 ? 0.8F : funnels == 1 ? 0.5F : 0.25F;
    }

    /** The distillery jar slot is 18. */
    private void tickRecipes(List<MachineRecipes.Recipe> recipes, int[] inputs, int[] outputs,
            boolean distillery) {
        MachineRecipes.Recipe recipe = find(recipes, inputs);
        if (recipe == null) {
            progress = 0;
            return;
        }
        if (distillery) {
            if (altarTimer-- <= 0) {
                altarTimer = 40;
                altarBoost = altarNear(level, worldPosition);
            }
            long jars = recipe.outputs().stream().filter(o -> o.startsWith("sorcellerie:jar_of_")).count();
            if (jars > 0 && (!id(items.get(18)).equals("sorcellerie:clay_jar")
                    || items.get(18).getCount() < jars)) {
                progress = 0;
                return;
            }
        }
        // Every output needs its own room.
        List<Integer> used = new ArrayList<>();
        for (String out : recipe.outputs()) {
            for (int slot : outputs) {
                if (!used.contains(slot) && fits(slot, out)) {
                    used.add(slot);
                    break;
                }
            }
        }
        if (used.size() != recipe.outputs().size()) {
            progress = 0;
            return;
        }
        if (++progress < duration()) {
            return;
        }
        progress = 0;
        for (Map.Entry<String, Integer> need : recipe.inputs().entrySet()) {
            int left = need.getValue();
            for (int slot : inputs) {
                if (left > 0 && key(items.get(slot)).equals(need.getKey())) {
                    int taken = Math.min(left, items.get(slot).getCount());
                    items.get(slot).shrink(taken);
                    left -= taken;
                }
            }
        }
        for (int i = 0; i < used.size(); i++) {
            insert(used.get(i), recipe.outputs().get(i));
            if (distillery && recipe.outputs().get(i).startsWith("sorcellerie:jar_of_")) {
                items.get(18).shrink(1);
            }
        }
        setChanged();
    }

    private MachineRecipes.Recipe find(List<MachineRecipes.Recipe> recipes, int[] inputs) {
        Map<String, Integer> present = new java.util.HashMap<>();
        for (int slot : inputs) {
            if (!items.get(slot).isEmpty()) {
                present.merge(key(items.get(slot)), items.get(slot).getCount(), Integer::sum);
            }
        }
        for (MachineRecipes.Recipe recipe : recipes) {
            if (present.keySet().equals(recipe.inputs().keySet()) && recipe.inputs().entrySet().stream()
                    .allMatch(e -> present.get(e.getKey()) >= e.getValue())) {
                return recipe;
            }
        }
        return null;
    }

    /** A complete altar (6 carpeted blocks) within 14 blocks. */
    static boolean altarNear(Level level, BlockPos centre) {
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-14, -14, -14), centre.offset(14, 14, 14))) {
            if (level.getBlockState(pos).is(Sorcellerie.ALTAR.get())) {
                List<BlockPos> altar = AltarBlock.findStructure(level, pos.immutable());
                if (altar != null && altar.stream()
                        .allMatch(p -> level.getBlockState(p).getValue(AltarBlock.CARPET) != 0)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean fits(int slot, String item) {
        ItemStack there = items.get(slot);
        return there.isEmpty() || id(there).equals(item) && there.getCount() < there.getMaxStackSize();
    }

    private void insert(int slot, String item) {
        if (items.get(slot).isEmpty()) {
            items.set(slot, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(item))));
        } else {
            items.get(slot).grow(1);
        }
    }

    /** Ingredient name: a taglock filled on a player has its own name. */
    private static String key(ItemStack stack) {
        String id = id(stack);
        return id.equals("sorcellerie:bound_taglock_kit") && TaglockItem.read(stack, "player").equals("true")
                ? "sorcellerie:player_taglock" : id;
    }

    private static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }
}
