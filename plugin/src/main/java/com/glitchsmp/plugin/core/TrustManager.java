package com.glitchsmp.plugin.core;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class TrustManager {

    private final GlitchSMPPlugin plugin;
    private File trustFile;
    private FileConfiguration trustConfig;

    private final Map<UUID, Set<UUID>> trusted = new HashMap<>();

    public TrustManager(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        trustFile = new File(plugin.getDataFolder(), "trusted.yml");
        trustConfig = YamlConfiguration.loadConfiguration(trustFile);
        trusted.clear();

        ConfigurationSection section = trustConfig.getConfigurationSection("trusted");
        if (section == null) {
            return;
        }

        for (String ownerKey : section.getKeys(false)) {
            try {
                UUID owner = UUID.fromString(ownerKey);
                Set<UUID> list = new LinkedHashSet<>();
                for (String targetKey : section.getStringList(ownerKey)) {
                    try {
                        list.add(UUID.fromString(targetKey));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                if (!list.isEmpty()) {
                    trusted.put(owner, list);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void save() {
        if (trustConfig == null || trustFile == null) {
            return;
        }

        trustConfig.set("trusted", null);
        for (Map.Entry<UUID, Set<UUID>> entry : trusted.entrySet()) {
            if (entry.getValue().isEmpty()) continue;
            trustConfig.set(
                    "trusted." + entry.getKey(),
                    entry.getValue().stream().map(UUID::toString).collect(Collectors.toList())
            );
        }

        try {
            trustConfig.save(trustFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save trusted.yml", e);
        }
    }

    public boolean trust(UUID owner, UUID target) {
        if (owner.equals(target)) {
            return false;
        }
        Set<UUID> list = trusted.computeIfAbsent(owner, k -> new LinkedHashSet<>());
        boolean added = list.add(target);
        if (added) {
            save();
        }
        return added;
    }

    public boolean untrust(UUID owner, UUID target) {
        Set<UUID> list = trusted.get(owner);
        if (list == null) {
            return false;
        }
        boolean removed = list.remove(target);
        if (list.isEmpty()) {
            trusted.remove(owner);
        }
        if (removed) {
            save();
        }
        return removed;
    }

    public boolean isTrusted(UUID owner, UUID target) {
        Set<UUID> list = trusted.get(owner);
        return list != null && list.contains(target);
    }

    public Set<UUID> getTrusted(UUID owner) {
        Set<UUID> list = trusted.get(owner);
        if (list == null || list.isEmpty()) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(new HashSet<>(list));
    }

    public String displayName(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return online.getName();
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        String name = offline.getName();
        return name != null ? name : uuid.toString().substring(0, 8);
    }
}
