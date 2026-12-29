package dev.annoyance.mixin;

import dev.annoyance.Annoyance;
import dev.annoyance.AnnoyanceScreen;
import net.minecraft.class_11908; // KeyInput
import net.minecraft.class_2561;  // Text
import net.minecraft.class_309;   // Keyboard
import net.minecraft.class_310;   // MinecraftClient
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_309.class, remap = false)
public class KeyboardMixin {
    // onKey
    @Inject(method = "method_1466", at = @At("HEAD"), cancellable = true, remap = false)
    private void annoyance$onKey(long window, int action, class_11908 input, CallbackInfo ci) {
        class_310 client = class_310.method_1551();
        boolean inGame = client.field_1724 != null && client.field_1755 == null;
        int key = input.comp_4795();

        if (key == 296 && action == 1 && inGame) { // F7: settings menu
            client.method_1507(new AnnoyanceScreen());
            ci.cancel();
            return;
        }

        if (key == 297 && action == 1 && inGame) { // F8
            Annoyance.enabled = !Annoyance.enabled;
            client.field_1724.method_7353(class_2561.method_43470(
                    Annoyance.enabled ? "Annoyance: ON" : "Annoyance: OFF"), true);
            Annoyance.save();
        }
        if (Annoyance.swallowKey(key, action, inGame)) ci.cancel();
    }
}
