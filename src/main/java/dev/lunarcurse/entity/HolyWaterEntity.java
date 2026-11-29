package dev.lunarcurse.entity;

import dev.lunarcurse.ModEffects;
import dev.lunarcurse.ModEntities;
import dev.lunarcurse.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** Thrown holy water bottle. Splash radius 4: hurts werewolves, cures fever of players. */
public class HolyWaterEntity extends ThrownItemEntity {
    public HolyWaterEntity(EntityType<? extends HolyWaterEntity> type, World world) { super(type, world); }
    public HolyWaterEntity(World world, LivingEntity owner) { super(ModEntities.HOLY_WATER, owner, world); }

    @Override
    protected Item getDefaultItem() { return ModItems.HOLY_WATER; }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (getWorld() instanceof ServerWorld sw) {
            double r = 4.0;
            for (WerewolfEntity w : sw.getEntitiesByClass(WerewolfEntity.class, getBoundingBox().expand(r), e -> true)) {
                w.damage(sw.getDamageSources().magic(), 10.0f);
            }
            for (PlayerEntity p : sw.getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(r), e -> true)) {
                p.removeStatusEffect(ModEffects.LUNAR_FEVER);
            }
            sw.spawnParticles(ParticleTypes.SPLASH, getX(), getY(), getZ(), 60, 1.5, 0.4, 1.5, 0.1);
            sw.spawnParticles(ParticleTypes.END_ROD, getX(), getY() + 0.3, getZ(), 15, 1.2, 0.5, 1.2, 0.02);
            sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_SPLASH_POTION_BREAK, SoundCategory.PLAYERS, 1f, 1f);
            this.discard();
        }
    }
}
