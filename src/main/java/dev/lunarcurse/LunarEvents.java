package dev.lunarcurse;

import dev.lunarcurse.entity.AlphaWerewolfEntity;
import dev.lunarcurse.entity.WerewolfEntity;
import dev.lunarcurse.entity.WerewolfPupEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/**
 * Night logic of the curse:
 *  - villagers: infected ones turn into werewolves at night (10% / 10 s, 100% on full moon and Blood Moon)
 *  - players: fever that is not cured becomes infection; infected players transform at night
 *  - Blood Moon every 7th day: everyone infected transforms, an alpha with a pack may appear
 */
public final class LunarEvents {
    private LunarEvents() {}

    public static final int BLOOD_MOON_PERIOD = 7;
    private static Boolean wasNight = null;
    private static boolean wasBlood = false;

    // ---------- time helpers (also used by client mixin) ----------

    public static boolean isBloodMoonDay(long timeOfDay) {
        return (timeOfDay / 24000L) % BLOOD_MOON_PERIOD == BLOOD_MOON_PERIOD - 1;
    }

    /** 0..1 how "red" the night sky should be. */
    public static float bloodFactor(long timeOfDay) {
        if (!isBloodMoonDay(timeOfDay)) return 0f;
        long t = timeOfDay % 24000L;
        if (t < 12000L) return 0f;
        if (t < 14000L) return (t - 12000L) / 2000f;
        if (t < 22500L) return 1f;
        return (24000L - t) / 1500f;
    }

    // ---------- registration ----------

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(s -> { wasNight = null; wasBlood = false; });
        ServerTickEvents.END_WORLD_TICK.register(LunarEvents::tickWorld);
        ServerTickEvents.END_SERVER_TICK.register(LunarEvents::tickServer);

