package dev.lunarcurse;

import dev.lunarcurse.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.Heightmap;

public class ModEntities {
    public static final EntityType<WerewolfEntity> WEREWOLF = reg("werewolf",
            EntityType.Builder.<WerewolfEntity>create(WerewolfEntity::new, SpawnGroup.MONSTER).dimensions(0.6f, 1.95f).maxTrackingRange(8));
    public static final EntityType<WerewolfPupEntity> WEREWOLF_PUP = reg("werewolf_pup",
            EntityType.Builder.<WerewolfPupEntity>create(WerewolfPupEntity::new, SpawnGroup.MONSTER).dimensions(0.4f, 1.3f).maxTrackingRange(8));
    public static final EntityType<WhiteWerewolfEntity> WHITE_WEREWOLF = reg("werewolf_white",
            EntityType.Builder.<WhiteWerewolfEntity>create(WhiteWerewolfEntity::new, SpawnGroup.MONSTER).dimensions(0.6f, 1.95f).maxTrackingRange(8));
    public static final EntityType<AlphaWerewolfEntity> ALPHA_WEREWOLF = reg("werewolf_alpha",
            EntityType.Builder.<AlphaWerewolfEntity>create(AlphaWerewolfEntity::new, SpawnGroup.MONSTER).dimensions(0.9f, 2.9f).maxTrackingRange(10));
    public static final EntityType<HolyWaterEntity> HOLY_WATER = reg("holy_water",
            EntityType.Builder.<HolyWaterEntity>create(HolyWaterEntity::new, SpawnGroup.MISC).dimensions(0.25f, 0.25f).maxTrackingRange(4).trackingTickInterval(10));

    private static <T extends Entity> EntityType<T> reg(String name, EntityType.Builder<T> b) {
        return Registry.register(Registries.ENTITY_TYPE, LunarCurse.id(name), b.build(name));
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(WEREWOLF, WerewolfEntity.createWerewolfAttributes());
        FabricDefaultAttributeRegistry.register(WEREWOLF_PUP, WerewolfPupEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WHITE_WEREWOLF, WhiteWerewolfEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ALPHA_WEREWOLF, AlphaWerewolfEntity.createAttributes());
        SpawnRestriction.register(WEREWOLF, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, WerewolfEntity::canSpawnHere);
        SpawnRestriction.register(WEREWOLF_PUP, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, WerewolfEntity::canSpawnHere);
        SpawnRestriction.register(WHITE_WEREWOLF, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, WerewolfEntity::canSpawnHere);
    }
}
