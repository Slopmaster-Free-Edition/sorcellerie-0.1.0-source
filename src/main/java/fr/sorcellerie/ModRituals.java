package fr.sorcellerie;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Section 5: chalks, glyphs and taglock kits. */
public final class ModRituals {
    public static final DeferredBlock<GlyphBlock> WHITE_GLYPH = Sorcellerie.BLOCKS.registerBlock("white_glyph",
            GlyphBlock::new, p -> p.noCollision().instabreak().pushReaction(PushReaction.POPPED));
    public static final DeferredItem<ChalkItem> RITUAL_CHALK = Sorcellerie.ITEMS.registerItem("ritual_chalk",
            p -> new ChalkItem(p.durability(50), () -> ModRituals.WHITE_GLYPH.get(), true));
    public static final DeferredBlock<GlyphBlock> PURPLE_GLYPH = Sorcellerie.BLOCKS.registerBlock("purple_glyph",
            GlyphBlock::new, p -> p.noCollision().instabreak().pushReaction(PushReaction.POPPED));
    public static final DeferredItem<ChalkItem> OTHERWORLD_CHALK = Sorcellerie.ITEMS.registerItem("otherworld_chalk",
            p -> new ChalkItem(p.durability(50), () -> ModRituals.PURPLE_GLYPH.get(), false));
    public static final DeferredBlock<GlyphBlock> RED_GLYPH = Sorcellerie.BLOCKS.registerBlock("red_glyph",
            GlyphBlock::new, p -> p.noCollision().instabreak().pushReaction(PushReaction.POPPED));
    public static final DeferredItem<ChalkItem> NETHER_CHALK = Sorcellerie.ITEMS.registerItem("nether_chalk",
            p -> new ChalkItem(p.durability(50), () -> ModRituals.RED_GLYPH.get(), false));
    public static final DeferredBlock<GlyphBlock> GOLD_GLYPH = Sorcellerie.BLOCKS.registerBlock("gold_glyph",
            GlyphBlock::new, p -> p.noCollision().instabreak().pushReaction(PushReaction.POPPED));
    public static final DeferredItem<ChalkItem> INFERNAL_CHALK = Sorcellerie.ITEMS.registerItem("infernal_chalk",
            p -> new ChalkItem(p.durability(50), () -> ModRituals.GOLD_GLYPH.get(), false));
    public static final DeferredItem<TaglockItem> TAGLOCK_KIT =
            Sorcellerie.ITEMS.registerItem("taglock_kit", TaglockItem::new);
    public static final DeferredItem<Item> BOUND_TAGLOCK_KIT = Sorcellerie.ITEMS.registerSimpleItem("bound_taglock_kit");
    public static final DeferredItem<Item> QUICKLIME = Sorcellerie.ITEMS.registerSimpleItem("quicklime");
    public static final DeferredItem<Item> SOLAR_DEPOSIT = Sorcellerie.ITEMS.registerSimpleItem("solar_deposit");

    /** Must be called from the mod constructor. */
    static void init() {
        for (DeferredItem<?> item : new DeferredItem<?>[] {RITUAL_CHALK, OTHERWORLD_CHALK, NETHER_CHALK, INFERNAL_CHALK,
                TAGLOCK_KIT, BOUND_TAGLOCK_KIT, QUICKLIME, SOLAR_DEPOSIT}) {
            Sorcellerie.TAB_ITEMS.add(item);
        }
    }

    private ModRituals() {}
}
