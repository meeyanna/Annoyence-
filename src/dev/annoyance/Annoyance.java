package dev.annoyance;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/** All the random decisions. No game classes in here. */
public final class Annoyance {
    public static final Random RANDOM = new Random();
    public static boolean enabled = true;

    // Chances are 0.0 - 1.0, times are in seconds.
    public static double keyFail = 0.06;
    public static double clickFail = 0.05;
    public static double reverseDirection = 0.10;
    public static double randomJumpEvery = 45;
    public static double hotbarSlipEvery = 60;
    public static double mouseGlitchEvery = 30;
    public static double mouseGlitchLength = 2.5;

    /** 1-5, or 0 when you've changed a slider yourself. */
    public static int level = 2;

    // key, click, reverse, jump every, hotbar every, mouse every, mouse length
    static final double[][] LEVELS = {
        {0.02, 0.02, 0.04, 120, 180, 75, 1.5},
        {0.06, 0.05, 0.10, 45, 60, 30, 2.5},
        {0.10, 0.08, 0.18, 30, 40, 20, 3.0},
        {0.16, 0.12, 0.28, 18, 22, 12, 3.5},
        {0.25, 0.20, 0.40, 10, 12, 7, 4.0},
    };

    public static void setLevel(int n) {
        double[] v = LEVELS[n - 1];
        level = n;
        keyFail = v[0];
        clickFail = v[1];
        reverseDirection = v[2];
        randomJumpEvery = v[3];
        hotbarSlipEvery = v[4];
        mouseGlitchEvery = v[5];
        mouseGlitchLength = v[6];
        resetMouse();
    }

    /** Ends any current mouse glitch and re-times the next one. */
    public static void resetMouse() {
        glitch = null;
        nextGlitch = 0;
    }

    private static final Set<Integer> deadKeys = new HashSet<>();

    // ---- keys ----
    private static final int RELEASE = 0, PRESS = 1;

    /** True if this keyboard event should be swallowed. */
    public static boolean swallowKey(int key, int action, boolean inGame) {
        if (action == RELEASE) {
            deadKeys.remove(key);
            return false; // releases always go through, so nothing gets stuck down
        }
        if (!enabled || !inGame || isProtected(key)) return false;
        if (action == PRESS) {
            if (RANDOM.nextDouble() < keyFail) {
                deadKeys.add(key);
                return true;
            }
            deadKeys.remove(key);
            return false;
        }
        return deadKeys.contains(key); // key repeat of a dead press
    }

    private static boolean isProtected(int key) {
        return key == 256                    // Escape
            || (key >= 290 && key <= 314);   // F1 - F25
    }

    // ---- mouse ----
    public enum Glitch { TWIST, MIRROR_X, MIRROR_Y, DRIFT, SLUGGISH, TWITCHY }

    private static Glitch glitch;
    private static long glitchEnds;
    private static long nextGlitch;
    private static double driftX, driftY; // mouse units per second
    private static long lastMouse;

    /** Takes raw mouse movement, returns what the game should see. */
    public static double[] mouse(double dx, double dy, long nowMillis) {
        // time since the last frame, so drift speed doesn't depend on FPS
        double seconds = Math.min(Math.max(nowMillis - lastMouse, 0), 100) / 1000.0;
        lastMouse = nowMillis;
        if (!enabled || mouseGlitchEvery <= 0) return new double[] {dx, dy};
        if (nextGlitch == 0) nextGlitch = nowMillis + randomDelay(mouseGlitchEvery);

        if (glitch != null && nowMillis >= glitchEnds) {
            glitch = null;
            nextGlitch = nowMillis + randomDelay(mouseGlitchEvery);
        } else if (glitch == null && nowMillis >= nextGlitch) {
            glitch = Glitch.values()[RANDOM.nextInt(Glitch.values().length)];
            glitchEnds = nowMillis + (long) (mouseGlitchLength * 1000 * (0.6 + RANDOM.nextDouble() * 0.8));
            double angle = RANDOM.nextDouble() * Math.PI * 2;
            driftX = Math.cos(angle) * 80;
            driftY = Math.sin(angle) * 40;
        }
        return glitch == null ? new double[] {dx, dy} : apply(glitch, dx, dy, seconds);
    }

    static double[] apply(Glitch g, double dx, double dy, double seconds) {
        return switch (g) {
            case TWIST -> new double[] {-dy, dx};       // mouse left looks up
            case MIRROR_X -> new double[] {-dx, dy};
            case MIRROR_Y -> new double[] {dx, -dy};
            case DRIFT -> new double[] {dx + driftX * seconds, dy + driftY * seconds};
            case SLUGGISH -> new double[] {dx * 0.35, dy * 0.35};
            case TWITCHY -> new double[] {dx * 2.2, dy * 2.2};
        };
    }

    /** Random wait between 50% and 150% of the average. */
    private static long randomDelay(double averageSeconds) {
        return (long) (averageSeconds * 1000 * (0.5 + RANDOM.nextDouble()));
    }

    /** Call 20 times a second; true about once every `seconds`. */
    public static boolean roughlyEvery(double seconds) {
        return seconds > 0 && RANDOM.nextDouble() < 1.0 / (seconds * 20);
    }

    // ---- config ----
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("annoyance.properties");
    }

    public static void loadConfig() {
        Path file = file();
        if (!Files.exists(file)) {
            save();
            return;
        }
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file)) {
            p.load(in);
        } catch (IOException e) {
            System.err.println("[annoyance] could not read config, using defaults: " + e);
            return;
        }
        enabled = !"false".equals(p.getProperty("enabled"));
        level = (int) read(p, "level", 0);
        if (level < 0 || level > LEVELS.length) level = 0;
        keyFail = read(p, "keyFailChance", keyFail);
        clickFail = read(p, "clickFailChance", clickFail);
        reverseDirection = read(p, "reverseDirectionChance", reverseDirection);
        randomJumpEvery = read(p, "randomJumpEverySeconds", randomJumpEvery);
        hotbarSlipEvery = read(p, "hotbarSlipEverySeconds", hotbarSlipEvery);
        mouseGlitchEvery = read(p, "mouseGlitchEverySeconds", mouseGlitchEvery);
        mouseGlitchLength = read(p, "mouseGlitchLengthSeconds", mouseGlitchLength);
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled));
        p.setProperty("level", String.valueOf(level));
        p.setProperty("keyFailChance", String.valueOf(keyFail));
        p.setProperty("clickFailChance", String.valueOf(clickFail));
        p.setProperty("reverseDirectionChance", String.valueOf(reverseDirection));
        p.setProperty("randomJumpEverySeconds", String.valueOf(randomJumpEvery));
        p.setProperty("hotbarSlipEverySeconds", String.valueOf(hotbarSlipEvery));
        p.setProperty("mouseGlitchEverySeconds", String.valueOf(mouseGlitchEvery));
        p.setProperty("mouseGlitchLengthSeconds", String.valueOf(mouseGlitchLength));
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (Writer out = Files.newBufferedWriter(file)) {
                p.store(out, "Annoyance settings. Press F7 in game to change them.");
            }
        } catch (IOException e) {
            System.err.println("[annoyance] could not save config: " + e);
        }
    }

    private static double read(Properties p, String name, double fallback) {
        try {
            return Double.parseDouble(p.getProperty(name, "").trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
