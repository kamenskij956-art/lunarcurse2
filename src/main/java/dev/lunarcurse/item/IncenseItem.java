package dev.lunarcurse.item;

import dev.lunarcurse.ModEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class IncenseItem extends Item {
    public IncenseItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (player.hasStatusEffect(ModEffects.INCENSE_AURA)) return TypedActionResult.pass(stack);
        if (!world.isClient()) {
            player.addStatusEffect(new StatusEffectInstance(ModEffects.INCENSE_AURA, 20 * 60, 0, false, true, true));
            world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.PLAYERS, 1f, 1f);
        }
        stack.decrementUnlessCreative(1, player);
        return TypedActionResult.success(stack, world.isClient());
    }
}
