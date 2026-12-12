package com.locateplus;

import java.util.HashMap;
import java.util.Map;

/** Hand-written explanations for every vanilla biome: what it looks like and what you find there. */
public final class BiomeInfo {
    public record Entry(String description, String findHere) {}

    private static final Map<String, Entry> MAP = new HashMap<>();

    private static void put(String id, String description, String findHere) {
        MAP.put(id, new Entry(description, findHere));
    }

    static {
        // Plains & flat lands
        put("plains", "Flat grassland with few trees. Easy to build and travel on.",
                "Villages, horses, donkeys, cows, sheep, pigs");
        put("sunflower_plains", "Plains covered in sunflowers that always face east.",
                "Sunflowers, horses, villages are rarer here");
        put("snowy_plains", "Flat, frozen tundra covered in snow.",
                "Igloos, snowy villages, polar bears, rabbits, strays at night");
        put("ice_spikes", "Rare snowy biome with tall spikes of packed ice.",
                "Packed ice, blue ice nearby, igloos, polar bears");
        put("desert", "Hot, dry sand dunes. Never rains.",
                "Desert temples, desert wells, villages, cacti, husks, camels, rabbits");
        put("meadow", "Grassy, flowery mountain plateau.",
                "Bee nests, flowers, donkeys, rabbits, villages, pillager outposts");
        put("cherry_grove", "Mountain slopes with pink cherry blossom trees.",
                "Cherry wood, pink petals, bees, pigs, rabbits");
        put("mushroom_fields", "Rare island with mycelium and giant mushrooms. Hostile mobs do not spawn here.",
                "Mooshrooms, giant mushrooms, mycelium; safe at night");

        // Forests
        put("forest", "Common woodland of oak and birch trees.",
                "Wolves, oak & birch wood, flowers");
        put("flower_forest", "Forest full of every kind of flower.",
                "Most flower types, bees, rabbits");
        put("birch_forest", "Forest of tall white birch trees.",
                "Birch wood, bee nests, flowers");
        put("old_growth_birch_forest", "Birch forest with extra-tall trees.",
                "Birch wood (lots of it)");
        put("dark_forest", "Very dense forest of dark oak and huge mushrooms. Dark enough for mobs in daytime.",
                "Woodland mansions, dark oak, huge mushrooms");
        put("pale_garden", "Eerie grey forest of pale oak trees with hanging moss.",
                "Creakings and creaking hearts, pale oak, eyeblossoms, resin");
        put("taiga", "Cool spruce forest with ferns.",
                "Wolves, foxes, sweet berries, spruce wood, villages");
        put("snowy_taiga", "Snow-covered spruce forest.",
                "Foxes, wolves, igloos, snowy villages");
        put("old_growth_pine_taiga", "Taiga with giant 2x2 spruce trees and podzol.",
                "Podzol, mossy cobblestone boulders, foxes, wolves, sweet berries");
        put("old_growth_spruce_taiga", "Like pine taiga but with fuller giant spruce trees.",
                "Podzol, giant spruce, foxes, wolves");
        put("windswept_forest", "Hilly terrain with oak and spruce trees.",
                "Emerald ore, infested stone, llamas, goats");

        // Jungles
        put("jungle", "Dense tropical rainforest with huge trees and vines.",
                "Jungle temples, ocelots, parrots, pandas, cocoa beans, melons");
        put("sparse_jungle", "Thinner jungle with fewer big trees.",
                "Jungle wood, melons, cocoa, ocelots");
        put("bamboo_jungle", "Jungle packed with bamboo.",
                "Pandas, bamboo, parrots, ocelots, jungle temples");

        // Savanna
        put("savanna", "Dry grassland with acacia trees. Never rains.",
                "Villages, horses, donkeys, llamas, armadillos, acacia wood");
        put("savanna_plateau", "Raised, flat savanna.",
                "Villages, llamas, horses, armadillos");
        put("windswept_savanna", "Wild, broken-up savanna terrain with odd shapes.",
                "Acacia wood, horses, llamas, armadillos");

        // Badlands
        put("badlands", "Red sand and colorful terracotta mesas. Never rains.",
                "Lots of gold ore, mineshafts at the surface, terracotta, armadillos");
        put("eroded_badlands", "Badlands with tall terracotta spires.",
                "Gold ore, surface mineshafts, terracotta");
        put("wooded_badlands", "Badlands plateau with oak trees on top.",
                "Gold ore, terracotta, coarse dirt");

        // Swamps
        put("swamp", "Murky shallow water with vines and lily pads.",
                "Witch huts, slimes at night, frogs, blue orchids, clay");
        put("mangrove_swamp", "Warm swamp of mangrove trees and mud.",
                "Mangrove wood, mud, frogs, tadpoles, slimes");

        // Mountains
        put("windswept_hills", "Tall, rocky hills.",
                "Emerald ore, infested stone, llamas, goats");
        put("windswept_gravelly_hills", "Hills covered in gravel.",
                "Gravel, emerald ore, llamas");
        put("grove", "Snowy spruce forest on mountain slopes.",
                "Wolves, foxes, rabbits, powder snow");
        put("snowy_slopes", "Steep, snowy mountainside.",
                "Goats, powder snow, igloos, rabbits");
        put("frozen_peaks", "Icy mountain peaks.",
                "Goats, packed ice, emerald ore");
        put("jagged_peaks", "Very tall, sharp snowy peaks - the highest point in the world.",
                "Goats, emerald ore, great views");
        put("stony_peaks", "Bare stone mountain tops with calcite.",
                "Emerald ore, calcite, stone");

        // Water & coasts
        put("river", "Freshwater river.",
                "Squid, salmon, drowned, clay, sugar cane nearby");
        put("frozen_river", "Frozen river with ice on top.",
                "Ice, salmon, drowned, strays");
        put("beach", "Sandy shore next to the ocean.",
                "Turtles, buried treasure, shipwrecks");
        put("snowy_beach", "Cold, snowy sandy shore.",
                "Buried treasure, shipwrecks");
        put("stony_shore", "Rocky coastline.",
                "Stone, buried treasure, shipwrecks");
        put("ocean", "Normal ocean.",
                "Shipwrecks, ocean ruins, cod, squid, dolphins, drowned");
        put("deep_ocean", "Deep ocean.",
                "Ocean monuments, guardians, shipwrecks, ocean ruins");
        put("warm_ocean", "Shallow, warm ocean.",
                "Coral reefs, tropical fish, pufferfish, sea pickles, shipwrecks");
        put("lukewarm_ocean", "Mild ocean.",
                "Tropical fish, dolphins, ocean ruins, shipwrecks");
        put("deep_lukewarm_ocean", "Deep mild ocean.",
                "Ocean monuments, dolphins, tropical fish");
        put("cold_ocean", "Cold ocean.",
                "Cod, salmon, ocean ruins, shipwrecks");
        put("deep_cold_ocean", "Deep cold ocean.",
                "Ocean monuments, cod, salmon");
        put("frozen_ocean", "Ocean with ice sheets and icebergs.",
                "Polar bears, icebergs, blue ice, strays, salmon");
        put("deep_frozen_ocean", "Deep frozen ocean.",
                "Ocean monuments, icebergs, blue ice");

        // Caves
        put("dripstone_caves", "Caves full of pointed dripstone.",
                "Pointed dripstone, dripstone blocks, lots of copper ore, drowned");
        put("lush_caves", "Green caves with moss, glow berries and clay pools.",
                "Axolotls, glow squid, azalea, glow berries, moss, clay");
        put("deep_dark", "Dark caves deep underground with sculk. Be very quiet!",
                "Ancient cities, the Warden, sculk shriekers/sensors, sculk catalysts");

        // Nether
        put("nether_wastes", "The basic Nether: netherrack, lava and fire.",
                "Ghasts, zombified piglins, piglins, magma cubes, nether fortresses, bastions");
        put("crimson_forest", "Red Nether forest of crimson fungi.",
                "Hoglins, piglins, crimson stems, shroomlight, weeping vines");
        put("warped_forest", "Blue Nether forest. The safest Nether biome.",
                "Endermen, striders, warped stems, twisting vines");
        put("soul_sand_valley", "Blue-fire valley of soul sand and bones.",
                "Ghasts, skeletons, endermen, fossils, nether fortresses, bastions");
        put("basalt_deltas", "Jagged basalt and blackstone with lava pools.",
                "Magma cubes, ghasts, basalt, blackstone");

        // End
        put("the_end", "The main End island with the obsidian pillars.",
                "Ender Dragon, endermen, end stone");
        put("end_highlands", "Tall outer End islands.",
                "End cities, end ships (elytra!), shulkers, chorus plants");
        put("end_midlands", "Mid-level outer End islands.",
                "End cities, chorus plants, endermen");
        put("small_end_islands", "Small floating End islands.",
                "End stone, endermen");
        put("end_barrens", "Edges of the outer End islands.",
                "Endermen, end stone");
        put("the_void", "Empty void (superflat 'the void' preset only).",
                "Nothing");
    }

    public static Entry get(String id) {
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        if (id.startsWith("minecraft:") || !id.contains(":")) {
            Entry e = MAP.get(path);
            if (e != null) return e;
        }
        return new Entry("A modded or custom biome (no description available).", "Unknown");
    }

    /** Turns "minecraft:old_growth_pine_taiga" into "Old Growth Pine Taiga". */
    public static String prettyName(String id) {
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        StringBuilder sb = new StringBuilder();
        for (String part : path.split("_")) {
            if (part.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    private BiomeInfo() {}
}
