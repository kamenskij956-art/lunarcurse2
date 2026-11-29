package dev.lunarcurse;

import com.google.common.collect.ImmutableSet;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvents;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.poi.PointOfInterestType;

public class ModVillagers {
    public static final RegistryKey<PointOfInterestType> ALTAR_POI_KEY =
            RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, LunarCurse.id("altar"));
    public static final PointOfInterestType ALTAR_POI =
            PointOfInterestHelper.register(LunarCurse.id("altar"), 1, 1, ModBlocks.ALTAR);
    public static final VillagerProfession PRIEST = Registry.register(Registries.VILLAGER_PROFESSION, LunarCurse.id("priest"),
            new VillagerProfession("priest",
                    e -> e.matchesKey(ALTAR_POI_KEY), e -> e.matchesKey(ALTAR_POI_KEY),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ENTITY_VILLAGER_WORK_CLERIC));

    public static final RegistryKey<PointOfInterestType> HUNTER_POI_KEY =
            RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, LunarCurse.id("hunters_table"));
    public static final PointOfInterestType HUNTER_POI =
            PointOfInterestHelper.register(LunarCurse.id("hunters_table"), 1, 1, ModBlocks.HUNTERS_TABLE);
    public static final VillagerProfession HUNTER = Registry.register(Registries.VILLAGER_PROFESSION, LunarCurse.id("hunter"),
            new VillagerProfession("hunter",
                    e -> e.matchesKey(HUNTER_POI_KEY), e -> e.matchesKey(HUNTER_POI_KEY),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ENTITY_VILLAGER_WORK_FLETCHER));

    public static void init() {}
}
