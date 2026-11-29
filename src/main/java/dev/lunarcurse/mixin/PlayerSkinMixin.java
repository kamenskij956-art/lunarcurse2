package dev.lunarcurse.mixin;

import dev.lunarcurse.LunarCurse;
import dev.lunarcurse.ModEffects;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Transformed players are drawn with the werewolf skin. */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class PlayerSkinMixin {
    @Unique
    private static final SkinTextures LUNAR_WEREWOLF_SKIN = new SkinTextures(
            LunarCurse.id("textures/entity/werewolf_player.png"), null, null, null, SkinTextures.Model.WIDE, true);

    @Inject(method = "getSkinTextures", at = @At("HEAD"), cancellable = true, require = 0)
    private void lunarcurse$werewolfSkin(CallbackInfoReturnable<SkinTextures> cir) {
        if (((LivingEntity) (Object) this).hasStatusEffect(ModEffects.WEREWOLF_FORM)) {
            cir.setReturnValue(LUNAR_WEREWOLF_SKIN);
        }
    }
}
