package fr.sorcellerie;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Section 4: machines and their items. */
public final class ModMachines {
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Sorcellerie.MODID);

    public static final DeferredBlock<MachineBlock> WITCHES_OVEN = Sorcellerie.BLOCKS.registerBlock("witches_oven",
            p -> new MachineBlock(p, MachineBlock.Kind.OVEN), p -> p.strength(2.5F));

    public static final DeferredBlock<MachineBlock> DISTILLERY = Sorcellerie.BLOCKS.registerBlock("distillery",
            p -> new MachineBlock(p, MachineBlock.Kind.DISTILLERY), p -> p.strength(2.5F));

    public static final DeferredBlock<MachineBlock> SPINNING_WHEEL = Sorcellerie.BLOCKS.registerBlock("spinning_wheel",
            p -> new MachineBlock(p, MachineBlock.Kind.SPINNING_WHEEL), p -> p.strength(2.5F));

    public static final DeferredBlock<MachineBlock> GRASSPER = Sorcellerie.BLOCKS.registerBlock("grassper",
            p -> new MachineBlock(p, MachineBlock.Kind.GRASSPER), p -> p.instabreak().noOcclusion().noCollision());

    public static final DeferredBlock<SimpleShapedBlock> FUME_FUNNEL = Sorcellerie.BLOCKS.registerBlock("fume_funnel",
            p -> new SimpleShapedBlock(p, Block.box(3, 0, 3, 13, 14, 13)), p -> p.strength(2.0F).noOcclusion());

    public static final DeferredBlock<SimpleShapedBlock> FILTERED_FUME_FUNNEL = Sorcellerie.BLOCKS.registerBlock("filtered_fume_funnel",
            p -> new SimpleShapedBlock(p, Block.box(3, 0, 3, 13, 14, 13)), p -> p.strength(2.0F).noOcclusion());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> MACHINE_ENTITY =
            ENTITIES.register("machine", () -> new BlockEntityType<>(MachineBlockEntity::new,
                    WITCHES_OVEN.get(), DISTILLERY.get(), SPINNING_WHEEL.get(), GRASSPER.get()));

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Sorcellerie.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> OVEN_MENU = MENUS.register("witches_oven",
            () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    MachineMenu.client(ModMachines.OVEN_MENU.get(), id, inventory, MachineBlock.Kind.OVEN)));
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> DISTILLERY_MENU = MENUS.register("distillery",
            () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    MachineMenu.client(ModMachines.DISTILLERY_MENU.get(), id, inventory, MachineBlock.Kind.DISTILLERY)));
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> SPINNING_MENU = MENUS.register("spinning_wheel",
            () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    MachineMenu.client(ModMachines.SPINNING_MENU.get(), id, inventory, MachineBlock.Kind.SPINNING_WHEEL)));

    static MenuType<MachineMenu> menu(MachineBlock.Kind kind) {
        return switch (kind) {
            case OVEN -> OVEN_MENU.get();
            case DISTILLERY -> DISTILLERY_MENU.get();
            default -> SPINNING_MENU.get();
        };
    }

    public static final DeferredBlock<KettleBlock> KETTLE = Sorcellerie.BLOCKS.registerBlock("kettle",
            KettleBlock::new, p -> p.strength(2.5F).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KettleBlockEntity>> KETTLE_ENTITY =
            ENTITIES.register("kettle", () -> new BlockEntityType<>(KettleBlockEntity::new, KETTLE.get()));

    static void init(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        for (DeferredBlock<?> block : new DeferredBlock<?>[] {KETTLE, WITCHES_OVEN, DISTILLERY, SPINNING_WHEEL, GRASSPER, FUME_FUNNEL, FILTERED_FUME_FUNNEL}) {
            Sorcellerie.TAB_ITEMS.add(Sorcellerie.ITEMS.registerSimpleBlockItem(block.getId().getPath(), block));
        }
        for (String name : new String[] {"soft_clay",
                "soft_clay_jar",
                "clay_jar",
                "rowan_wood_ash",
                "alder_wood_ash",
                "hawthorn_wood_ash",
                "attuned_stone",
                "diamond_dust",
                "ent_twig",
                "golden_thread",
                "impregnated_fabric",
                "dream_weaver_thread",
                "poppet_frame",
                "poppet",
                "jar_of_foul_fume",
                "jar_of_whiff_of_magic",
                "jar_of_odor_of_purity",
                "jar_of_reeking_impurity",
                "jar_of_spirit_of_otherworld",
                "jar_of_drop_of_luck",
                "jar_of_distilled_spirits",
                "jar_of_oil_of_vitriol",
                "jar_of_tormentum",
                "jar_of_melted_attuned_stone",
                "jar_of_tear_of_the_goddess",
                "jar_of_diamond_vapour",
                "jar_of_focused_will",
                "jar_of_demon_blood",
                "jar_of_refined_evil"}) {
            DeferredItem<Item> item = Sorcellerie.ITEMS.registerSimpleItem(name);
            Sorcellerie.TAB_ITEMS.add(item);
        }
    }

    private ModMachines() {}
}