        // A werewolf-form player is a beast: no item use, no block use (doors, chests...).
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            return player.hasStatusEffect(ModEffects.WEREWOLF_FORM) ? TypedActionResult.fail(stack) : TypedActionResult.pass(stack);
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) ->
                player.hasStatusEffect(ModEffects.WEREWOLF_FORM) ? ActionResult.FAIL : ActionResult.PASS);
        // ...but its bite spreads the curse to villagers (25%).
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient() && player.hasStatusEffect(ModEffects.WEREWOLF_FORM)
                    && entity instanceof VillagerEntity v && !v.getCommandTags().contains(LunarCurse.INFECTED_TAG)
                    && world.random.nextFloat() < 0.25f) {
                v.addCommandTag(LunarCurse.INFECTED_TAG);
            }
            return ActionResult.PASS;
        });
        // Guide book on first join (starts the quest line).
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            if (!p.getCommandTags().contains("lunar_curse:guide_given")) {
                p.addCommandTag("lunar_curse:guide_given");
                p.giveItemStack(new ItemStack(ModItems.HUNTER_GUIDE));
            }
        });
    }

    // ---------- world tick: night start / dawn / villagers ----------

    private static void tickWorld(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD) return;
        long tod = world.getTimeOfDay();
        long t = tod % 24000L;
        boolean night = t >= 13000L;
        boolean blood = night && isBloodMoonDay(tod);
        boolean full = night && world.getMoonPhase() == 0;

        if (wasNight == null) { wasNight = night; wasBlood = blood; return; }
        if (night && !wasNight) { onNightStart(world, blood, full); wasBlood = blood; }
        if (!night && wasNight) { onDawn(world, wasBlood); wasBlood = false; }
        wasNight = night;

        if (night && t <= 23000L && world.getTime() % 200L == 0L) {
            transformVillagers(world, blood || full);
        }
    }

    private static void transformVillagers(ServerWorld world, boolean sure) {
        for (VillagerEntity v : world.getEntitiesByType(EntityType.VILLAGER,
                e -> e.isAlive() && e.getCommandTags().contains(LunarCurse.INFECTED_TAG))) {
            if (sure || world.random.nextFloat() < 0.10f) WerewolfEntity.fromVillager(world, v);
        }
    }

    private static void howl(ServerWorld world, ServerPlayerEntity p) {
        world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_WOLF_GROWL, SoundCategory.AMBIENT, 6.0f, 0.4f);
    }

    private static void onNightStart(ServerWorld world, boolean blood, boolean full) {
        for (ServerPlayerEntity p : world.getPlayers()) {
            if (blood) {
                p.sendMessage(Text.translatable("event.lunarcurse.blood_moon").formatted(Formatting.DARK_RED, Formatting.BOLD), true);
                howl(world, p);
            } else if (full) {
                p.sendMessage(Text.translatable("event.lunarcurse.full_moon").formatted(Formatting.DARK_PURPLE), true);
                howl(world, p);
            }
            if (blood && !p.isSpectator() && world.random.nextFloat() < 0.25f) trySpawnAlpha(world, p);
        }
    }

    private static void onDawn(ServerWorld world, boolean wasBloodNight) {
        for (ServerPlayerEntity p : world.getPlayers()) {
            if (wasBloodNight) {
                p.sendMessage(Text.translatable("event.lunarcurse.dawn_blood").formatted(Formatting.GOLD), true);
                if (p.isAlive() && !p.isSpectator()) ModAdvancements.grant(p, "blood_moon");
            }
        }
    }

    private static void trySpawnAlpha(ServerWorld world, ServerPlayerEntity p) {
        if (!world.getEntitiesByType(ModEntities.ALPHA_WEREWOLF, e -> e.squaredDistanceTo(p) < 128.0 * 128.0).isEmpty()) return;
        double ang = world.random.nextDouble() * Math.PI * 2.0;
        int dist = 28 + world.random.nextInt(12);
        int x = MathHelper.floor(p.getX() + Math.cos(ang) * dist);
        int z = MathHelper.floor(p.getZ() + Math.sin(ang) * dist);
        if (!world.isChunkLoaded(x >> 4, z >> 4)) return;
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        AlphaWerewolfEntity alpha = ModEntities.ALPHA_WEREWOLF.create(world);
        if (alpha == null) return;
        alpha.refreshPositionAndAngles(x + 0.5, y, z + 0.5, world.random.nextFloat() * 360f, 0f);
        alpha.setEphemeral(true);
        alpha.setTarget(p);
        world.spawnEntity(alpha);
        for (int i = 0; i < 3; i++) {
            WerewolfPupEntity pup = ModEntities.WEREWOLF_PUP.create(world);
            if (pup == null) continue;
            pup.refreshPositionAndAngles(x + 0.5 + world.random.nextInt(5) - 2, y, z + 0.5 + world.random.nextInt(5) - 2, 0f, 0f);
            pup.setEphemeral(true);
            world.spawnEntity(pup);
        }
        p.sendMessage(Text.translatable("event.lunarcurse.alpha_howl").formatted(Formatting.DARK_RED), true);
    }

    // ---------- players ----------

    private static void tickServer(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) return;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) handlePlayer(server, p);
    }

    private static void handlePlayer(MinecraftServer server, ServerPlayerEntity p) {
        if (p.isSpectator()) return;
        ServerWorld w = p.getServerWorld();
        boolean overworld = w.getRegistryKey() == World.OVERWORLD;
        long tod = w.getTimeOfDay();
        long t = tod % 24000L;
        boolean infected = p.getCommandTags().contains(LunarCurse.INFECTED_TAG);
        boolean formTag = p.getCommandTags().contains(LunarCurse.FORM_TAG);

        // stage 1 -> 2: fever that ran out without a cure becomes infection
        StatusEffectInstance fever = p.getStatusEffect(ModEffects.LUNAR_FEVER);
        if (fever != null && !infected && fever.getDuration() <= 20) {
            p.addCommandTag(LunarCurse.INFECTED_TAG);
            infected = true;
            p.sendMessage(Text.translatable("msg.lunarcurse.infected").formatted(Formatting.DARK_PURPLE), false);
        }
        if (!infected) {
            if (formTag) revert(p);
            return;
        }

        boolean stayForm = overworld && t >= 13000L;                 // beast until dawn
        boolean window = overworld && t >= 13000L && t <= 23000L;    // when the change can start
        if (!stayForm) {
            if (formTag || p.hasStatusEffect(ModEffects.WEREWOLF_FORM)) revert(p);
            return;
        }
        if (formTag) {
            if (!p.hasStatusEffect(ModEffects.WEREWOLF_FORM)) applyForm(p, false); // e.g. milk / respawn
            return;
        }
        if (window && server.getTicks() % 200 == 0) {
            boolean sure = isBloodMoonDay(tod) || w.getMoonPhase() == 0;
            if (sure || w.random.nextFloat() < 0.10f) applyForm(p, true);
        }
    }

    private static void applyForm(ServerPlayerEntity p, boolean announce) {
        p.addCommandTag(LunarCurse.FORM_TAG);
        p.addStatusEffect(new StatusEffectInstance(ModEffects.WEREWOLF_FORM, -1, 0, false, false, true));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
        if (announce) {
            ServerWorld w = p.getServerWorld();
            p.sendMessage(Text.translatable("msg.lunarcurse.transform").formatted(Formatting.RED, Formatting.BOLD), true);
            w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_WOLF_GROWL, SoundCategory.PLAYERS, 3.0f, 0.5f);
            w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1.0, p.getZ(), 30, 0.4, 0.8, 0.4, 0.03);
            ModAdvancements.grant(p, "cursed");
        }
    }

    private static void revert(ServerPlayerEntity p) {
        boolean had = p.getCommandTags().contains(LunarCurse.FORM_TAG) || p.hasStatusEffect(ModEffects.WEREWOLF_FORM);
        p.removeCommandTag(LunarCurse.FORM_TAG);
        p.removeStatusEffect(ModEffects.WEREWOLF_FORM);
        if (had) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            p.sendMessage(Text.translatable("msg.lunarcurse.revert").formatted(Formatting.GOLD), true);
        }
    }

    /** Full cure: fever, infection and werewolf form. */
    public static void cure(ServerPlayerEntity p) {
        boolean wasInfected = p.getCommandTags().contains(LunarCurse.INFECTED_TAG);
        boolean wasForm = p.getCommandTags().contains(LunarCurse.FORM_TAG);
        p.removeCommandTag(LunarCurse.INFECTED_TAG);
        p.removeCommandTag(LunarCurse.FORM_TAG);
        p.removeStatusEffect(ModEffects.LUNAR_FEVER);
        p.removeStatusEffect(ModEffects.WEREWOLF_FORM);
        if (wasForm) p.removeStatusEffect(StatusEffects.NIGHT_VISION);
        p.sendMessage(Text.translatable("msg.lunarcurse.cured").formatted(Formatting.GREEN), true);
        if (wasInfected) ModAdvancements.grant(p, "purified");
    }
}
