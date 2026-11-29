package dev.lunarcurse.entity;

import dev.lunarcurse.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Pack leader (boss). Summons pups while fighting, enrages below half health, retreats at dawn. */
public class AlphaWerewolfEntity extends WerewolfEntity {
    private final ServerBossBar bossBar = new ServerBossBar(this.getDisplayName(), BossBar.Color.RED, BossBar.Style.NOTCHED_10);
    private int summonCooldown = 200;
    private boolean enraged;

    public AlphaWerewolfEntity(EntityType<? extends WerewolfEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 50;
        this.ephemeral = true;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return WerewolfEntity.createWerewolfAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 150.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.6)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override protected float feverChance() { return 0.50f; }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld sw)) return;
        bossBar.setPercent(getHealth() / getMaxHealth());

        if (!enraged && getHealth() < getMaxHealth() * 0.5f) {
            enraged = true;
            addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 600, 1));
            addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 600, 0));
            sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_WOLF_GROWL, SoundCategory.HOSTILE, 4f, 0.3f);
            sw.spawnParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 2.0, getZ(), 20, 0.5, 0.5, 0.5, 0.1);
        }

        if (getTarget() != null && --summonCooldown <= 0) {
            summonCooldown = enraged ? 260 : 400;
            int nearby = sw.getEntitiesByClass(WerewolfPupEntity.class, getBoundingBox().expand(24.0), e -> true).size();
            if (nearby < 5) {
                sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_WOLF_GROWL, SoundCategory.HOSTILE, 5f, 0.4f);
                for (int i = 0; i < 2; i++) {
                    WerewolfPupEntity pup = ModEntities.WEREWOLF_PUP.create(sw);
                    if (pup == null) continue;
                    pup.refreshPositionAndAngles(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, random.nextFloat() * 360f, 0f);
                    pup.setEphemeral(true);
                    pup.setTarget(getTarget());
                    sw.spawnEntity(pup);
                }
            }
        }
    }

    @Override
    public void setCustomName(@Nullable Text name) {
        super.setCustomName(name);
        bossBar.setName(this.getDisplayName());
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bossBar.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        bossBar.clearPlayers();
    }
}
