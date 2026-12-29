package dev.annoyance.mixin;

import dev.annoyance.Annoyance;
import net.minecraft.class_11910; // MouseInput
import net.minecraft.class_310;   // MinecraftClient
import net.minecraft.class_312;   // Mouse
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_312.class, remap = false)
public class MouseMixin {
    @Shadow(remap = false) private double field_1789; // cursorDeltaX
    @Shadow(remap = false) private double field_1787; // cursorDeltaY

    // updateMouse: turns mouse movement into camera movement
    @Inject(method = "method_1606", at = @At("HEAD"), remap = false)
    private void annoyance$look(double timeDelta, CallbackInfo ci) {
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null || client.field_1755 != null) return;
        double[] d = Annoyance.mouse(field_1789, field_1787, System.currentTimeMillis());
        field_1789 = d[0];
        field_1787 = d[1];
    }

    // onMouseButton
    @Inject(method = "method_1601", at = @At("HEAD"), cancellable = true, remap = false)
    private void annoyance$click(long window, class_11910 input, int action, CallbackInfo ci) {
        class_310 client = class_310.method_1551();
        if (Annoyance.enabled && action == 1 && client.field_1724 != null && client.field_1755 == null
                && Annoyance.RANDOM.nextDouble() < Annoyance.clickFail) {
            ci.cancel();
        }
    }
}
