package io.github.thequietnova.smoothhotbar;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/**
 * In-game settings screen (opened from the Mods list or an optionally bound key):
 *   - toggle smooth sliding on/off
 *   - drag the smoothness slider (0..100)
 *   - toggle debug logging
 * Every change is written to config/smoothhotbar.cfg and takes effect immediately.
 */
public class ConfigGui extends GuiScreen {

    private final GuiScreen parent;

    private int sliderX;
    private int sliderY;
    private final int sliderW = 200;
    private final int sliderH = 20;
    private final int knobW = 8;
    private boolean dragging = false;

    private GuiButton enabledButton;
    private GuiButton debugButton;

    public ConfigGui() {
        this(null);
    }

    public ConfigGui(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void func_73866_w_() {
        int cx = field_146294_l / 2;
        int cy = field_146295_m / 2;
        sliderX = cx - sliderW / 2;
        sliderY = cy - 30;

        field_146292_n.clear();
        enabledButton = new GuiButton(0, cx - 100, cy - 62, 200, 20, enabledLabel());
        debugButton = new GuiButton(1, cx - 100, cy + 6, 200, 20, debugLabel());
        field_146292_n.add(enabledButton);
        field_146292_n.add(debugButton);
        field_146292_n.add(new GuiButton(2, cx - 50, cy + 38, 100, 20, "Done"));
    }

    private String enabledLabel() {
        return "Smooth sliding: " + (Config.enabled ? "ON" : "OFF");
    }

    private String debugLabel() {
        return "Debug log: " + (Config.debug ? "ON" : "OFF");
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);

        int cx = field_146294_l / 2;

        func_73732_a(field_146289_q, "Smooth Hotbar", cx, sliderY - 42, 0xFFFFFF);

        // smoothness label
        func_73732_a(field_146289_q, "Smoothness: " + Config.smoothness, cx, sliderY - 12, 0xE0E0E0);

        // slider track
        func_73734_a(sliderX - 1, sliderY - 1, sliderX + sliderW + 1, sliderY + sliderH + 1, 0xFF000000);
        func_73734_a(sliderX, sliderY, sliderX + sliderW, sliderY + sliderH, 0xFF303030);

        // filled part + knob
        int knobX = sliderX + Math.round((sliderW - knobW) * (Config.smoothness / 100f));
        func_73734_a(sliderX, sliderY, knobX, sliderY + sliderH, 0xFF505050);
        func_73734_a(knobX, sliderY, knobX + knobW, sliderY + sliderH, dragging ? 0xFFFFFFFF : 0xFFD0D0D0);

        func_73732_a(field_146289_q, "0 = vanilla instant, 100 = slowest", cx, sliderY + sliderH + 8, 0xA0A0A0);
        func_73732_a(field_146289_q, "Press ESC or Done to close", cx, field_146295_m / 2 + 78, 0x808080);
    }

    private boolean insideSlider(int mouseX, int mouseY) {
        return mouseX >= sliderX && mouseX <= sliderX + sliderW && mouseY >= sliderY - 2 && mouseY <= sliderY + sliderH + 2;
    }

    private void setFromMouse(int mouseX) {
        float f = (mouseX - sliderX) / (float) (sliderW - knobW);
        if (f < 0f) f = 0f;
        if (f > 1f) f = 1f;
        int v = Math.round(f * 100f);
        if (v != Config.smoothness) Config.smoothness = v;
    }

    @Override
    protected void func_73864_a(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && insideSlider(mouseX, mouseY)) {
            dragging = true;
            setFromMouse(mouseX);
            return;
        }
        super.func_73864_a(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void func_146273_a(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging) {
            setFromMouse(mouseX);
            return;
        }
        super.func_146273_a(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void func_146286_b(int mouseX, int mouseY, int state) {
        if (dragging) {
            dragging = false;
            Config.save();
            return;
        }
        super.func_146286_b(mouseX, mouseY, state);
    }

    @Override
    protected void func_146284_a(GuiButton button) {
        switch (button.field_146127_k) {
            case 0:
                Config.enabled = !Config.enabled;
                if (enabledButton != null) enabledButton.field_146126_j = enabledLabel();
                Config.save();
                break;
            case 1:
                Config.debug = !Config.debug;
                if (debugButton != null) debugButton.field_146126_j = debugLabel();
                Config.save();
                break;
            case 2:
                field_146297_k.func_147108_a(parent);
                break;
            default:
                break;
        }
    }

    @Override
    protected void func_73869_a(char typedChar, int keyCode) {
        if (keyCode == 1) { // ESC
            field_146297_k.func_147108_a(parent);
            return;
        }
        super.func_73869_a(typedChar, keyCode);
    }

    @Override
    public void func_146281_b() {
        Config.save();
        super.func_146281_b();
    }
}
