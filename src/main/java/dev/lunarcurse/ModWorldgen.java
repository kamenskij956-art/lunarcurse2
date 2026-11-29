package dev.lunarcurse;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;

public class ModWorldgen {
    public static final RegistryKey<PlacedFeature> SILVER_ORE_PLACED =
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, LunarCurse.id("silver_ore"));

    public static void init() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES, SILVER_ORE_PLACED);
        // Natural spawns: rare, and only on full-moon / blood-moon nights (see WerewolfEntity.canSpawnHere)
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST), SpawnGroup.MONSTER, ModEntities.WEREWOLF, 4, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST), SpawnGroup.MONSTER, ModEntities.WEREWOLF_PUP, 6, 2, 4);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.SNOWY_TAIGA, BiomeKeys.ICE_SPIKES,
                BiomeKeys.GROVE, BiomeKeys.SNOWY_SLOPES), SpawnGroup.MONSTER, ModEntities.WHITE_WEREWOLF, 5, 1, 2);
    }
}
