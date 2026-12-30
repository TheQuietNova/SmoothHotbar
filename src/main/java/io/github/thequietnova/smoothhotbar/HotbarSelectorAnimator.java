package io.github.thequietnova.smoothhotbar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.GuiIngameForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

/**
 * Slides the hotbar selection frame between slots instead of snapping it.
 *
 * Normal moves (wheel, number keys, fast scroll coalescing several notches into one frame) always slide straight
 * from the old slot to the new slot, in the direction of the slot change. The wrap-around (frame leaves through
 * one end of the hotbar while the same frame enters from the other end) is used ONLY for an actual edge-to-edge
 * move: slot 0 -> slot 8 slides left, slot 8 -> slot 0 slides right.
 *
 * The hotbar is drawn by GuiIngameForge.renderHotbar: first the 182x22 hotbar background, then the 24x22
 * selection frame at (width/2 - 92 + slot * 20, height - 23). The frame draw call is redirected here.
 * Selection logic itself stays instant and vanilla (InventoryPlayer.currentItem).
 */
public final class HotbarSelectorAnimator {

    private static final Logger LOG = LogManager.getLogger("SmoothHotbar");

    private static final int SLOTS = 9;
    private static final int SLOT_W = 20;
    /** Width of the area the frame may visibly occupy: 24px frame at slot 0 .. slot 8 (184px). */
    private static final int VIEW_W = 184;

    /** Max lag (in slots) the frame may trail behind the selection while scrolling fast. */
    private static final float MAX_SCROLL_LAG = 0.4f;
    /** Lower bound of the adaptive time constant, so very fast scrolling still shows a short slide. */
    private static final float MIN_TAU = 0.02f;
    /** Gap (seconds) between two slot changes that still counts as one continuous scroll. */
    private static final float SCROLL_GAP = 0.35f;
    /** Time constant (seconds) for fading the scrolling-speed estimate out after scrolling stops. */
    private static final float SCROLL_SPEED_DECAY = 0.18f;

    private static boolean init = false;
    private static EntityPlayer lastPlayer = null;
    /**
     * Drawn position in slot units (unwrapped virtual coordinate). It may sit slightly outside [0, 8] while a
     * wrap-around is in progress (e.g. -1 while sliding from slot 0 to slot 8), and is normalised back to
     * [0, 8] as soon as the slide finishes. Rendering maps it modulo 9.
     */
    private static float shownSlot = 0f;
    /** Target integer position; may be -1 or 9 transiently during an edge wrap-around. */
    private static int targetSlot = 0;
    /** Raw slot (0..8) the target was last derived from. */
    private static int lastSeenSlot = 0;
    private static long lastFrameNs = 0L;
    /** Estimated scrolling speed in slots per second while the user keeps rolling or tapping number keys. */
    private static float scrollSpeed = 0f;
    private static long lastTargetChangeNs = 0L;

    private static long frames = 0L;
    private static int lastLoggedTarget = Integer.MIN_VALUE;
    private static int lastLoggedStep = 0;

    private HotbarSelectorAnimator() {}

    private static void drawTextured(GuiIngameForge gui, int x, int y, int u, int v, int w, int h) {
        ((Gui) (Object) gui).func_73729_b(x, y, u, v, w, h);
    }

