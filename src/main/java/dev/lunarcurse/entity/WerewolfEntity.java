package dev.lunarcurse.entity;

import dev.lunarcurse.LunarCurse;
import dev.lunarcurse.LunarEvents;
import dev.lunarcurse.ModArmorMaterials;
import dev.lunarcurse.ModEffects;
import dev.lunarcurse.ModEntities;
import dev.lunarcurse.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Base werewolf. Zombie AI, custom model (client). Pups / white / alpha extend this. */
public class WerewolfEntity extends ZombieEntity {
    /** NBT of the villager this werewolf came from (null = wild werewolf). */
    @Nullable protected NbtCompound storedVillager;
    /** Wild/summoned werewolves vanish at dawn instead of reverting. */
    protected boolean ephemeral;

    public WerewolfEntity(EntityType<? extends ZombieEntity> type, World world) { super(type, world); }

    public static DefaultAttributeContainer.Builder createWerewolfAttributes() {
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0.0);
    }

    public void setEphemeral(boolean value) { this.ephemeral = value; }

    /** Chance to give lunar fever on a hit (reduced by silver armor). */
    protected float feverChance() { return 0.30f; }

    // ---------- spawning ----------

    public static boolean canSpawnHere(EntityType<? extends WerewolfEntity> type, ServerWorldAccess world,
                                       SpawnReason reason, BlockPos pos, Random random) {
        long tod = world.getLunarTime();
        long t = tod % 24000L;
        boolean night = t >= 13000L && t <= 23000L;
        boolean moon = world.getMoonPhase() == 0 || LunarEvents.isBloodMoonDay(tod);
        return night && moon && HostileEntity.canSpawnInDark(type, world, reason, pos, random);
    }

    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason reason, @Nullable EntityData data) {
        if (reason == SpawnReason.NATURAL || reason == SpawnReason.CHUNK_GENERATION) ephemeral = true;
        return super.initialize(world, difficulty, reason, data);
    }

    @Override public void setBaby(boolean baby) { /* werewolves are never zombie-babies; pups are their own entity */ }
    @Override protected boolean burnsInDaylight() { return false; }

    // ---------- villager <-> werewolf ----------

    public static void fromVillager(ServerWorld world, VillagerEntity villager) {
        NbtCompound saved = new NbtCompound();
        villager.writeNbt(saved);
        WerewolfEntity w = ModEntities.WEREWOLF.create(world);
        if (w == null) return;
        w.storedVillager = saved;
        w.setPersistent();
        w.refreshPositionAndAngles(villager.getX(), villager.getY(), villager.getZ(), villager.getYaw(), villager.getPitch());
        if (villager.hasCustomName()) w.setCustomName(villager.getCustomName());
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, villager.getX(), villager.getY() + 1.0, villager.getZ(), 25, 0.3, 0.6, 0.3, 0.03);
        world.playSound(null, villager.getBlockPos(), SoundEvents.ENTITY_WOLF_GROWL, SoundCategory.HOSTILE, 1.2f, 0.7f);
        villager.discard();
        world.spawnEntity(w);
    }

    protected void revert(ServerWorld world) {
        VillagerEntity v = EntityType.VILLAGER.create(world);
        if (v == null || storedVillager == null) return;
        v.readNbt(storedVillager); // profession, trades, xp and infection tag come back
        v.refreshPositionAndAngles(getX(), getY(), getZ(), getYaw(), getPitch());
        v.setVelocity(0, 0, 0);
        world.spawnParticles(ParticleTypes.POOF, getX(), getY() + 1.0, getZ(), 20, 0.3, 0.6, 0.3, 0.02);
        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_ZOMBIE_VILLAGER_CONVERTED, SoundCategory.NEUTRAL, 1f, 1.2f);
        this.discard();
        world.spawnEntity(v);
    }

    protected void vanish(ServerWorld world) {
        world.spawnParticles(ParticleTypes.POOF, getX(), getY() + 1.0, getZ(), 25, 0.4, 0.8, 0.4, 0.02);
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && age % 20 == 0 && getWorld() instanceof ServerWorld sw) {
            boolean day = sw.getRegistryKey() == World.OVERWORLD && sw.getTimeOfDay() % 24000L < 13000L;
            if (day) {
                if (storedVillager != null) revert(sw);
                else if (ephemeral) vanish(sw);
            }
        }
    }

    // ---------- targeting ----------

    @Override
    public boolean canTarget(LivingEntity target) {
        if (target.hasStatusEffect(ModEffects.WEREWOLF_FORM)) return false;                 // pack-mates
        if (target instanceof WerewolfEntity) return false;
        if (target instanceof VillagerEntity v && v.getCommandTags().contains(LunarCurse.INFECTED_TAG)) return false;
        return super.canTarget(target);
    }

    // ---------- sounds ----------

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_WOLF_GROWL; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_WOLF_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_WOLF_DEATH; }

    // ---------- combat ----------

    private static int silverPieces(PlayerEntity p) {
        int n = 0;
        for (ItemStack s : p.getArmorItems()) {
            if (s.getItem() instanceof ArmorItem a && a.getMaterial().equals(ModArmorMaterials.SILVER)) n++;
        }
        return n;
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (target instanceof PlayerEntity defender) {
            for (Hand h : Hand.values()) {
                ItemStack s = defender.getStackInHand(h);
                if (s.isOf(ModItems.HOLY_CROSS)) {
                    s.damage(1, defender, h == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                    getWorld().playSound(null, defender.getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1f, 1.2f);
                    return false;
                }
            }
        }
        boolean hit = super.tryAttack(target);
        if (hit && !getWorld().isClient) {
            if (target instanceof PlayerEntity bitten && !bitten.hasStatusEffect(ModEffects.WEREWOLF_FORM)) {
                float chance = feverChance() - 0.075f * silverPieces(bitten); // full silver set = immune
                if (chance > 0f && this.random.nextFloat() < chance) {
                    bitten.addStatusEffect(new StatusEffectInstance(ModEffects.LUNAR_FEVER, 20 * 180));
                }
            } else if (target instanceof VillagerEntity victim && !victim.getCommandTags().contains(LunarCurse.INFECTED_TAG)
                    && this.random.nextFloat() < 0.25f) {
                victim.addCommandTag(LunarCurse.INFECTED_TAG); // natural spread: 25% per bite
                if (getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.SMOKE, victim.getX(), victim.getY() + 1.0, victim.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
                }
            }
        }
        return hit;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.getAttacker() instanceof LivingEntity a && a.getMainHandStack().isOf(ModItems.SILVER_SWORD)) {
            amount *= 2.5f;
        } else if (source.getSource() instanceof PersistentProjectileEntity arrow && arrow.getItemStack().isOf(ModItems.SILVER_ARROW)) {
            amount *= 2.5f;
        }
        return super.damage(source, amount);
    }

    // ---------- NBT ----------

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (storedVillager != null) nbt.put("StoredVillager", storedVillager);
        nbt.putBoolean("Ephemeral", ephemeral);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        storedVillager = nbt.contains("StoredVillager", NbtElement.COMPOUND_TYPE) ? nbt.getCompound("StoredVillager") : null;
        ephemeral = nbt.getBoolean("Ephemeral");
    }
}
