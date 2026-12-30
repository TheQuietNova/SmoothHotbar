package io.github.thequietnova.smoothhotbar;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/**
 * Tiny client-side config: config/smoothhotbar.cfg
 *   enabled=true
 *   smoothness=60   (0 = vanilla instant jump, 100 = slowest/smoothest slide)
 *   debug=false
 *
 * Editable in game through ConfigGui (via the Mods list settings button, or an
 * optionally bound key in Options -> Controls) as well as by hand.
 */
public final class Config {

    public static boolean enabled = true;
    public static int smoothness = 60;
    public static boolean debug = false;
    public static volatile boolean loaded = false;

    private static File cfgFile = null;

    private Config() {}

    /** Time constant of the slide in seconds; grows with smoothness. */
    public static float tauSeconds() {
        int s = smoothness;
        if (s < 1) s = 1;
        if (s > 100) s = 100;
        return (s / 100f) * 0.15f;
    }

    public static synchronized void load(File file) {
        cfgFile = file;
        Properties p = new Properties();
        boolean dirty = false;
        try {
            if (file != null && file.isFile()) {
                InputStream in = new FileInputStream(file);
                try {
                    p.load(in);
                } finally {
                    in.close();
                }
            } else {
                dirty = true;
            }
            if (!p.containsKey("enabled")) {
                p.setProperty("enabled", "true");
                dirty = true;
            }
            if (!p.containsKey("smoothness")) {
                p.setProperty("smoothness", "60");
                dirty = true;
            }
            if (!p.containsKey("debug")) {
                p.setProperty("debug", "false");
                dirty = true;
            }
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true").trim());
            debug = Boolean.parseBoolean(p.getProperty("debug", "false").trim());
            try {
                smoothness = Integer.parseInt(p.getProperty("smoothness", "60").trim());
            } catch (NumberFormatException e) {
                smoothness = 60;
            }
            if (smoothness < 0) smoothness = 0;
            if (smoothness > 100) smoothness = 100;
        } catch (Throwable ignored) {
            enabled = true;
            smoothness = 60;
            debug = false;
        }
        loaded = true;
        if (dirty) save();
    }

    /** Writes the current values back to config/smoothhotbar.cfg. */
    public static synchronized void save() {
        File file = cfgFile;
        if (file == null) {
            try {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.func_71410_x();
                if (mc != null && mc.field_71412_D != null) {
                    file = new File(mc.field_71412_D, "config" + File.separator + "smoothhotbar.cfg");
                    cfgFile = file;
                }
            } catch (Throwable ignored) {
                // fall through
            }
        }
        if (file == null) return;
        try {
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            Properties p = new Properties();
            p.setProperty("enabled", Boolean.toString(enabled));
            p.setProperty("smoothness", Integer.toString(smoothness));
            p.setProperty("debug", Boolean.toString(debug));
            OutputStream out = new FileOutputStream(file);
            try {
                p.store(out, "Smooth Hotbar (1.7.10 port) - client side only");
            } finally {
                out.close();
            }
        } catch (Throwable ignored) {
            // keep running with in-memory values
        }
    }

    /** Fallback load, in case the HUD renders before mod preInit (should not happen). */
    public static void ensureLoaded() {
        if (loaded) return;
        File f = null;
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.func_71410_x();
            if (mc != null && mc.field_71412_D != null) {
                f = new File(mc.field_71412_D, "config" + File.separator + "smoothhotbar.cfg");
            }
        } catch (Throwable ignored) {
            // fall through
        }
        if (f != null) load(f);
    }
}
