package fr.sorcellerie;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Section 2 of the specification: altar power. */
public final class AltarPower {
    private static final int RADIUS = 14;

    /** Blocks sharing the same key share the same cap. */
    private record Source(String key, int cap, int points) {}

    public record Result(int total, int nature, int bonus, int multiplier) {}

    private static final Map<String, Source> SOURCES = new HashMap<>();

    static {
        group("soil", 80, 1, "dirt", "grass_block", "farmland", "mycelium");
        for (String wood : new String[] {"oak", "birch", "spruce", "jungle", "acacia", "dark_oak"}) {
            group("leaves_" + wood, 50, 1, wood + "_leaves");
        }
        for (String sapling : new String[] {"oak_sapling", "spruce_sapling", "birch_sapling", "jungle_sapling",
                "acacia_sapling", "dark_oak_sapling", "cherry_sapling", "pale_oak_sapling", "mangrove_propagule"}) {
            group(sapling, 20, 4, sapling);
        }
        group("wheat", 20, 4, "wheat");
        group("carrots", 20, 4, "carrots");
        group("potatoes", 20, 4, "potatoes");
        group("melon", 20, 4, "melon", "melon_stem", "attached_melon_stem");
        group("pumpkin", 20, 4, "pumpkin", "pumpkin_stem", "attached_pumpkin_stem");
        for (String flower : new String[] {"dandelion", "poppy", "blue_orchid", "allium", "azure_bluet",
                "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower",
                "lily_of_the_valley", "wither_rose", "torchflower", "sunflower", "lilac", "rose_bush",
                "peony", "pitcher_plant"}) {
            group(flower, 20, 4, flower);
        }
        for (String crop : new String[] {"belladonna", "mandrake", "water_artichoke", "snowbell", "wolfsbane",
                "wormwood", "wispy_cotton"}) {
            SOURCES.put(Sorcellerie.MODID + ":" + crop, new Source(crop, 20, 4));
        }
        group("vines", 50, 2, "vine");
        for (String moss : new String[] {"spanish_moss", "ember_moss", "glintweed"}) {
            SOURCES.put(Sorcellerie.MODID + ":" + moss, new Source("vines", 50, 2));
        }
        for (String tree : new String[] {"rowan", "alder", "hawthorn"}) {
            SOURCES.put(Sorcellerie.MODID + ":" + tree + "_leaves", new Source("leaves_" + tree, 50, 1));
            SOURCES.put(Sorcellerie.MODID + ":" + tree + "_sapling", new Source("sapling_" + tree, 20, 4));
            SOURCES.put(Sorcellerie.MODID + ":" + tree + "_log", new Source("log_" + tree, 50, 1));
        }
        for (String wood : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove",
                "cherry", "pale_oak"}) {
            group("log_" + wood, 50, 1, wood + "_log", wood + "_wood",
                    "stripped_" + wood + "_log", "stripped_" + wood + "_wood");
        }
        SOURCES.put(Sorcellerie.MODID + ":rowan_log", new Source("log_rowan", 50, 1));
    }

    private static void group(String key, int cap, int points, String... blocks) {
        for (String block : blocks) {
            SOURCES.put("minecraft:" + block, new Source(key, cap, points));
        }
    }

    public static Result compute(Level level, List<BlockPos> altar) {
        // Same centre whichever of the 6 blocks was clicked.
        int minX = altar.stream().mapToInt(BlockPos::getX).min().getAsInt();
        int maxX = altar.stream().mapToInt(BlockPos::getX).max().getAsInt();
        int minZ = altar.stream().mapToInt(BlockPos::getZ).min().getAsInt();
        int maxZ = altar.stream().mapToInt(BlockPos::getZ).max().getAsInt();
        BlockPos centre = new BlockPos((minX + maxX) / 2, altar.get(0).getY(), (minZ + maxZ) / 2);

        Map<String, Integer> counts = new HashMap<>();
        int nature = 0;
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-RADIUS, -RADIUS, -RADIUS),
                centre.offset(RADIUS, RADIUS, RADIUS))) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            String id = id(state);
            Source source = SOURCES.get(id);
            if (id.equals("minecraft:water") && state.getFluidState().isSource()) {
                source = new Source("water", 50, 1);
            }
            if (source != null && counts.merge(source.key(), 1, Integer::sum) <= source.cap()) {
                nature += source.points();
            }
        }

        // One light, one chalice and one head are counted: the best of each.
        int light = 0;
        int chalice = 0;
        int headMultiplier = 0;
        int headBase = 0;
        for (BlockPos pos : altar) {
            String id = id(level.getBlockState(pos.above()));
            int multiplier = 0;
            int base = 0;
            switch (id) {
                case "minecraft:torch" -> light = Math.max(light, 1);
                case "sorcellerie:candelabra" -> light = Math.max(light, 4);
                case "sorcellerie:chalice" -> chalice = Math.max(chalice, 1);
                case "sorcellerie:filled_chalice" -> chalice = Math.max(chalice, 2);
                case "minecraft:skeleton_skull" -> multiplier = 1;
                case "minecraft:wither_skeleton_skull" -> {
                    multiplier = 2;
                    base = 4;
                }
                case "minecraft:player_head" -> {
                    multiplier = 3;
                    base = 4;
                }
                case "sorcellerie:demon_heart" -> {
                    multiplier = 1;
                    base = 2;
                }
                default -> {
                    if (id.equals("minecraft:candle") || id.startsWith("minecraft:") && id.endsWith("_candle")) {
                        light = Math.max(light, 2);
                    }
                }
            }
            if (multiplier > headMultiplier || multiplier == headMultiplier && base > headBase) {
                headMultiplier = multiplier;
                headBase = base;
            }
        }

        int bonus = light + headBase;
        int multiplier = 1 + chalice + headMultiplier;
        return new Result((nature + bonus) * multiplier, nature, bonus, multiplier);
    }

    private static String id(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    private AltarPower() {}
}
