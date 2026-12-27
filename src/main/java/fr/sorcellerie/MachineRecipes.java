package fr.sorcellerie;

import java.util.List;
import java.util.Map;

final class MachineRecipes {
    record Recipe(Map<String, Integer> inputs, List<String> outputs) {}

    static final List<Recipe> DISTILLING = List.of(
            new Recipe(Map.of("sorcellerie:jar_of_distilled_spirits", 1, "minecraft:nether_wart", 1, "sorcellerie:player_taglock", 1),
                    List.of("sorcellerie:jar_of_focused_will")),
            new Recipe(Map.of("sorcellerie:jar_of_foul_fume", 1, "sorcellerie:wood_ash", 1),
                    List.of("sorcellerie:jar_of_reeking_impurity")),
            new Recipe(Map.of("sorcellerie:jar_of_odor_of_purity", 1, "sorcellerie:jar_of_reeking_impurity", 1),
                    List.of("sorcellerie:jar_of_spirit_of_otherworld", "sorcellerie:jar_of_drop_of_luck")),
            new Recipe(Map.of("sorcellerie:jar_of_whiff_of_magic", 1, "sorcellerie:mandrake_root", 1),
                    List.of("sorcellerie:jar_of_distilled_spirits")),
            new Recipe(Map.of("sorcellerie:jar_of_foul_fume", 1),
                    List.of("sorcellerie:jar_of_oil_of_vitriol")),
            new Recipe(Map.of("sorcellerie:jar_of_foul_fume", 1, "sorcellerie:attuned_stone", 1),
                    List.of("sorcellerie:jar_of_melted_attuned_stone")),
            new Recipe(Map.of("sorcellerie:jar_of_whiff_of_magic", 1, "sorcellerie:jar_of_reeking_impurity", 1),
                    List.of("sorcellerie:jar_of_tormentum")),
            new Recipe(Map.of("sorcellerie:jar_of_odor_of_purity", 1, "sorcellerie:glintweed", 1, "minecraft:lapis_lazuli", 1),
                    List.of("sorcellerie:jar_of_tear_of_the_goddess")),
            new Recipe(Map.of("minecraft:diamond", 1, "sorcellerie:jar_of_oil_of_vitriol", 1),
                    List.of("sorcellerie:jar_of_diamond_vapour")),
            new Recipe(Map.of("sorcellerie:demon_heart", 1, "sorcellerie:jar_of_oil_of_vitriol", 1),
                    List.of("sorcellerie:jar_of_demon_blood")),
            new Recipe(Map.of("sorcellerie:jar_of_reeking_impurity", 1, "sorcellerie:demon_heart", 1),
                    List.of("sorcellerie:jar_of_refined_evil")));

    static final List<Recipe> SPINNING = List.of(
            new Recipe(Map.of("sorcellerie:spanish_moss", 3, "sorcellerie:ent_twig", 1),
                    List.of("sorcellerie:poppet_frame")),
            new Recipe(Map.of("sorcellerie:poppet_frame", 1, "minecraft:white_wool", 1, "minecraft:string", 1),
                    List.of("sorcellerie:poppet")),
            new Recipe(Map.of("minecraft:gold_nugget", 1, "minecraft:string", 1),
                    List.of("sorcellerie:golden_thread")),
            new Recipe(Map.of("minecraft:string", 3, "sorcellerie:golden_thread", 1),
                    List.of("sorcellerie:impregnated_fabric")),
            new Recipe(Map.of("sorcellerie:wispy_cotton", 4),
                    List.of("sorcellerie:dream_weaver_thread")));

    private MachineRecipes() {}
}
