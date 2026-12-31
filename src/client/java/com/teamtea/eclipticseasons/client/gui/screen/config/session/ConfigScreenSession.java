package com.teamtea.eclipticseasons.client.gui.screen.config.session;

import com.teamtea.eclipticseasons.EclipticSeasons;
import com.teamtea.eclipticseasons.client.gui.screen.ConfigScreenContext;
import fuzs.forgeconfigapiport.fabric.fml.config.ConfigTracker;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfigs;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

public class ConfigScreenSession {
    protected List<ModConfig> configs;
    protected Map<String, byte[]> snapshots = new HashMap<>();

    public ConfigScreenSession(Collection<ModConfig> configs) {
        this.configs = new ArrayList<>(configs);
        snapshot();
    }

    protected void snapshot() {
        for (ModConfig config : configs) {
            try {
                snapshots.put(config.getFileName(),
                        Files.readAllBytes(FabricLoader.getInstance().getConfigDir().resolve(config.getFileName())));
            } catch (IOException exception) {
                EclipticSeasons.logger(exception);
            }
        }
    }

    public void restore() {
        for (Map.Entry<String, byte[]> snapshot : snapshots.entrySet()) {
            ModConfig config = ModConfigs.getFileMap().get(snapshot.getKey());
            if (config != null) ConfigTracker.INSTANCE.acceptSyncedConfig(config, snapshot.getValue());
        }
    }

    public ConfigSaveResult save(ConfigScreenContext context, boolean inGame) {
        ConfigChangeSet changes = context.collectChanges(inGame);
        if (changes.changed()) {
            saveConfigs(changes.configs());
            afterSave(changes);
        }
        return changes.result();
    }

    protected void saveConfigs(Collection<ModConfig> changedConfigs) {
        for (ModConfig config : changedConfigs) {
            if (config.getSpec() instanceof ModConfigSpec spec) spec.save();
        }
    }

    protected void afterSave(ConfigChangeSet changes) {
    }
}
