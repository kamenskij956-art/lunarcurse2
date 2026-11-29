package dev.lunarcurse.effect;

import dev.lunarcurse.entity.WerewolfEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

/** Burning incense: smoke around the player; werewolves within 6 blocks are slowed and weakened. */
public class IncenseAuraEffect extends StatusEffect {
    public IncenseAuraEffect() { super(StatusEffectCategory.BENEFICIAL, 0xB8B8C8); }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) { return duration % 20 == 0; }

    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, entity.getX(), entity.getY() + 1.0, entity.getZ(), 4, 0.6, 0.4, 0.6, 0.01);
            for (WerewolfEntity w : sw.getEntitiesByClass(WerewolfEntity.class, entity.getBoundingBox().expand(6.0), e -> true)) {
                w.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
                w.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0));
            }
        }
        return true;
    }
}
