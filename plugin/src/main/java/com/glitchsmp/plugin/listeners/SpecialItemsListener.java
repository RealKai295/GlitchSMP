package com.glitchsmp.plugin.listeners;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.core.GlitchManager;
import com.glitchsmp.plugin.core.GlitchType;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class SpecialItemsListener implements Listener {

    private final GlitchSMPPlugin plugin;

    public SpecialItemsListener(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }


    @EventHandler
    public void onBlockDamage(BlockDamageEvent event) {
        Player player = event.getPlayer();
        ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate == null) return;

        GlitchManager manager = plugin.getGlitchManager();
        GlitchType type = manager.getGlitchType(chestplate);
        if (type == GlitchType.CORRUPTED_CLOAK) {
            if (!manager.isGlitchEnabled(type)) {
                return;
            }
            Block block = event.getBlock();
            if (block.getType() == Material.OBSIDIAN || block.getType() == Material.CRYING_OBSIDIAN) {

                block.breakNaturally();
                player.playSound(block.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 0.5f);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l[Corrupted Cloak] " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eObsidian trap broken instantly!");
            }
        }
    }


    @EventHandler
    public void onMaceHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player attacker) {
            ItemStack weapon = attacker.getInventory().getItemInMainHand();
            GlitchManager manager = plugin.getGlitchManager();
            GlitchType type = manager.getGlitchType(weapon);

            if (type == GlitchType.MACE_OF_MALFUNCTION) {
                if (!manager.isGlitchEnabled(type)) {
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Mace of Malfunction is disabled!");
                    return;
                }
                if (!plugin.canUseGlitch(attacker)) {
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are disabled in this region!");
                    return;
                }
                if (!manager.isServerWideShutdownActive()) {

                    manager.setServerWideShutdown(60);

                    Bukkit.broadcast(Component.text("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l⚠ SERVER-WIDE GLITCH SYSTEM SYSTEMATICALLY MALFUNCTIONED BY "
                            + attacker.getName().toUpperCase() + " (60s) ⚠"));

                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.5f, 0.5f);
                    }
                }
            }
        }
    }
}