    /** Called from the mixin in place of the vanilla selection-frame draw call. */
    public static void drawFrame(GuiIngameForge gui, int x, int y, int u, int v, int w, int h) {
        if (!Config.loaded) Config.ensureLoaded();

        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayer player = mc == null ? null : mc.field_71439_g;
        if (player == null || !Config.enabled || Config.smoothness <= 0) {
            init = false;
            lastPlayer = null;
            lastFrameNs = 0L;
            drawTextured(gui, x, y, u, v, w, h);
            return;
        }

        int slot = player.field_71071_by.field_70461_c; // InventoryPlayer.currentItem
        if (slot < 0) slot = 0;
        if (slot >= SLOTS) slot = SLOTS - 1;

        long now = System.nanoTime();
        float dt = lastFrameNs == 0L ? 0f : (now - lastFrameNs) / 1000000000f;
        lastFrameNs = now;

        // Snap whenever there is no continuous animation history: first frame, player change, an open screen
        // covering the HUD, or a long pause (F1, pause menu, alt-tab, world load, ...).
        boolean snap = !init || player != lastPlayer || dt <= 0f || dt > 0.5f || mc.field_71462_r != null;
        int step = 0;
        if (snap) {
            shownSlot = slot;
            targetSlot = slot;
            lastSeenSlot = slot;
            scrollSpeed = 0f;
            lastTargetChangeNs = 0L;
            init = true;
            lastPlayer = player;
        } else {
            if (slot != lastSeenSlot) {
                int oldSlot = lastSeenSlot;
                // Edge-to-edge moves wrap around the ring of 9 slots: 0 -> 8 goes left, 8 -> 0 goes right.
                // Every other change (including several wheel notches handled in the same frame, or number-key
                // jumps) moves straight through the slots between old and new, never wrapping.
                if (oldSlot == 0 && slot == SLOTS - 1) {
                    step = -1;
                } else if (oldSlot == SLOTS - 1 && slot == 0) {
                    step = 1;
                } else {
                    step = slot - oldSlot;
                }
                targetSlot += step;
                lastSeenSlot = slot;

                // Track how fast the target itself is moving (slots per second). Consecutive changes within
                // SCROLL_GAP form a continuous scroll (fast wheel, held / mashed number keys); an isolated
                // change (single click) resets the estimate so normal scrolling keeps the configured feel.
                float gap = lastTargetChangeNs == 0L ? 1f : (now - lastTargetChangeNs) / 1e9f;
                if (gap > 0f && gap <= SCROLL_GAP) {
                    float inst = Math.abs((float) step) / gap;
                    scrollSpeed = scrollSpeed <= 0f ? inst : scrollSpeed * 0.35f + inst * 0.65f;
                } else {
                    scrollSpeed = 0f;
                }
                lastTargetChangeNs = now;
            }
            if (dt > 0.1f) dt = 0.1f;

            // Fast scrolling: shorten the time constant so the frame keeps up with the target.
            // An exponential slide trails its target by roughly speed * tau at steady state, so capping
            // tau at MAX_SCROLL_LAG / speed keeps the frame within MAX_SCROLL_LAG slots of the selection
            // however fast the user scrolls, while a single slow change still uses the configured tau.
            float tau = Config.tauSeconds();
            if (scrollSpeed > 0f) {
                float adaptive = MAX_SCROLL_LAG / scrollSpeed;
                if (adaptive < tau) tau = Math.max(adaptive, MIN_TAU);
                scrollSpeed *= (float) Math.exp(-dt / SCROLL_SPEED_DECAY);
                if (scrollSpeed < 0.05f) scrollSpeed = 0f;
            }
            float delta = targetSlot - shownSlot;
            if (delta != 0f) {
                shownSlot += delta * (1f - (float) Math.exp(-dt / tau));
                if (Math.abs(targetSlot - shownSlot) < 0.002f) {
                    // Settled: fold the virtual coordinate back into [0, 8] so it can never drift.
                    int norm = ((targetSlot % SLOTS) + SLOTS) % SLOTS;
                    shownSlot = norm;
                    targetSlot = norm;
                }
            }
        }

        if (Config.debug) {
            frames++;
            if (slot != lastLoggedTarget || step != lastLoggedStep) {
                lastLoggedTarget = slot;
                lastLoggedStep = step;
                LOG.info("[SH] target=" + slot + " unwrapped=" + targetSlot + " step=" + step + " shown="
                        + String.format(java.util.Locale.ROOT, "%.3f", shownSlot) + " x=" + x + " y=" + y);
            } else if ((frames % 600L) == 0L) {
                LOG.info("[SH] hook alive frames=" + frames + " target=" + slot + " shown="
                        + String.format(java.util.Locale.ROOT, "%.3f", shownSlot) + " x=" + x + " y=" + y);
            }
        }

        // At rest: draw the vanilla frame unchanged, at the exact vanilla position.
        if (Math.abs(targetSlot - shownSlot) < 1e-4f) {
            shownSlot = targetSlot;
            drawTextured(gui, x, y, u, v, w, h);
            return;
        }

        // x is the vanilla frame position for the *current* slot: baseX + slot * 20.
        int baseX = x - slot * SLOT_W;

        // Visual position on the ring of 9 slots, in [0, 9). A wrap-around is just a continuous coordinate
        // crossing 0 / 9: the copy that leaves one side and the copy that enters from the other side are the
        // same frame at positions p and p -/+ 9 slots.
        float pos = shownSlot;
        pos -= (float) Math.floor(pos / SLOTS) * SLOTS;

        int scale = 1;
        try {
            scale = new ScaledResolution(mc, mc.field_71443_c, mc.field_71440_d).func_78325_e();
        } catch (Throwable ignored) {
            // fall back to 1
        }
        if (scale < 1) scale = 1;

        int left = baseX;
        int right = baseX + VIEW_W;

        // Collect visible copies and snap their x to whole device pixels. Snapping to device pixels (instead of
        // translating by arbitrary sub-pixel amounts) keeps every texel on exact pixel boundaries, so the
        // 24x22 frame stays crisp while sliding instead of shimmering / tearing at the edges.
        float[] drawX = new float[3];
        int drawCount = 0;
        boolean needClip = false;
        for (int k = -1; k <= 1; k++) {
            float p = baseX + pos * SLOT_W + k * SLOTS * SLOT_W;
            // Snap the frame's left edge to the device pixel grid.
            float snapped = Math.round(p * scale) / (float) scale;
            if (snapped + w <= left || snapped >= right) continue;
            if (snapped < left || snapped + w > right) needClip = true;
            drawX[drawCount++] = snapped;
        }

        // x, y, w, h are integer GUI pixels, so the scissor rectangle is exact.
        boolean scissor = false;
        if (needClip) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(left * scale, mc.field_71440_d - (y + h) * scale, (right - left) * scale, h * scale);
            scissor = true;
        }
        try {
            for (int i = 0; i < drawCount; i++) {
                int xi = (int) Math.floor(drawX[i]);
                float frac = drawX[i] - xi;
                if (frac != 0f) {
                    GL11.glPushMatrix();
                    GL11.glTranslatef(frac, 0f, 0f);
                    drawTextured(gui, xi, y, u, v, w, h);
                    GL11.glPopMatrix();
                } else {
                    drawTextured(gui, xi, y, u, v, w, h);
                }
            }
        } finally {
            if (scissor) GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }
}
