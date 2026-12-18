package com.glitchsmp.plugin;

import com.glitchsmp.plugin.commands.GlitchCommand;
import com.glitchsmp.plugin.commands.TrustCommand;
import com.glitchsmp.plugin.commands.WithdrawCommand;
import com.glitchsmp.plugin.core.ActionBarHUD;
import com.glitchsmp.plugin.core.GlitchManager;
import com.glitchsmp.plugin.core.TrustManager;
import com.glitchsmp.plugin.gui.GlitchAdminGUI;
import com.glitchsmp.plugin.listeners.GlitchCombatListener;
import com.glitchsmp.plugin.listeners.GlitchUseListener;
import com.glitchsmp.plugin.listeners.SpecialItemsListener;
import org.bstats.bukkit.Metrics;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class GlitchSMPPlugin extends JavaPlugin {

    private GlitchManager glitchManager;
    private TrustManager trustManager;
    private ActionBarHUD hudTask;
    private GlitchAdminGUI adminGUI;
    private boolean worldGuardEnabled;

    @Override
    public void onLoad() {
        if (getServer().getPluginManager().getPlugin("WorldGuard") == null) {
            return;
        }
        try {
            com.glitchsmp.plugin.hook.WorldGuardHook.registerFlag();
            worldGuardEnabled = true;
        } catch (Throwable t) {
            worldGuardEnabled = false;
            getLogger().warning("Failed to register WorldGuard glitch flag: " + t.getMessage());
        }
    }

    @Override
    public void onEnable() {
        if (worldGuardEnabled) {
            getLogger().info("WorldGuard hooked — use /rg flag <region> glitch deny");
        } else if (getServer().getPluginManager().getPlugin("WorldGuard") != null) {

            getLogger().warning("WorldGuard is installed but the glitch flag is unavailable.");
        }


        this.glitchManager = new GlitchManager(this);
        this.trustManager = new TrustManager(this);


        saveDefaultConfig();
        loadConfiguration();
        glitchManager.loadPlayerData();
        if (!new java.io.File(getDataFolder(), "trusted.yml").exists()) {
            saveResource("trusted.yml", false);
        }
        trustManager.load();


        GlitchCommand glitchCommand = new GlitchCommand(this);
        if (getCommand("glitch") != null) {
            getCommand("glitch").setExecutor(glitchCommand);
            getCommand("glitch").setTabCompleter(glitchCommand);
        }

        WithdrawCommand withdrawCommand = new WithdrawCommand(this);
        if (getCommand("withdraw") != null) {
            getCommand("withdraw").setExecutor(withdrawCommand);
            getCommand("withdraw").setTabCompleter(withdrawCommand);
        }

        TrustCommand trustCommand = new TrustCommand(this);
        if (getCommand("trust") != null) {
            getCommand("trust").setExecutor(trustCommand);
            getCommand("trust").setTabCompleter(trustCommand);
        }
        if (getCommand("untrust") != null) {
            getCommand("untrust").setExecutor(trustCommand);
            getCommand("untrust").setTabCompleter(trustCommand);
        }


        this.adminGUI = new GlitchAdminGUI(this);
        getServer().getPluginManager().registerEvents(new GlitchUseListener(this), this);
        getServer().getPluginManager().registerEvents(new GlitchCombatListener(this), this);
        getServer().getPluginManager().registerEvents(new SpecialItemsListener(this), this);
        getServer().getPluginManager().registerEvents(this.adminGUI, this);


        this.hudTask = new ActionBarHUD(this);
        this.hudTask.runTaskTimer(this, 0L, 10L);

        new Metrics(this, 36136);

        getLogger().info("====================================");
        getLogger().info(" GlitchSMP Plugin Enabled Successfully!");
        getLogger().info(" Author: Kai295");
        getLogger().info(" Target version: 1.21.4 (Paper)");
        getLogger().info("====================================");
    }

    @Override
    public void onDisable() {
        if (this.hudTask != null) {
            this.hudTask.cancel();
        }
        if (this.glitchManager != null) {
            this.glitchManager.saveAllPlayerData();
        }
        if (this.trustManager != null) {
            this.trustManager.save();
        }
        getLogger().info("GlitchSMP Plugin Disabled.");
    }

    public void loadConfiguration() {
        reloadConfig();
        glitchManager.loadFromConfig(getConfig());
    }

    public GlitchManager getGlitchManager() {
        return glitchManager;
    }

    public TrustManager getTrustManager() {
        return trustManager;
    }

    public GlitchAdminGUI getAdminGUI() {
        return adminGUI;
    }

    public boolean isWorldGuardEnabled() {
        return worldGuardEnabled;
    }

    public boolean canUseGlitch(Player player) {
        if (!worldGuardEnabled || !com.glitchsmp.plugin.hook.WorldGuardHook.isAvailable()) {
            return true;
        }
        return com.glitchsmp.plugin.hook.WorldGuardHook.canUseGlitch(player);
    }

    public boolean canAffectWithGlitch(Player actor, Entity target) {
        if (target instanceof Player victim
                && trustManager != null
                && trustManager.isTrusted(actor.getUniqueId(), victim.getUniqueId())) {
            return false;
        }
        if (!worldGuardEnabled || !com.glitchsmp.plugin.hook.WorldGuardHook.isAvailable()) {
            return true;
        }
        return com.glitchsmp.plugin.hook.WorldGuardHook.canAffect(actor, target);
    }

    public boolean isTrustedTarget(Player actor, Entity target) {
        return target instanceof Player victim
                && trustManager != null
                && trustManager.isTrusted(actor.getUniqueId(), victim.getUniqueId());
    }

    public String affectDenyMessage(Player actor, Entity target) {
        if (isTrustedTarget(actor, target)) {
            return "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ You trust that player! Use /untrust to allow glitches on them.";
        }
        return "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ That target is protected from glitches!";
    }

    public boolean canAffectWithGlitch(Player actor, Location location) {
        if (!worldGuardEnabled || !com.glitchsmp.plugin.hook.WorldGuardHook.isAvailable()) {
            return true;
        }
        return com.glitchsmp.plugin.hook.WorldGuardHook.canAffect(actor, location);
    }
}
