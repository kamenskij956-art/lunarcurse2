package dev.lunarcurse.mixin;

import dev.lunarcurse.LunarEvents;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blood Moon: the night sky turns red. */
@Mixin(ClientWorld.class)
public abstract class SkyColorMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void lunarcurse$bloodSky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        ClientWorld world = (ClientWorld) (Object) this;
        if (world.getRegistryKey() != World.OVERWORLD) return;
        float f = LunarEvents.bloodFactor(world.getTimeOfDay());
        if (f <= 0f) return;
        Vec3d c = cir.getReturnValue();
        double r = c.x * (1 - f) + (0.30 + c.x * 0.3) * f;
        double g = c.y * (1 - f) + 0.0 * f;
        double b = c.z * (1 - f) + 0.02 * f;
        cir.setReturnValue(new Vec3d(r, g, b));
    }
}
