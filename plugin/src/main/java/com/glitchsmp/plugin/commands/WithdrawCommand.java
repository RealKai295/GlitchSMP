package com.glitchsmp.plugin.commands;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.core.GlitchManager;
import com.glitchsmp.plugin.core.GlitchType;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class WithdrawCommand implements CommandExecutor, TabCompleter {

    private final GlitchSMPPlugin plugin;

    public WithdrawCommand(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cOnly players can execute this command!");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /withdraw <1/2>");
            return true;
        }

        int slotNum;
        try {
            slotNum = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cSlot must be a number (1 or 2)!");
            return true;
        }

        if (slotNum != 1 && slotNum != 2) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvalid slot! Use /withdraw 1 or /withdraw 2.");
            return true;
        }

        int index = slotNum - 1;
        GlitchManager manager = plugin.getGlitchManager();
        List<GlitchType> applied = manager.getAppliedGlitches(player);

        if (index >= applied.size()) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou do not have a glitch applied in slot " + slotNum + "!");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.8f);
            return true;
        }


        GlitchType glitch = applied.get(index);
        manager.removeAppliedGlitch(player, glitch);


        ItemStack item = manager.createGlitchItem(glitch);
        HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item);


        for (ItemStack remaining : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), remaining);
        }

        player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aWithdrew " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "afrom slot " + slotNum + " back into your inventory.");
        player.playSound(player.getLocation(), Sound.BLOCK_DISPENSER_DISPENSE, 1.0f, 1.2f);

        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Arrays.asList("1", "2").stream()
                    .filter(s -> s.startsWith(args[0]))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
