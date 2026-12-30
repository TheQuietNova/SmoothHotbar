package io.github.thequietnova.smoothhotbar;

import java.util.Arrays;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Opens ConfigGui when the config key is pressed in game. No key is bound by default;
 * bind "Smooth Hotbar settings" yourself under Options -> Controls -> Smooth Hotbar,
 * or use the mod's settings button on the Mods list.
 */
public final class KeyHandler {

    public static KeyBinding openConfigKey;

    private boolean wasDown = false;

    /** Same effect as FML's ClientRegistry.registerKeyBinding, done directly on GameSettings.keyBindings. */
    public static void register() {
        openConfigKey = new KeyBinding("Smooth Hotbar settings", Keyboard.KEY_NONE, "Smooth Hotbar");
        Minecraft mc = Minecraft.func_71410_x();
        if (mc == null || mc.field_71474_y == null || mc.field_71474_y.field_74324_K == null) return;
        KeyBinding[] list = mc.field_71474_y.field_74324_K;
        for (int i = 0; i < list.length; i++) {
            if (list[i] == openConfigKey) return;
        }
        KeyBinding[] grown = Arrays.copyOf(list, list.length + 1);
        grown[list.length] = openConfigKey;
        mc.field_71474_y.field_74324_K = grown;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || openConfigKey == null) return;
        if (openConfigKey.func_151469_h() < 0) return; // unbound by default

        boolean down = openConfigKey.func_151470_d();
        boolean edge = down && !wasDown;
        wasDown = down;
        if (!edge) return;

        Minecraft mc = Minecraft.func_71410_x();
        if (mc != null && mc.field_71462_r == null && mc.field_71439_g != null) {
            mc.func_147108_a(new ConfigGui());
        }
    }
}
