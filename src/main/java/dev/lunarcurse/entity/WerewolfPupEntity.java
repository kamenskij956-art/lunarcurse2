package dev.lunarcurse.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.world.World;

/** Small, fast, weak. Appears in packs and is summoned by the alpha. */
public class WerewolfPupEntity extends WerewolfEntity {
    public WerewolfPupEntity(EntityType<? extends WerewolfEntity> type, World world) { super(type, world); }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return WerewolfEntity.createWerewolfAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 12.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.38);
    }

    @Override protected float feverChance() { return 0.15f; }
}
