package pl.mcvisuals.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.mcvisuals.Config;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void mcvisuals$sky(Vec3d pos, float delta, CallbackInfoReturnable<Vec3d> cir) {
        if (Config.INSTANCE.skyOn) cir.setReturnValue(Vec3d.unpackRgb(Config.INSTANCE.sky(1f) & 0xFFFFFF));
    }
}
