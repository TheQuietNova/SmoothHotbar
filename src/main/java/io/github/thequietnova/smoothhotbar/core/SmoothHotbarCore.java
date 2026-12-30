package io.github.thequietnova.smoothhotbar.core;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;

@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.TransformerExclusions({"io.github.thequietnova.smoothhotbar.core"})
public class SmoothHotbarCore implements IFMLLoadingPlugin, IEarlyMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.smoothhotbar.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        return Collections.singletonList("MixinGuiIngameForge");
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {}

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
