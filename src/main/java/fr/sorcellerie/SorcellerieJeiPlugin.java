package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Shows the machine recipes in JEI. Only loaded when JEI is installed. */
@JeiPlugin
public class SorcellerieJeiPlugin implements IModPlugin {
    /** One list of possible stacks per slot. */
    public record Display(List<List<ItemStack>> inputs, List<ItemStack> outputs) {}

    private static final IRecipeType<Display> OVEN = type("oven");
    private static final IRecipeType<Display> DISTILLERY = type("distilling");
    private static final IRecipeType<Display> SPINNING = type("spinning");
    private static final IRecipeType<Display> KETTLE = type("kettle");

    private static IRecipeType<Display> type(String name) {
        return IRecipeType.create(Sorcellerie.MODID, name, Display.class);
    }

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(Sorcellerie.MODID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new Category(OVEN, ModMachines.WITCHES_OVEN.get(), gui),
                new Category(DISTILLERY, ModMachines.DISTILLERY.get(), gui),
                new Category(SPINNING, ModMachines.SPINNING_WHEEL.get(), gui),
                new Category(KETTLE, ModMachines.KETTLE.get(), gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(OVEN, oven());
        registration.addRecipes(DISTILLERY, machine(MachineRecipes.DISTILLING, true));
        registration.addRecipes(SPINNING, machine(MachineRecipes.SPINNING, false));
        List<Display> kettle = new ArrayList<>();
        for (KettleBlockEntity.Recipe recipe : KettleBlockEntity.RECIPES) {
            // Slots are in throwing order.
            kettle.add(new Display(recipe.steps().stream().map(id -> List.of(stack(id, 1))).toList(),
                    List.of(stack(recipe.result(), recipe.count()))));
        }
        registration.addRecipes(KETTLE, kettle);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(OVEN, ModMachines.WITCHES_OVEN.get());
        registration.addCraftingStation(DISTILLERY, ModMachines.DISTILLERY.get());
        registration.addCraftingStation(SPINNING, ModMachines.SPINNING_WHEEL.get());
        registration.addCraftingStation(KETTLE, ModMachines.KETTLE.get());
    }

    private static List<Display> machine(List<MachineRecipes.Recipe> recipes, boolean jars) {
        List<Display> displays = new ArrayList<>();
        for (MachineRecipes.Recipe recipe : recipes) {
            List<List<ItemStack>> inputs = new ArrayList<>();
            for (Map.Entry<String, Integer> input : recipe.inputs().entrySet()) {
                inputs.add(List.of(stack(input.getKey(), input.getValue())));
            }
            int needed = (int) recipe.outputs().stream().filter(o -> o.startsWith("sorcellerie:jar_of_")).count();
            if (jars && needed > 0) {
                inputs.add(List.of(stack("sorcellerie:clay_jar", needed)));
            }
            displays.add(new Display(inputs, recipe.outputs().stream().map(id -> stack(id, 1)).toList()));
        }
        return displays;
    }

    private static List<Display> oven() {
        List<ItemStack> fuel = List.of(stack("minecraft:coal", 1), stack("minecraft:charcoal", 1));
        List<Display> displays = new ArrayList<>();
        List<ItemStack> vanilla = new ArrayList<>();
        for (String wood : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "cherry",
                "pale_oak"}) {
            vanilla.add(stack("minecraft:" + wood + "_log", 1));
            vanilla.add(stack("minecraft:" + wood + "_sapling", 1));
        }
        displays.add(new Display(List.of(vanilla, fuel), List.of(stack("sorcellerie:wood_ash", 1))));
        displays.add(new Display(List.of(List.of(stack("minecraft:calcite", 1)), fuel),
                List.of(stack("sorcellerie:quicklime", 1))));
        String[][] trees = {{"rowan", "foul_fume"}, {"alder", "whiff_of_magic"}, {"hawthorn", "odor_of_purity"}};
        for (String[] tree : trees) {
            displays.add(new Display(
                    List.of(List.of(stack("sorcellerie:" + tree[0] + "_log", 1),
                            stack("sorcellerie:" + tree[0] + "_sapling", 1)), fuel,
                            List.of(stack("sorcellerie:clay_jar", 1))),
                    List.of(stack("sorcellerie:" + tree[0] + "_wood_ash", 1), stack("sorcellerie:jar_of_" + tree[1], 1))));
        }
        return displays;
    }

    private static ItemStack stack(String id, int count) {
        if (id.equals("sorcellerie:player_taglock")) {
            id = "sorcellerie:bound_taglock_kit";
        }
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)), count);
    }

    private static final class Category implements IRecipeCategory<Display> {
        private final IRecipeType<Display> type;
        private final Component title;
        private final IDrawable icon;

        private Category(IRecipeType<Display> type, ItemLike machine, IGuiHelper gui) {
            this.type = type;
            this.title = new ItemStack(machine).getHoverName();
            this.icon = gui.createDrawableItemLike(machine);
        }

        @Override
        public IRecipeType<Display> getRecipeType() {
            return type;
        }

        @Override
        public Component getTitle() {
            return title;
        }

        @Override
        public int getWidth() {
            return 110;
        }

        @Override
        public int getHeight() {
            return 46;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        /** Inputs on the first row (in order), outputs on the second. */
        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Display recipe, IFocusGroup focuses) {
            for (int i = 0; i < recipe.inputs().size(); i++) {
                builder.addInputSlot(1 + i * 18, 1).setStandardSlotBackground().addItemStacks(recipe.inputs().get(i));
            }
            for (int i = 0; i < recipe.outputs().size(); i++) {
                builder.addOutputSlot(1 + i * 18, 27).setStandardSlotBackground().add(recipe.outputs().get(i));
            }
        }
    }
}
