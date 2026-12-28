package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Sorcellerie.MODID)
public class Sorcellerie {
    public static final String MODID = "sorcellerie";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    static final List<DeferredItem<?>> TAB_ITEMS = new ArrayList<>();

    public static final DeferredBlock<AltarBlock> ALTAR = BLOCKS.registerBlock("altar",
            AltarBlock::new, p -> p.strength(2.0F, 6.0F).requiresCorrectToolForDrops());

    public static final DeferredBlock<SimpleShapedBlock> CHALICE = BLOCKS.registerBlock("chalice",
            p -> new SimpleShapedBlock(p, Block.box(5, 0, 5, 11, 9, 11)), Sorcellerie::decoration);

    public static final DeferredBlock<SimpleShapedBlock> FILLED_CHALICE = BLOCKS.registerBlock("filled_chalice",
            p -> new SimpleShapedBlock(p, Block.box(5, 0, 5, 11, 9, 11)), Sorcellerie::decoration);

    public static final DeferredBlock<SimpleShapedBlock> CANDELABRA = BLOCKS.registerBlock("candelabra",
            p -> new SimpleShapedBlock(p, Block.box(2, 0, 6, 14, 14, 10)),
            p -> decoration(p).lightLevel(state -> 14));

    public static final DeferredBlock<SimpleShapedBlock> DEMON_HEART = BLOCKS.registerBlock("demon_heart",
            p -> new SimpleShapedBlock(p, Block.box(4, 0, 4, 12, 8, 12)), Sorcellerie::decoration);

    public static final DeferredBlock<RowanLogBlock> ROWAN_LOG = BLOCKS.registerBlock("rowan_log",
            RowanLogBlock::new, p -> p.strength(2.0F));

