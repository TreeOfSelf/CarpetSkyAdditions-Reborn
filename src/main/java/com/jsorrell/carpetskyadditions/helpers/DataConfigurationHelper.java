package com.jsorrell.carpetskyadditions.helpers;

import com.jsorrell.carpetskyadditions.SkyAdditionsDataPacks;
import com.jsorrell.carpetskyadditions.config.SkyAdditionsConfig;
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.WorldDataConfiguration;

public class DataConfigurationHelper {
    public static WorldDataConfiguration updateDataConfiguration(WorldDataConfiguration dc) {
        SkyAdditionsConfig config =
                AutoConfig.getConfigHolder(SkyAdditionsConfig.class).get();
        if (!config.enableDatapackByDefault && !config.enableMoreMobHeadsByDefault) {
            return dc;
        }

        List<String> enabled = new ArrayList<>(dc.dataPacks().getEnabled());
        List<String> disabled = new ArrayList<>(dc.dataPacks().getDisabled());

        if (config.enableDatapackByDefault) {
            String skyBlock = SkyAdditionsDataPacks.SKYBLOCK.toString();
            String acacia = SkyAdditionsDataPacks.SKYBLOCK_ACACIA.toString();
            String noTree = SkyAdditionsDataPacks.SKYBLOCK_NO_TREE.toString();

            if (!enabled.contains(skyBlock)) {
                enabled.add(skyBlock);
                disabled.remove(skyBlock);
            }

            if (config.getInitialTreeType() == SkyAdditionsConfig.InitialTreeType.ACACIA) {
                if (!enabled.contains(acacia)) {
                    enabled.add(acacia);
                    disabled.remove(acacia);
                }
            }

            if (config.getInitialTreeType() == SkyAdditionsConfig.InitialTreeType.NO_TREE) {
                if (!enabled.contains(noTree)) {
                    enabled.add(noTree);
                    disabled.remove(noTree);
                }
            }
        }

        // Independent of enableDatapackByDefault: More Mob Heads also works in normal worlds, in any order.
        if (config.enableMoreMobHeadsByDefault) {
            String mmh = SkyAdditionsDataPacks.SKYBLOCK_MMH.toString();
            if (!enabled.contains(mmh)) {
                enabled.add(mmh);
                disabled.remove(mmh);
            }
        }

        return new WorldDataConfiguration(new DataPackConfig(enabled, disabled), dc.enabledFeatures());
    }
}
