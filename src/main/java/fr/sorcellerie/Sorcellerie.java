package fr.sorcellerie;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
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

    private static final List<DeferredItem<BlockItem>> TAB_ITEMS = new ArrayList<>();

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

    static {
        for (DeferredBlock<?> block : List.of(ALTAR, CHALICE, FILLED_CHALICE, CANDELABRA, DEMON_HEART, ROWAN_LOG)) {
            TAB_ITEMS.add(ITEMS.registerSimpleBlockItem(block.getId().getPath(), block));
        }
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.sorcellerie"))
                .icon(() -> TAB_ITEMS.get(0).get().getDefaultInstance())
                .displayItems((parameters, output) -> TAB_ITEMS.forEach(item -> output.accept(item.get())))
                .build());
    }

    private static BlockBehaviour.Properties decoration(BlockBehaviour.Properties properties) {
        return properties.strength(1.0F).noOcclusion();
    }

    public Sorcellerie(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}