    public static final DeferredItem<Item> BELLADONNA_FLOWER = ITEMS.registerSimpleItem("belladonna_flower");
    public static final DeferredItem<Item> MANDRAKE_ROOT = ITEMS.registerSimpleItem("mandrake_root");
    public static final DeferredItem<Item> WATER_ARTICHOKE_GLOBE = ITEMS.registerSimpleItem("water_artichoke_globe",
            p -> p.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> ICICLE = ITEMS.registerSimpleItem("icicle");
    public static final DeferredItem<Item> WOLFSBANE = ITEMS.registerSimpleItem("wolfsbane");
    public static final DeferredItem<Item> WORMWOOD = ITEMS.registerSimpleItem("wormwood");
    public static final DeferredItem<Item> WISPY_COTTON = ITEMS.registerSimpleItem("wispy_cotton");
    public static final DeferredItem<Item> WOOD_ASH = ITEMS.registerSimpleItem("wood_ash");
    public static final DeferredItem<MutandisItem> MUTANDIS = ITEMS.registerItem("mutandis", MutandisItem::new);

    public static final DeferredBlock<ModCropBlock> BELLADONNA_CROP = BLOCKS.registerBlock("belladonna",
            p -> new ModCropBlock(p, ModCropBlock.Soil.NORMAL, () -> Sorcellerie.BELLADONNA_SEEDS.get(), List.of(BELLADONNA_FLOWER)),
            Sorcellerie::crop);
    public static final DeferredItem<BlockItem> BELLADONNA_SEEDS =
            ITEMS.registerSimpleBlockItem("belladonna_seeds", BELLADONNA_CROP);

    public static final DeferredBlock<ModCropBlock> MANDRAKE_CROP = BLOCKS.registerBlock("mandrake",
            p -> new ModCropBlock(p, ModCropBlock.Soil.NORMAL, () -> Sorcellerie.MANDRAKE_SEEDS.get(), List.of(MANDRAKE_ROOT)),
            Sorcellerie::crop);
    public static final DeferredItem<BlockItem> MANDRAKE_SEEDS =
            ITEMS.registerSimpleBlockItem("mandrake_seeds", MANDRAKE_CROP);

    public static final DeferredBlock<ModCropBlock> WATER_ARTICHOKE_CROP = BLOCKS.registerBlock("water_artichoke",
            p -> new ModCropBlock(p, ModCropBlock.Soil.NEXT_TO_WATER, () -> Sorcellerie.WATER_ARTICHOKE_SEEDS.get(), List.of(WATER_ARTICHOKE_GLOBE)),
            Sorcellerie::crop);
    public static final DeferredItem<BlockItem> WATER_ARTICHOKE_SEEDS =
            ITEMS.registerSimpleBlockItem("water_artichoke_seeds", WATER_ARTICHOKE_CROP);

    public static final DeferredBlock<ModCropBlock> SNOWBELL_CROP = BLOCKS.registerBlock("snowbell",
            p -> new ModCropBlock(p, ModCropBlock.Soil.COLD_OR_SNOW, () -> Sorcellerie.SNOWBELL_SEEDS.get(), List.of(() -> Items.SNOWBALL, ICICLE)),
            Sorcellerie::crop);
    public static final DeferredItem<BlockItem> SNOWBELL_SEEDS =
            ITEMS.registerSimpleBlockItem("snowbell_seeds", SNOWBELL_CROP);

    public static final DeferredBlock<ModCropBlock> WOLFSBANE_CROP = BLOCKS.registerBlock("wolfsbane",
            p -> new ModCropBlock(p, ModCropBlock.Soil.NORMAL, () -> Sorcellerie.WOLFSBANE_SEEDS.get(), List.of(WOLFSBANE)),
            Sorcellerie::crop);
    public static final DeferredItem<BlockItem> WOLFSBANE_SEEDS =
            ITEMS.registerSimpleBlockItem("wolfsbane_seeds", WOLFSBANE_CROP);

    public static final DeferredBlock<ModCropBlock> WORMWOOD_CROP = BLOCKS.registerBlock("wormwood",
            p -> new ModCropBlock(p, ModCropBlock.Soil.NORMAL, () -> Sorcellerie.WORMWOOD_SEEDS.get(), List.of(WORMWOOD)),
            Sorcellerie::crop);
    public static final DeferredItem<BlockItem> WORMWOOD_SEEDS =
            ITEMS.registerSimpleBlockItem("wormwood_seeds", WORMWOOD_CROP);

    public static final DeferredBlock<ModCropBlock> WISPY_COTTON_CROP = BLOCKS.registerBlock("wispy_cotton",
            p -> new ModCropBlock(p, ModCropBlock.Soil.NORMAL, () -> Sorcellerie.WISPY_COTTON_SEEDS.get(), List.of(WISPY_COTTON)),
            Sorcellerie::crop);
    public static final DeferredItem<BlockItem> WISPY_COTTON_SEEDS =
            ITEMS.registerSimpleBlockItem("wispy_cotton_seeds", WISPY_COTTON_CROP);

    static {
        for (DeferredBlock<?> block : List.of(ALTAR, CHALICE, FILLED_CHALICE, CANDELABRA, DEMON_HEART, ROWAN_LOG)) {
            TAB_ITEMS.add(ITEMS.registerSimpleBlockItem(block.getId().getPath(), block));
        }
        for (DeferredItem<?> item : new DeferredItem<?>[] {BELLADONNA_FLOWER,
                MANDRAKE_ROOT,
                WATER_ARTICHOKE_GLOBE,
                ICICLE,
                WOLFSBANE,
                WORMWOOD,
                WISPY_COTTON,
                WOOD_ASH,
                MUTANDIS,
                BELLADONNA_SEEDS,
                MANDRAKE_SEEDS,
                WATER_ARTICHOKE_SEEDS,
                SNOWBELL_SEEDS,
                WOLFSBANE_SEEDS,
                WORMWOOD_SEEDS,
                WISPY_COTTON_SEEDS}) {
            TAB_ITEMS.add(item);
        }
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.sorcellerie"))
                .icon(() -> TAB_ITEMS.get(0).get().getDefaultInstance())
                .displayItems((parameters, output) -> TAB_ITEMS.forEach(item -> output.accept(item.get())))
                .build());
    }

    private static BlockBehaviour.Properties crop(BlockBehaviour.Properties properties) {
        return properties.noCollision().randomTicks().instabreak()
                .sound(SoundType.CROP).pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties decoration(BlockBehaviour.Properties properties) {
        return properties.strength(1.0F).noOcclusion();
    }

    public Sorcellerie(IEventBus modEventBus) {
        ModPlants.init();
        ModWood.init();
        ModRituals.init();
        NeoForge.EVENT_BUS.addListener(BedMemory::onPlayerTick);
        ModCreatures.init(modEventBus);
        ModMachines.init(modEventBus);
        NeoForge.EVENT_BUS.addListener(PlantDrops::onBlockDrops);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(GrassDrops::onBlockDrops);
    }
}
