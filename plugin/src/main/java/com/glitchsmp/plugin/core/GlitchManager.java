package com.glitchsmp.plugin.core;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class GlitchManager {

    private final GlitchSMPPlugin plugin;
    private File playersFile;
    private FileConfiguration playersConfig;


    private final Map<UUID, Map<GlitchType, Long>> cooldowns = new HashMap<>();


    private final Map<GlitchType, Integer> customCooldowns = new HashMap<>();
    private boolean glitchesEnabled = true;
    private final Set<GlitchType> disabledGlitches = new HashSet<>();
    private final Set<Material> dupeBlacklist = new HashSet<>();
    private int dupeMultiplier = 1;


    private final Map<UUID, List<GlitchType>> appliedGlitches = new HashMap<>();


    private final Map<UUID, Set<GlitchType>> unlockedGlitches = new HashMap<>();


    private final Map<UUID, Set<GlitchType>> activeAbilities = new HashMap<>();


    private final Map<UUID, Long> herobrineActive = new HashMap<>();


    private final Map<UUID, Long> dreamActive = new HashMap<>();


    private final Map<UUID, Long> immunityActive = new HashMap<>();


    private final Map<UUID, Long> diffuserActive = new HashMap<>();


    private final Map<UUID, Long> invisibilityActive = new HashMap<>();


    private final Map<UUID, Long> freezeShieldActive = new HashMap<>();


    private final Map<UUID, Long> itemGlitchStrikeActive = new HashMap<>();


    private final Map<UUID, Long> inventoryStrikeActive = new HashMap<>();


    private final Map<UUID, Long> virusStrikeActive = new HashMap<>();


    private final Map<UUID, Long> hypnosisActive = new HashMap<>();


    private final Map<UUID, Long> soulSplitterStrikeActive = new HashMap<>();


    private final Map<UUID, com.destroystokyo.paper.profile.PlayerProfile> originalProfiles = new HashMap<>();


    private final Map<UUID, String> originalTeams = new HashMap<>();


    private final Map<UUID, Long> virusEffectActive = new HashMap<>();


    private final Map<UUID, Long> freezeEffectActive = new HashMap<>();


    private final Map<UUID, RewindCheckpoint> rewindCheckpoints = new HashMap<>();


    private final Set<org.bukkit.Location> fakeBlocks = new HashSet<>();


    private final Map<UUID, org.bukkit.entity.Entity> telekinesisSuspended = new HashMap<>();
    private final Map<UUID, Long> telekinesisActive = new HashMap<>();


    private final Map<UUID, String> morphTargets = new HashMap<>();
    private final Map<UUID, Long> morphActive = new HashMap<>();

    private final Map<UUID, org.bukkit.entity.TextDisplay> morphNametags = new HashMap<>();
    private final Map<UUID, Integer> morphNametagTasks = new HashMap<>();


    private final Map<UUID, SoulSplitState> soulSplitStates = new HashMap<>();


    private final Map<UUID, Long> throttledPlayers = new HashMap<>();


    private long serverWideShutdownExpiry = 0;

    public GlitchManager(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public ItemStack createGlitchItem(GlitchType glitch) {
        Material mat;
        if (glitch == GlitchType.CORRUPTED_CLOAK) {
            mat = Material.LEATHER_CHESTPLATE;
        } else if (glitch == GlitchType.MACE_OF_MALFUNCTION) {
            mat = Material.MACE;
        } else {
            mat = Material.CLAY_BALL;
        }

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(glitch.getTier().getDisplayName() + " " + glitch.getDisplayName());

            List<String> lore = new ArrayList<>();
            lore.add("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "8Type: " + glitch.getTier().name());
            int cd = getCooldownDuration(glitch);
            if (cd > 0) {
                lore.add("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "8Cooldown: " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7" + cd + "s");
            }
            lore.add("");
            for (String desc : glitch.getDescription()) {
                lore.add(desc);
            }
            meta.setLore(lore);


            NamespacedKey glitchKey = new NamespacedKey(plugin, "glitch_type");
            meta.getPersistentDataContainer().set(glitchKey, PersistentDataType.STRING, glitch.name());


            if (glitch == GlitchType.MACE_OF_MALFUNCTION) {
                meta.setCustomModelData(1);
            } else {
                NamespacedKey modelKey = NamespacedKey.fromString(glitch.getItemModel());
                if (modelKey != null) {
                    meta.setItemModel(modelKey);
                }
            }

            item.setItemMeta(meta);
        }
        return item;
    }

    public GlitchType getGlitchType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        NamespacedKey glitchKey = new NamespacedKey(plugin, "glitch_type");
        String glitchName = meta.getPersistentDataContainer().get(glitchKey, PersistentDataType.STRING);
        if (glitchName != null) {
            try {
                return GlitchType.valueOf(glitchName);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }


    public boolean isOnCooldown(Player player, GlitchType glitch) {
        long expiry = cooldowns.getOrDefault(player.getUniqueId(), Collections.emptyMap()).getOrDefault(glitch, 0L);
        return System.currentTimeMillis() < expiry;
    }

    public int getCooldownSecondsRemaining(Player player, GlitchType glitch) {
        long expiry = cooldowns.getOrDefault(player.getUniqueId(), Collections.emptyMap()).getOrDefault(glitch, 0L);
        long diff = expiry - System.currentTimeMillis();
        return diff <= 0 ? 0 : (int) Math.ceil(diff / 1000.0);
    }

    public void setCooldown(Player player, GlitchType glitch, int seconds) {
        cooldowns.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>()).put(glitch, System.currentTimeMillis() + (seconds * 1000L));
    }

    public void clearCooldowns(Player player) {
        cooldowns.remove(player.getUniqueId());
    }


    public void unlockGlitch(Player player, GlitchType glitch) {
        unlockedGlitches.computeIfAbsent(player.getUniqueId(), k -> new HashSet<>()).add(glitch);
        savePlayer(player.getUniqueId());
    }

    public void lockGlitch(Player player, GlitchType glitch) {
        Set<GlitchType> set = unlockedGlitches.get(player.getUniqueId());
        if (set != null) {
            set.remove(glitch);
            savePlayer(player.getUniqueId());
        }
    }

    public Set<GlitchType> getUnlockedGlitches(Player player) {
        return unlockedGlitches.getOrDefault(player.getUniqueId(), Collections.emptySet());
    }

    public boolean hasUnlockedGlitch(Player player, GlitchType glitch) {
        return getUnlockedGlitches(player).contains(glitch);
    }


    public List<GlitchType> getAppliedGlitches(Player player) {
        return appliedGlitches.computeIfAbsent(player.getUniqueId(), k -> new ArrayList<>());
    }

    public boolean applyGlitch(Player player, GlitchType glitch) {
        List<GlitchType> list = getAppliedGlitches(player);
        if (list.contains(glitch)) return false;
        if (list.size() >= 2) return false;
        list.add(glitch);
        savePlayer(player.getUniqueId());
        return true;
    }

    public boolean removeAppliedGlitch(Player player, GlitchType glitch) {
        List<GlitchType> list = getAppliedGlitches(player);
        boolean removed = list.remove(glitch);
        if (removed) {
            if (glitch == GlitchType.DREAM) {
                dreamActive.remove(player.getUniqueId());
            } else if (glitch == GlitchType.MORPH) {
                clearMorph(player);
            }
            savePlayer(player.getUniqueId());
        }
        return removed;
    }

    public boolean hasAppliedGlitch(Player player, GlitchType glitch) {
        return getAppliedGlitches(player).contains(glitch);
    }

    public void loadPlayerData() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        playersFile = new File(plugin.getDataFolder(), "players.yml");
        playersConfig = YamlConfiguration.loadConfiguration(playersFile);

        appliedGlitches.clear();
        unlockedGlitches.clear();

        ConfigurationSection playersSection = playersConfig.getConfigurationSection("players");
        if (playersSection == null) {
            return;
        }

        for (String uuidString : playersSection.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidString);
                ConfigurationSection playerSection = playersSection.getConfigurationSection(uuidString);
                if (playerSection == null) continue;

                List<GlitchType> applied = new ArrayList<>();
                for (String name : playerSection.getStringList("applied")) {
                    try {
                        applied.add(GlitchType.valueOf(name));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                if (!applied.isEmpty()) {
                    appliedGlitches.put(uuid, applied);
                }

                Set<GlitchType> unlocked = new HashSet<>();
                for (String name : playerSection.getStringList("unlocked")) {
                    try {
                        unlocked.add(GlitchType.valueOf(name));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                if (!unlocked.isEmpty()) {
                    unlockedGlitches.put(uuid, unlocked);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void savePlayer(UUID uuid) {
        if (playersConfig == null) {
            return;
        }

        String path = "players." + uuid;
        List<GlitchType> applied = appliedGlitches.get(uuid);
        Set<GlitchType> unlocked = unlockedGlitches.get(uuid);

        boolean hasApplied = applied != null && !applied.isEmpty();
        boolean hasUnlocked = unlocked != null && !unlocked.isEmpty();

        if (!hasApplied && !hasUnlocked) {
            playersConfig.set(path, null);
        } else {
            playersConfig.set(path + ".applied", hasApplied
                    ? applied.stream().map(Enum::name).collect(Collectors.toList())
                    : Collections.emptyList());
            playersConfig.set(path + ".unlocked", hasUnlocked
                    ? unlocked.stream().map(Enum::name).collect(Collectors.toList())
                    : Collections.emptyList());
        }

        try {
            playersConfig.save(playersFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save player glitch data for " + uuid, e);
        }
    }

    public void saveAllPlayerData() {
        if (playersConfig == null || playersFile == null) {
            return;
        }

        Set<UUID> all = new HashSet<>();
        all.addAll(appliedGlitches.keySet());
        all.addAll(unlockedGlitches.keySet());

        playersConfig.set("players", null);
        for (UUID uuid : all) {
            List<GlitchType> applied = appliedGlitches.get(uuid);
            Set<GlitchType> unlocked = unlockedGlitches.get(uuid);
            boolean hasApplied = applied != null && !applied.isEmpty();
            boolean hasUnlocked = unlocked != null && !unlocked.isEmpty();
            if (!hasApplied && !hasUnlocked) continue;

            String path = "players." + uuid;
            playersConfig.set(path + ".applied", hasApplied
                    ? applied.stream().map(Enum::name).collect(Collectors.toList())
                    : Collections.emptyList());
            playersConfig.set(path + ".unlocked", hasUnlocked
                    ? unlocked.stream().map(Enum::name).collect(Collectors.toList())
                    : Collections.emptyList());
        }

        try {
            playersConfig.save(playersFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save player glitch data", e);
        }
    }

    public boolean isNearDiffuser(Player player) {
        long now = System.currentTimeMillis();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getWorld() == player.getWorld() && online != player) {
                if (getDiffuserActive().getOrDefault(online.getUniqueId(), 0L) > now) {
                    if (online.getLocation().distance(player.getLocation()) <= 15.0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int getCooldownDuration(GlitchType glitch) {
        return customCooldowns.getOrDefault(glitch, glitch.getCooldown());
    }

    public boolean areGlitchesEnabled() {
        return glitchesEnabled;
    }

    public boolean isGlitchEnabled(GlitchType glitch) {
        return glitchesEnabled && !disabledGlitches.contains(glitch);
    }

    public boolean isDupeBlacklisted(Material material) {
        if (dupeBlacklist.contains(material)) {
            return true;
        }
        return dupeBlacklist.contains(Material.SHULKER_BOX) && material.name().endsWith("SHULKER_BOX");
    }

    public int getDupeMultiplier() {
        return dupeMultiplier;
    }

    public void loadFromConfig(FileConfiguration config) {
        glitchesEnabled = config.getBoolean("glitches-enabled", true);

        disabledGlitches.clear();
        for (String name : config.getStringList("disabled-glitches")) {
            try {
                disabledGlitches.add(GlitchType.valueOf(name.trim().toUpperCase()));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Unknown glitch in disabled-glitches: " + name);
            }
        }

        dupeBlacklist.clear();
        List<String> banned = config.contains("dupe-blacklist")
                ? config.getStringList("dupe-blacklist")
                : List.of("BEDROCK", "DRAGON_EGG", "SHULKER_BOX", "NETHERITE_BLOCK", "ENCHANTED_GOLDEN_APPLE");
        for (String name : banned) {
            try {
                dupeBlacklist.add(Material.valueOf(name.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Unknown material in dupe-blacklist: " + name);
            }
        }

        dupeMultiplier = Math.max(1, config.getInt("dupe-multiplier", 1));

        loadCooldowns(config);
    }

    public void loadCooldowns(FileConfiguration config) {
        customCooldowns.clear();
        if (config.contains("cooldowns")) {
            org.bukkit.configuration.ConfigurationSection section = config.getConfigurationSection("cooldowns");
            if (section != null) {
                for (String key : section.getKeys(false)) {
                    try {
                        GlitchType type = GlitchType.valueOf(key.toUpperCase());
                        int seconds = config.getInt("cooldowns." + key);
                        customCooldowns.put(type, seconds);
                    } catch (IllegalArgumentException e) {

                    }
                }
            }
        }
    }


    public boolean isServerWideShutdownActive() {
        return System.currentTimeMillis() < serverWideShutdownExpiry;
    }

    public void setServerWideShutdown(int seconds) {
        this.serverWideShutdownExpiry = System.currentTimeMillis() + (seconds * 1000L);
    }

    public long getServerWideShutdownRemainingSeconds() {
        long diff = serverWideShutdownExpiry - System.currentTimeMillis();
        return diff <= 0 ? 0 : (long) Math.ceil(diff / 1000.0);
    }


    public Map<UUID, Long> getHerobrineActive() { return herobrineActive; }
    public Map<UUID, Long> getDreamActive() { return dreamActive; }
    public Map<UUID, Long> getImmunityActive() { return immunityActive; }
    public Map<UUID, Long> getDiffuserActive() { return diffuserActive; }
    public Map<UUID, Long> getInvisibilityActive() { return invisibilityActive; }
    public Map<UUID, Long> getFreezeShieldActive() { return freezeShieldActive; }
    public Map<UUID, Long> getItemGlitchStrikeActive() { return itemGlitchStrikeActive; }
    public Map<UUID, Long> getInventoryStrikeActive() { return inventoryStrikeActive; }
    public Map<UUID, Long> getVirusStrikeActive() { return virusStrikeActive; }
    public Map<UUID, Long> getVirusEffectActive() { return virusEffectActive; }
    public Map<UUID, Long> getFreezeEffectActive() { return freezeEffectActive; }
    public Map<UUID, RewindCheckpoint> getRewindCheckpoints() { return rewindCheckpoints; }
    public Map<UUID, org.bukkit.entity.Entity> getTelekinesisSuspended() { return telekinesisSuspended; }
    public Set<org.bukkit.Location> getFakeBlocks() { return fakeBlocks; }
    public Map<UUID, Long> getTelekinesisActive() { return telekinesisActive; }
    public Map<UUID, String> getMorphTargets() { return morphTargets; }
    public Map<UUID, Long> getMorphActive() { return morphActive; }
    public Map<UUID, SoulSplitState> getSoulSplitStates() { return soulSplitStates; }
    public Map<UUID, Long> getThrottledPlayers() { return throttledPlayers; }
    public Map<UUID, Long> getHypnosisActive() { return hypnosisActive; }
    public Map<UUID, Long> getSoulSplitterStrikeActive() { return soulSplitterStrikeActive; }
    public Map<UUID, com.destroystokyo.paper.profile.PlayerProfile> getOriginalProfiles() { return originalProfiles; }
    public Map<UUID, String> getOriginalTeams() { return originalTeams; }


    public com.destroystokyo.paper.profile.PlayerProfile cloneProfile(com.destroystokyo.paper.profile.PlayerProfile source) {
        com.destroystokyo.paper.profile.PlayerProfile copy = Bukkit.createProfile(source.getId(), source.getName());
        for (com.destroystokyo.paper.profile.ProfileProperty property : source.getProperties()) {
            copy.setProperty(new com.destroystokyo.paper.profile.ProfileProperty(
                    property.getName(), property.getValue(), property.getSignature()));
        }
        return copy;
    }


    public void applyMorph(Player player, Player target) {
        UUID uuid = player.getUniqueId();


        originalProfiles.putIfAbsent(uuid, cloneProfile(player.getPlayerProfile()));

        morphTargets.put(uuid, target.getName());
        morphActive.put(uuid, System.currentTimeMillis() + (30 * 60 * 1000L));

        com.destroystokyo.paper.profile.PlayerProfile morphProfile = Bukkit.createProfile(uuid, player.getName());
        com.destroystokyo.paper.profile.PlayerProfile targetProfile = target.getPlayerProfile();

        boolean copiedTextures = false;
        for (com.destroystokyo.paper.profile.ProfileProperty property : targetProfile.getProperties()) {
            if ("textures".equals(property.getName())) {
                morphProfile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty(
                        property.getName(), property.getValue(), property.getSignature()));
                copiedTextures = true;
            }
        }


        if (!copiedTextures) {
            for (com.destroystokyo.paper.profile.ProfileProperty property : targetProfile.getProperties()) {
                morphProfile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty(
                        property.getName(), property.getValue(), property.getSignature()));
            }
        }

        player.setPlayerProfile(morphProfile);
        player.setPlayerListName(target.getName());
        player.displayName(net.kyori.adventure.text.Component.text(target.getName()));

        hideRealNametag(player);
        spawnMorphNametag(player, target.getName());

        refreshPlayerAppearance(player);
        spoofMorphEquipment(player, target);
    }

    public void clearMorph(Player player) {
        UUID uuid = player.getUniqueId();
        boolean wasMorphed = morphActive.containsKey(uuid) || morphTargets.containsKey(uuid);
        morphActive.remove(uuid);
        morphTargets.remove(uuid);

        removeMorphNametag(uuid);
        if (player.isOnline()) {
            showRealNametag(player);
        }

        if (!wasMorphed && !originalProfiles.containsKey(uuid)) {
            return;
        }


        if (herobrineActive.getOrDefault(uuid, 0L) > System.currentTimeMillis()) {
            return;
        }

        com.destroystokyo.paper.profile.PlayerProfile original = originalProfiles.remove(uuid);
        if (original != null && player.isOnline()) {
            player.setPlayerProfile(original);
        }

        if (player.isOnline()) {
            player.setPlayerListName(null);
            player.displayName(null);
            refreshPlayerAppearance(player);
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                if (viewer.equals(player)) continue;
                viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.HEAD,
                        player.getInventory().getHelmet() != null ? player.getInventory().getHelmet() : new ItemStack(Material.AIR));
                viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.CHEST,
                        player.getInventory().getChestplate() != null ? player.getInventory().getChestplate() : new ItemStack(Material.AIR));
                viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.LEGS,
                        player.getInventory().getLeggings() != null ? player.getInventory().getLeggings() : new ItemStack(Material.AIR));
                viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.FEET,
                        player.getInventory().getBoots() != null ? player.getInventory().getBoots() : new ItemStack(Material.AIR));
                viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.HAND, player.getInventory().getItemInMainHand());
                viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.OFF_HAND, player.getInventory().getItemInOffHand());
            }
        }
    }

    private void hideRealNametag(Player player) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            org.bukkit.scoreboard.Scoreboard board = online.getScoreboard();
            org.bukkit.scoreboard.Team team = board.getTeam("MorphName");
            if (team == null) {
                team = board.registerNewTeam("MorphName");
            }
            team.setOption(org.bukkit.scoreboard.Team.Option.NAME_TAG_VISIBILITY, org.bukkit.scoreboard.Team.OptionStatus.NEVER);
            team.setOption(org.bukkit.scoreboard.Team.Option.COLLISION_RULE, org.bukkit.scoreboard.Team.OptionStatus.ALWAYS);
            if (!team.hasEntry(player.getName())) {
                team.addEntry(player.getName());
            }
        }

        org.bukkit.scoreboard.Scoreboard mainBoard = Bukkit.getScoreboardManager().getMainScoreboard();
        org.bukkit.scoreboard.Team mainTeam = mainBoard.getTeam("MorphName");
        if (mainTeam == null) {
            mainTeam = mainBoard.registerNewTeam("MorphName");
        }
        mainTeam.setOption(org.bukkit.scoreboard.Team.Option.NAME_TAG_VISIBILITY, org.bukkit.scoreboard.Team.OptionStatus.NEVER);
        if (!mainTeam.hasEntry(player.getName())) {
            mainTeam.addEntry(player.getName());
        }
    }

    private void showRealNametag(Player player) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            org.bukkit.scoreboard.Team team = online.getScoreboard().getTeam("MorphName");
            if (team != null) {
                team.removeEntry(player.getName());
            }
        }
        org.bukkit.scoreboard.Team mainTeam = Bukkit.getScoreboardManager().getMainScoreboard().getTeam("MorphName");
        if (mainTeam != null) {
            mainTeam.removeEntry(player.getName());
        }
    }

    private void spawnMorphNametag(Player player, String fakeName) {
        removeMorphNametag(player.getUniqueId());

        org.bukkit.Location spawnLoc = player.getEyeLocation().add(0, 0.55, 0);
        org.bukkit.entity.TextDisplay display = player.getWorld().spawn(spawnLoc, org.bukkit.entity.TextDisplay.class, d -> {
            d.text(net.kyori.adventure.text.Component.text(fakeName));
            d.setBillboard(org.bukkit.entity.Display.Billboard.CENTER);
            d.setAlignment(org.bukkit.entity.TextDisplay.TextAlignment.CENTER);
            d.setSeeThrough(true);
            d.setDefaultBackground(false);
            d.setShadowed(true);
            d.setBackgroundColor(org.bukkit.Color.fromARGB(0, 0, 0, 0));
            d.setViewRange(64.0f);
            d.setPersistent(false);
            d.setInvisible(false);
        });

        morphNametags.put(player.getUniqueId(), display);

        UUID uuid = player.getUniqueId();
        int taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, () -> {
            Player online = Bukkit.getPlayer(uuid);
            org.bukkit.entity.TextDisplay tag = morphNametags.get(uuid);
            if (online == null || !online.isOnline() || tag == null || !tag.isValid()) {
                return;
            }
            if (!tag.getWorld().equals(online.getWorld())) {
                tag.teleport(online.getEyeLocation().add(0, 0.55, 0));
            } else {
                tag.teleport(online.getEyeLocation().add(0, 0.55, 0));
            }
            hideRealNametag(online);
        }, 1L, 1L);
        morphNametagTasks.put(uuid, taskId);
    }

    private void removeMorphNametag(UUID uuid) {
        Integer taskId = morphNametagTasks.remove(uuid);
        if (taskId != null) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        org.bukkit.entity.TextDisplay display = morphNametags.remove(uuid);
        if (display != null && display.isValid()) {
            display.remove();
        }
    }

    public void tickMorphNametag(Player player) {
        org.bukkit.entity.TextDisplay display = morphNametags.get(player.getUniqueId());
        String targetName = morphTargets.get(player.getUniqueId());
        if (display == null || !display.isValid()) {
            if (targetName != null) {
                spawnMorphNametag(player, targetName);
            }
            return;
        }

        hideRealNametag(player);
        if (targetName != null) {
            display.text(net.kyori.adventure.text.Component.text(targetName));
        }
    }

    public void spoofMorphEquipment(Player player, Player target) {
        ItemStack air = new ItemStack(Material.AIR);
        ItemStack helmet = target.getInventory().getHelmet() != null ? target.getInventory().getHelmet() : air;
        ItemStack chest = target.getInventory().getChestplate() != null ? target.getInventory().getChestplate() : air;
        ItemStack legs = target.getInventory().getLeggings() != null ? target.getInventory().getLeggings() : air;
        ItemStack boots = target.getInventory().getBoots() != null ? target.getInventory().getBoots() : air;
        ItemStack hand = target.getInventory().getItemInMainHand();
        ItemStack off = target.getInventory().getItemInOffHand();

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.equals(player)) continue;
            if (!viewer.getWorld().equals(player.getWorld())) continue;
            if (viewer.getLocation().distanceSquared(player.getLocation()) > 80.0 * 80.0) continue;
            viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.HEAD, helmet);
            viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.CHEST, chest);
            viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.LEGS, legs);
            viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.FEET, boots);
            viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.HAND, hand);
            viewer.sendEquipmentChange(player, org.bukkit.inventory.EquipmentSlot.OFF_HAND, off);
        }
    }


    public void refreshPlayerAppearance(Player player) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.hidePlayer(plugin, player);
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                viewer.showPlayer(plugin, player);
            }
        }, 2L);
    }

    public static final String HEROBRINE_SKIN_VALUE = "ewogICJ0aW1lc3RhbXAiIDogMTc3NjExMTU3NTA5MSwKICAicHJvZmlsZUlkIiA6ICJiNzAwZDM2YjRkYmE0NDQzOTUzNjc4NDVlNWViZTA5MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJleGVjdXRvcnkiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTgwOGZkODk3MzVlMTFjY2MyMTQ3N2IxYWZkZjU2ZDcwMTA0MDA5NjMzMTFlOWZkN2RkZGU1ZDA3YTE5ZTVlZiIKICAgIH0KICB9Cn0=";
    public static final String HEROBRINE_SKIN_SIGNATURE = "WZwZH15TpQdBefQ5pOCLUabunTG+QKgt5cCWKxjJw9oSitIj5urxIjiGoZKNSzGvdfZHxzbCWUUQveb3I/WmbhMNFfBgKXD6viakISUhBWaQwe2rTJNEK4nQddHa5vOr5lur96P6LpFNoxUG5NHDuoiWcQIWYBgERsADs2oLfrglW8XQFRKlnE+KHjLqumw5BoXsamLeq3XcfBsXEkxkaCffe9uQuyv/nmQRIG4W1XNKhsvmR0T7rmqMPPv/gYSBabE7BFOOWzrDroPYdxE8JRJjWOlOoBbjPNvnbzEQxILd1haciq7D98/SpYm6U+vjQrYeIT3oA53VdlsVioLSKPypwwzLgUDVZOgXAX5eWtmoVaRBYYUPvAcFLcuiqzOLEeq6mDhlHlqNFzIU9vdTX2k+Rdwg67CCFos+458imbg7N7bYmNYkE89j1FforvUVS2a2mtX4gatBZ5gcoXrHxHyhQ4pmpjBn01HOo8ifQ0Itci5LbqyfU+4iYOGSjW3DpUMPWBkz6osbt3T5vv7/eHK1F9G7Fsklpz7Y78HPO3WjS/abNmxKIgC2dwiPkurGJxJ+q7qz+fSDqvQyZz5FRj43JJ9niHNtSn5ou+Y5FleNX/Z2pSorXF382+isizOJvRbRxpLmTQ/1v2fAGjcGeZnnCbPRmynsst62ewiH7Oo=";
    private static final UUID HEROBRINE_SKULL_UUID = UUID.fromString("88686868-8868-8868-8868-886868686868");

    public ItemStack createHerobrineSkull() {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        org.bukkit.inventory.meta.SkullMeta skullMeta = (org.bukkit.inventory.meta.SkullMeta) skull.getItemMeta();
        if (skullMeta != null) {
            com.destroystokyo.paper.profile.PlayerProfile profile = Bukkit.createProfile(HEROBRINE_SKULL_UUID, "Herobrine");
            profile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty("textures", HEROBRINE_SKIN_VALUE, HEROBRINE_SKIN_SIGNATURE));
            skullMeta.setPlayerProfile(profile);
            skullMeta.setDisplayName("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "4" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lHerobrine Head");
            skull.setItemMeta(skullMeta);
        }
        return skull;
    }

    public static class RewindCheckpoint {
        public org.bukkit.Location location;
        public long timestamp;
        public float health;
        public int foodLevel;

        public RewindCheckpoint(org.bukkit.Location location, float health, int foodLevel) {
            this.location = location;
            this.timestamp = System.currentTimeMillis();
            this.health = health;
            this.foodLevel = foodLevel;
        }
    }

    public static class SoulSplitState {
        public org.bukkit.Location physicalLocation;
        public org.bukkit.entity.ArmorStand soulStand;
        public org.bukkit.GameMode originalGameMode;
        public long timestamp;

        public SoulSplitState(org.bukkit.Location physicalLocation, org.bukkit.entity.ArmorStand soulStand, org.bukkit.GameMode originalGameMode) {
            this.physicalLocation = physicalLocation;
            this.soulStand = soulStand;
            this.originalGameMode = originalGameMode;
            this.timestamp = System.currentTimeMillis();
        }
    }
}
