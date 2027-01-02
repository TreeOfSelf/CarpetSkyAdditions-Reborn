package com.jsorrell.carpetskyadditions.config;

import com.jsorrell.carpetskyadditions.SkyAdditionsExtension;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@Config(name = SkyAdditionsExtension.MOD_ID)
public class SkyAdditionsConfig implements ConfigData {
    public enum InitialTreeType {
        OAK,
        ACACIA,
        NO_TREE,
        ;

        @Override
        public String toString() {
            switch (this) {
                case OAK -> {
                    return "Oak";
                }
                case ACACIA -> {
                    return "Acacia";
                }
                case NO_TREE -> {
                    return "No Tree";
                }
                default -> {
                    return null;
                }
            }
        }
    }

    public boolean defaultToSkyBlockWorld = false;
    public boolean enableDatapackByDefault = false;
    public boolean enableMoreMobHeadsByDefault = false;
    public String initialTreeType = InitialTreeType.OAK.toString();
    public boolean autoEnableDefaultSettings = true;

    private InitialTreeType parseInitialTreeType() throws ValidationException {
        switch (initialTreeType.toLowerCase()) {
            case "oak" -> {
                return InitialTreeType.OAK;
            }
            case "acacia" -> {
                return InitialTreeType.ACACIA;
            }
            // "No Tree" is what toString() saves; "no_tree" is the pack name.
            case "no_tree", "no tree" -> {
                return InitialTreeType.NO_TREE;
            }
            default -> throw new ValidationException("Couldn't parse initialTreeType: " + initialTreeType);
        }
    }

    public InitialTreeType getInitialTreeType() {
        try {
            return parseInitialTreeType();
        } catch (ValidationException e) {
            throw new AssertionError("Invalid tree type");
        }
    }

    @Override
    public void validatePostLoad() throws ValidationException {
        parseInitialTreeType();
    }
}
