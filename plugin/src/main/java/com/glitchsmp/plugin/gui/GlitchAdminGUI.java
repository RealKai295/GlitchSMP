package com.glitchsmp.plugin.gui;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.core.GlitchType;
import com.glitchsmp.plugin.util.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;


public class GlitchAdminGUI implements Listener {

    public static final String TITLE = ColorUtil.color("&d&lGlitch Admin GUI");

    private final GlitchSMPPlugin plugin;

    public GlitchAdminGUI(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        GlitchType[] types = GlitchType.values();
        int rows = Math.min(6, Math.max(1, (int) Math.ceil(types.length / 9.0)));
        Holder holder = new Holder();
        Inventory inventory = Bukkit.createInventory(holder, rows * 9, Component.text(TITLE));
        holder.inventory = inventory;

        for (int i = 0; i < types.length && i < inventory.getSize(); i++) {
            inventory.setItem(i, plugin.getGlitchManager().createGlitchItem(types[i]));
        }

        player.openInventory(inventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Holder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!player.hasPermission("glitchsmp.admin")) {
            player.closeInventory();
            return;
        }


        if (event.getClickedInventory() == null
                || !(event.getClickedInventory().getHolder() instanceof Holder)) {
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }

        ItemStack give = clicked.clone();
        give.setAmount(1);
        var leftover = player.getInventory().addItem(give);
        if (!leftover.isEmpty()) {
            leftover.values().forEach(item ->
                    player.getWorld().dropItemNaturally(player.getLocation(), item));
        }

        player.sendMessage(ColorUtil.color("&aReceived &f1x &a"
                + (clicked.hasItemMeta() && clicked.getItemMeta().hasDisplayName()
                ? clicked.getItemMeta().getDisplayName()
                : clicked.getType().name())
                + "&a!"));
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Holder) {
            event.setCancelled(true);
        }
    }


    public static final class Holder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }
}
