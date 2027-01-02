package com.jsorrell.carpetskyadditions.settings;

import com.jsorrell.carpetskyadditions.SkyAdditionsExtension;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.loader.api.FabricLoader;

public final class SkyBlockDefaults {
    // The settings 6.8.0 added, and the ones that were on without a line in the world's config before it.
    // Worlds from before 6.8.0 don't have a list of the settings they were given, so these are what is new to them.
    private static final Set<String> NEW_IN_6_8_0 = Set.of(
            "doDeadBushToRedShrub",
            "doAncientPortalSoulshale",
            "spreadingIceCrystals",
            "doDeadBushToBush",
            "blazeToBreeze",
            "paleBlossomCreakingHeart");

    public static void writeDefaults(Path rootSavePath) throws IOException {
        Path defaultsPath = FabricLoader.getInstance().getConfigDir().resolve("carpet");
        Path configPath = rootSavePath.resolve(SkyAdditionsExtension.MOD_ID + ".conf");
        Path defaultConfigPath = defaultsPath.resolve("default_" + SkyAdditionsExtension.MOD_ID + ".conf");
        boolean existing = Files.exists(configPath);
        writeSkyBlockDefaults(configPath, defaultConfigPath);
        enableNewSettings(
                rootSavePath.resolve(SkyAdditionsExtension.MOD_ID + "_known_settings.txt"),
                configPath,
                defaultConfigPath,
                existing);
        writeCarpetDefaults(rootSavePath.resolve("carpet.conf"), defaultsPath.resolve("default_carpet.conf"));
    }

    private static List<FieldPair> skyBlockSettings() {
        List<FieldPair> fieldPairs = new ArrayList<>();

        for (Field field : SkyAdditionsSettings.class.getDeclaredFields()) {
            SkyAdditionsSetting settingAnnotation = field.getAnnotation(SkyAdditionsSetting.class);
            if (settingAnnotation == null) continue;
            fieldPairs.add(new FieldPair(field.getName(), settingAnnotation.value()));
        }

        return fieldPairs;
    }

    private static void writeSkyBlockDefaults(Path configPath, Path defaultConfigPath) throws IOException {
        writeConfigFile(configPath, defaultConfigPath, skyBlockSettings());
    }

    /**
     * Gives an existing world the settings that were added since it was last started. The world keeps a list of the
     * settings it was already given, so each one is only written once and turning it off later sticks.
     */
    private static void enableNewSettings(Path knownPath, Path configPath, Path defaultConfigPath, boolean existing)
            throws IOException {
        // A locked config is left alone, like in Fixers
        for (String line : Files.readAllLines(configPath, StandardCharsets.UTF_8)) {
            if (line.strip().equalsIgnoreCase("locked")) return;
        }

        List<FieldPair> settings = skyBlockSettings();
        Set<String> known = new TreeSet<>();
        boolean hasKnown = Files.exists(knownPath);
        if (hasKnown) {
            for (String line : Files.readAllLines(knownPath, StandardCharsets.UTF_8)) {
                if (!line.isBlank() && !line.startsWith("#")) known.add(line.strip());
            }
        } else {
            for (FieldPair setting : settings) {
                if (!existing || !NEW_IN_6_8_0.contains(setting.name)) known.add(setting.name);
            }
        }

        boolean changed = !hasKnown;
        List<FieldPair> added = new ArrayList<>();
        Map<String, String> configured = readSettings(configPath);
        Map<String, String> globalDefaultSettings = readGlobalDefaults(defaultConfigPath);
        for (FieldPair setting : settings) {
            if (!known.add(setting.name)) continue;
            changed = true;
            if (configured.containsKey(setting.name)) continue;
            added.add(new FieldPair(setting.name, globalDefaultSettings.getOrDefault(setting.name, setting.value)));
        }

        if (!added.isEmpty()) {
            String config = Files.readString(configPath, StandardCharsets.UTF_8);
            StringBuilder lines = new StringBuilder(config.isEmpty() || config.endsWith("\n") ? "" : System.lineSeparator());
            for (FieldPair setting : added) {
                lines.append(setting.asConfigLine()).append(System.lineSeparator());
                SkyAdditionsSettings.LOG.info("New SkyBlock setting for this world: {}", setting.asConfigLine());
            }
            Files.writeString(configPath, lines, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        }

        if (changed) {
            List<String> lines = new ArrayList<>();
            lines.add("# SkyBlock settings this world was already given. Used to turn on only the new ones after an update.");
            lines.addAll(known);
            Files.write(knownPath, lines, StandardCharsets.UTF_8);
        }
    }

    private static void writeCarpetDefaults(Path configPath, Path defaultConfigPath) throws IOException {
        writeConfigFile(
                configPath,
                defaultConfigPath,
                List.of(new FieldPair("renewableSponges", "true"), new FieldPair("piglinsSpawningInBastions", "true")));
    }

    private static Map<String, String> readGlobalDefaults(Path defaultConfigPath) {
        try {
            return readSettings(defaultConfigPath);
        } catch (IOException ignored) {
            return new HashMap<>();
        }
    }

    private static Map<String, String> readSettings(Path path) throws IOException {
        Map<String, String> settings = new HashMap<>();
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            String[] fields = line.split("\\s+", 2);
            if (1 < fields.length) {
                // This copies commented lines over, which is fine
                settings.put(fields[0], fields[1]);
            }
        }
        return settings;
    }

    private static void writeConfigFile(Path configPath, Path defaultConfigPath, List<FieldPair> fieldPairs)
            throws IOException {
        // Open output config file
        OutputStream out;
        try {
            out = Files.newOutputStream(configPath, StandardOpenOption.WRITE, StandardOpenOption.CREATE_NEW);
        } catch (FileAlreadyExistsException e) {
            return;
        }

        // Read in all defaults from installation defaults file
        Map<String, String> globalDefaultSettings = readGlobalDefaults(defaultConfigPath);

        // Write out settings to file
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            // Copy global defaults to local defaults
            for (Map.Entry<String, String> defaultSetting : globalDefaultSettings.entrySet()) {
                writer.write(new FieldPair(defaultSetting.getKey(), defaultSetting.getValue()).asConfigLine());
                writer.newLine();
            }

            // Write SkyBlock defaults only if they aren't overwritten by the global defaults file
            for (FieldPair fieldPair : fieldPairs) {
                if (!globalDefaultSettings.containsKey(fieldPair.name)) {
                    writer.write(fieldPair.asConfigLine());
                    writer.newLine();
                }
            }
        }
    }
}
