package dev.annoyance.mixin;

import dev.annoyance.Annoyance;
import net.minecraft.class_10185; // PlayerInput
import net.minecraft.class_241;   // Vec2f
import net.minecraft.class_310;   // MinecraftClient
import net.minecraft.class_743;   // KeyboardInput
import net.minecraft.class_744;   // Input
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_743.class, remap = false)
public class KeyboardInputMixin extends class_744 {
    // order: forward, backward, left, right
    @Unique private final boolean[] annoyance$held = new boolean[4];
    @Unique private final boolean[] annoyance$reversed = new boolean[4];
    @Unique private int annoyance$jumpTicks;

    // tick
    @Inject(method = "method_3129", at = @At("TAIL"), remap = false)
    private void annoyance$move(CallbackInfo ci) {
        class_310 client = class_310.method_1551();
        if (!Annoyance.enabled || client.field_1724 == null || client.field_1755 != null) return;

        class_10185 in = field_54155;
        boolean[] pressed = {in.comp_3159(), in.comp_3160(), in.comp_3161(), in.comp_3162()};
        boolean[] out = new boolean[4];
        for (int i = 0; i < 4; i++) {
            // each new press gets its own roll, and keeps it until you let go
            if (pressed[i] && !annoyance$held[i]) {
                annoyance$reversed[i] = Annoyance.RANDOM.nextDouble() < Annoyance.reverseDirection;
            }
            annoyance$held[i] = pressed[i];
            if (pressed[i]) out[annoyance$reversed[i] ? (i ^ 1) : i] = true;
        }

        if (Annoyance.roughlyEvery(Annoyance.randomJumpEvery)) annoyance$jumpTicks = 2;
        boolean jump = in.comp_3163();
        if (annoyance$jumpTicks > 0) {
            annoyance$jumpTicks--;
            jump = true;
        }

        if (Annoyance.roughlyEvery(Annoyance.hotbarSlipEvery)) {
            int slot = client.field_1724.method_31548().method_67532();
            int step = Annoyance.RANDOM.nextBoolean() ? 1 : 8; // one right or one left
            client.field_1724.method_31548().method_61496((slot + step) % 9);
        }

        field_54155 = new class_10185(out[0], out[1], out[2], out[3], jump, in.comp_3164(), in.comp_3165());
        float forward = (out[0] ? 1f : 0f) - (out[1] ? 1f : 0f);
        float sideways = (out[2] ? 1f : 0f) - (out[3] ? 1f : 0f);
        field_55868 = new class_241(sideways, forward).method_35581();
    }
}
