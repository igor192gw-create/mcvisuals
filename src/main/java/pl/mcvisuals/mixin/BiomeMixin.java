package pl.mcvisuals.mixin;

import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.mcvisuals.Config;

@Mixin(Biome.class)
public class BiomeMixin {
    @Inject(method = "getFogColor", at = @At("HEAD"), cancellable = true)
    private void mcvisuals$horizon(CallbackInfoReturnable<Integer> cir) {
        if (Config.INSTANCE.skyOn) cir.setReturnValue(Config.INSTANCE.sky(1.3f) & 0xFFFFFF);
    }
}
