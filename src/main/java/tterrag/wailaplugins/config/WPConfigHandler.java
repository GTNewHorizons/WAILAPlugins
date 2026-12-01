package tterrag.wailaplugins.config;

import net.minecraftforge.common.config.Property;

import com.enderio.core.common.config.AbstractConfigHandler;
import com.enderio.core.common.config.ConfigProcessor;
import com.enderio.core.common.config.annot.Comment;
import com.enderio.core.common.config.annot.Config;

import tterrag.wailaplugins.WailaPlugins;

public class WPConfigHandler extends AbstractConfigHandler {

    public static final WPConfigHandler INSTANCE = new WPConfigHandler();

    private WPConfigHandler() {
        super(WailaPlugins.MODID);
    }

    public static final String SECTION_RC = "railcraft";

    public static final String SECTION_PLUGINS = "plugins";

    // config keys

    // railcraft
    @Config(SECTION_RC)
    @Comment("Does the player need the Electric Meter in hand to see info about RC charge")
    public static boolean meterInHand = true;

    @Override
    protected void init() {
        addSection(SECTION_RC);
        addSection(SECTION_PLUGINS);

        new ConfigProcessor(getClass(), this).process(true);
    }

    @Override
    protected void reloadNonIngameConfigs() {
        ;
    }

    @Override
    protected void reloadIngameConfigs() {
        ;
    }

    public boolean isPluginEnabled(String modid) {
        activateSection(SECTION_PLUGINS);
        boolean ret = getPropFor(modid).getBoolean();
        saveConfigFile();
        return ret;
    }

    public void disablePlugin(String modid) {
        getProperty(modid, false).set(false);
        saveConfigFile();
    }

    private Property getPropFor(String modid) {
        activateSection(SECTION_PLUGINS);
        Property prop = getProperty(modid, true);
        prop.comment = "Should the plugin for the mod with modid '" + modid + "' be loaded";
        return prop;
    }
}
