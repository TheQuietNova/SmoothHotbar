package io.github.thequietnova.smoothhotbar;

import java.io.File;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "smoothhotbar", name = "Smooth Hotbar (1.7.10)", version = "0.2.6-1.7.10", guiFactory = "io.github.thequietnova.smoothhotbar.ConfigGuiFactory", acceptableRemoteVersions = "*")
public class SmoothHotbarMod {

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            Config.load(new File(event.getModConfigurationDirectory(), "smoothhotbar.cfg"));
        } catch (Throwable ignored) {
            // defaults stay
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        try {
            KeyHandler.register();
            FMLCommonHandler.instance().bus().register(new KeyHandler());
        } catch (Throwable ignored) {
            // key binding is optional; the mod still works without it
        }
    }
}
