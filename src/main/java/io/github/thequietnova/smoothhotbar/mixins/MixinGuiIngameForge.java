package io.github.thequietnova.smoothhotbar.mixins;

import net.minecraftforge.client.GuiIngameForge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import io.github.thequietnova.smoothhotbar.HotbarSelectorAnimator;

/**
 * Replaces the hotbar selection-frame draw inside GuiIngameForge.renderHotbar with an animated version.
 * The call appears twice in renderHotbar (ordinal 0 = hotbar background, ordinal 1 = 24x22 selection frame).
 * Runtime names are used directly (FML remaps the call to SRG func_73729_b = Gui.drawTexturedModalRect).
 */
@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngameForge {

    @Redirect(
        method = "renderHotbar(IIF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/client/GuiIngameForge;func_73729_b(IIIIII)V",
            ordinal = 1
        ),
        remap = false
    )
    private void smoothhotbar$drawSelectionFrame(GuiIngameForge self, int x, int y, int u, int v, int w, int h) {
        HotbarSelectorAnimator.drawFrame(self, x, y, u, v, w, h);
    }
}
