package dev.annoyance;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import net.minecraft.class_2561; // Text
import net.minecraft.class_332;  // DrawContext
import net.minecraft.class_357;  // SliderWidget
import net.minecraft.class_4185; // ButtonWidget
import net.minecraft.class_437;  // Screen

/** The F7 menu. method_25426 = init, method_25394 = render, method_25432 = removed. */
public class AnnoyanceScreen extends class_437 {
    private final class_4185[] levelButtons = new class_4185[5];

    public AnnoyanceScreen() {
        super(text("Annoyance"));
    }

    @Override
    public void method_25426() {
        int left = field_22789 / 2 - 155;
        int right = field_22789 / 2 + 5;

        button(left, 24, 310, onOffLabel(), b -> {
            Annoyance.enabled = !Annoyance.enabled;
            Annoyance.resetMouse();
            b.method_25355(text(onOffLabel()));
        });

        for (int i = 0; i < 5; i++) {
            int n = i + 1;
            levelButtons[i] = button(left + i * 63, 48, 58, levelLabel(n), b -> {
                Annoyance.setLevel(n);
                method_41843(); // rebuild so the sliders move
            });
        }

        percent(left, 76, "Keys fail", Annoyance.keyFail, v -> Annoyance.keyFail = v);
        percent(right, 76, "Clicks fail", Annoyance.clickFail, v -> Annoyance.clickFail = v);
        percent(left, 100, "Wrong direction", Annoyance.reverseDirection, v -> Annoyance.reverseDirection = v);
        every(right, 100, "Random jump", Annoyance.randomJumpEvery, v -> Annoyance.randomJumpEvery = v);
        every(left, 124, "Hotbar slip", Annoyance.hotbarSlipEvery, v -> Annoyance.hotbarSlipEvery = v);
        every(right, 124, "Mouse glitch", Annoyance.mouseGlitchEvery, v -> Annoyance.mouseGlitchEvery = v);
        slider(left, 148, (Annoyance.mouseGlitchLength - 0.5) / 7.5,
                t -> "Glitch length: " + length(t) + "s",
                t -> Annoyance.mouseGlitchLength = length(t));

        button(field_22789 / 2 - 75, 180, 150, "Done", b -> method_25419());
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        super.method_25394(context, mouseX, mouseY, delta);
        String level = Annoyance.level == 0 ? "Custom" : "Level " + Annoyance.level;
        context.method_27534(field_22793, text("Annoyance - " + level), field_22789 / 2, 9, 0xFFFFFFFF);
    }

    @Override
    public void method_25432() {
        Annoyance.save();
    }

    private static class_2561 text(String s) {
        return class_2561.method_43470(s);
    }

    private static String onOffLabel() {
        return Annoyance.enabled ? "Mod: ON" : "Mod: OFF";
    }

    private static String levelLabel(int n) {
        return Annoyance.level == n ? "> " + n + " <" : "Level " + n;
    }

    private class_4185 button(int x, int y, int width, String label, class_4185.class_4241 action) {
        return method_37063(class_4185.method_46430(text(label), action)
                .method_46434(x, y, width, 20).method_46431());
    }

    private void percent(int x, int y, String name, double current, DoubleConsumer set) {
        slider(x, y, current / 0.5,
                t -> name + ": " + (Math.round(t * 50) == 0 ? "OFF" : Math.round(t * 50) + "%"),
                t -> set.accept(Math.round(t * 50) / 100.0));
    }

    private void every(int x, int y, String name, double current, DoubleConsumer set) {
        slider(x, y, toPosition(current),
                t -> name + ": " + (toSeconds(t) == 0 ? "OFF" : "every " + (int) toSeconds(t) + "s"),
                t -> set.accept(toSeconds(t)));
    }

    // Far left is off; further right is more often (every 300s down to every 5s).
    static double toSeconds(double t) {
        if (t < 0.02) return 0;
        return Math.round(300 * Math.pow(5.0 / 300, (t - 0.02) / 0.98));
    }

    static double toPosition(double seconds) {
        if (seconds <= 0) return 0;
        return 0.02 + 0.98 * Math.log(seconds / 300) / Math.log(5.0 / 300);
    }

    static double length(double t) {
        return 0.5 + Math.round(t * 15) * 0.5;
    }

    private void slider(int x, int y, double position, DoubleFunction<String> label, DoubleConsumer apply) {
        method_37063(new Slider(x, y, Math.max(0, Math.min(1, position)), label, apply));
    }

    private class Slider extends class_357 {
        private final DoubleFunction<String> label;
        private final DoubleConsumer apply;

        Slider(int x, int y, double position, DoubleFunction<String> label, DoubleConsumer apply) {
            super(x, y, 150, 20, text(""), position);
            this.label = label;
            this.apply = apply;
            method_25346();
        }

        @Override
        protected void method_25346() { // updateMessage
            method_25355(text(label.apply(field_22753)));
        }

        @Override
        protected void method_25344() { // applyValue
            apply.accept(field_22753);
            Annoyance.level = 0;
            Annoyance.resetMouse();
            for (int i = 0; i < 5; i++) levelButtons[i].method_25355(text(levelLabel(i + 1)));
        }
    }
}
