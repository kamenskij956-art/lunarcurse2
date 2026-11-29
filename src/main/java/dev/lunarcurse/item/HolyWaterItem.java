package dev.lunarcurse.item;

import dev.lunarcurse.entity.HolyWaterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Throwable bottle. Splash: damages werewolves, cures fever of nearby players. */
public class HolyWaterItem extends Item {
    public HolyWaterItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SPLASH_POTION_THROW,
                SoundCategory.PLAYERS, 0.5f, 0.4f / (world.getRandom().nextFloat() * 0.4f + 0.8f));
        if (!world.isClient()) {
            HolyWaterEntity e = new HolyWaterEntity(world, player);
            e.setItem(stack.copyWithCount(1));
            e.setVelocity(player, player.getPitch(), player.getYaw(), -20.0f, 0.5f, 1.0f);
            world.spawnEntity(e);
        }
        stack.decrementUnlessCreative(1, player);
        return TypedActionResult.success(stack, world.isClient());
    }
}
