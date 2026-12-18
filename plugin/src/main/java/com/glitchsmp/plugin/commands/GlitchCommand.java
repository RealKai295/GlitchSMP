package com.glitchsmp.plugin.commands;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.core.GlitchManager;
import com.glitchsmp.plugin.core.GlitchType;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class GlitchCommand implements CommandExecutor, TabCompleter {

    private final GlitchSMPPlugin plugin;

    public GlitchCommand(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("glitchsmp.admin")) {
            sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou do not have permission to execute this command!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        GlitchManager manager = plugin.getGlitchManager();
        String sub = args[0].toLowerCase();

        switch (sub) {
            case "list":
                sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "b" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l=== Available Glitches & Items ===");
                for (GlitchType type : GlitchType.values()) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "8- " + type.getUnicodeIcon() + " " + type.getTier().getDisplayName() + " " + type.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7(" + type.name() + ")");
                }
                break;

            case "give":
                if (args.length < 3) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /glitch give <player> <glitch_name>");
                    return true;
                }
                Player targetPlayer = Bukkit.getPlayer(args[1]);
                if (targetPlayer == null) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer not found!");
                    return true;
                }
                String glitchName = args[2].toUpperCase();
                try {
                    GlitchType glitch = GlitchType.valueOf(glitchName);
                    ItemStack glitchItem = manager.createGlitchItem(glitch);
                    targetPlayer.getInventory().addItem(glitchItem);
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aGave " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "f1x " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "ato " + targetPlayer.getName());
                    targetPlayer.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aYou have received the " + glitch.getDisplayName() + "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a!");
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvalid glitch name! Use /glitch list to see names.");
                }
                break;

            case "clear":
                if (args.length < 2) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /glitch clear <player>");
                    return true;
                }
                Player clearTarget = Bukkit.getPlayer(args[1]);
                if (clearTarget == null) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer not found!");
                    return true;
                }
                manager.clearCooldowns(clearTarget);
                sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aCleared all glitch cooldowns for " + clearTarget.getName());
                clearTarget.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aYour glitch cooldowns have been cleared by an admin!");
                break;

            case "cooldown":
                if (args.length < 4) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /glitch cooldown <player> <glitch_name> <seconds>");
                    return true;
                }
                Player cdPlayer = Bukkit.getPlayer(args[1]);
                if (cdPlayer == null) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer not found!");
                    return true;
                }
                String cdGlitchName = args[2].toUpperCase();
                try {
                    GlitchType glitch = GlitchType.valueOf(cdGlitchName);
                    int seconds = Integer.parseInt(args[3]);
                    manager.setCooldown(cdPlayer, glitch, seconds);
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aSet " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "acooldown to " + seconds + "s for " + cdPlayer.getName());
                } catch (NumberFormatException e) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cSeconds must be a number!");
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvalid glitch name!");
                }
                break;

            case "unlock":
                if (args.length < 3) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /glitch unlock <player> <glitch_name>");
                    return true;
                }
                Player unlockPlayer = Bukkit.getPlayer(args[1]);
                if (unlockPlayer == null) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer not found!");
                    return true;
                }
                String unlockGlitchName = args[2].toUpperCase();
                try {
                    GlitchType glitch = GlitchType.valueOf(unlockGlitchName);
                    manager.unlockGlitch(unlockPlayer, glitch);
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aUnlocked " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "afor " + unlockPlayer.getName());
                    unlockPlayer.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aAdmin unlocked the " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "afor you!");
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvalid glitch name!");
                }
                break;

            case "lock":
                if (args.length < 3) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /glitch lock <player> <glitch_name>");
                    return true;
                }
                Player lockPlayer = Bukkit.getPlayer(args[1]);
                if (lockPlayer == null) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer not found!");
                    return true;
                }
                String lockGlitchName = args[2].toUpperCase();
                try {
                    GlitchType glitch = GlitchType.valueOf(lockGlitchName);
                    manager.lockGlitch(lockPlayer, glitch);
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aLocked " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "afor " + lockPlayer.getName());
                    lockPlayer.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cAdmin locked the " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cfor you.");
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvalid glitch name!");
                }
                break;

            case "reload":
                plugin.loadConfiguration();
                boolean enabled = plugin.getGlitchManager().areGlitchesEnabled();
                sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aGlitchSMP configuration reloaded!");
                sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Glitches enabled: "
                        + (enabled ? "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aYES" : "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cNO"));
                break;

            case "gui":
                if (!(sender instanceof Player guiPlayer)) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cOnly players can open the admin GUI!");
                    return true;
                }
                plugin.getAdminGUI().open(guiPlayer);
                break;

            case "apply":
                if (args.length < 3) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /glitch apply <player> <glitch_name>");
                    return true;
                }
                Player applyTarget = Bukkit.getPlayer(args[1]);
                if (applyTarget == null) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer not found!");
                    return true;
                }
                String applyGlitchName = args[2].toUpperCase();
                try {
                    GlitchType glitch = GlitchType.valueOf(applyGlitchName);
                    boolean success = manager.applyGlitch(applyTarget, glitch);
                    if (success) {
                        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aBound " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "afor " + applyTarget.getName());
                        applyTarget.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aAdmin bound the " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aas one of your active glitches!");
                    } else {
                        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cFailed to bind. Player might already have this glitch bound or has hit the limit of 2.");
                    }
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvalid glitch name!");
                }
                break;

            case "remove":
                if (args.length < 3) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUsage: /glitch remove <player> <glitch_name>");
                    return true;
                }
                Player removeTarget = Bukkit.getPlayer(args[1]);
                if (removeTarget == null) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer not found!");
                    return true;
                }
                String removeGlitchName = args[2].toUpperCase();
                try {
                    GlitchType glitch = GlitchType.valueOf(removeGlitchName);
                    boolean success = manager.removeAppliedGlitch(removeTarget, glitch);
                    if (success) {
                        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cUnbound " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cfor " + removeTarget.getName());
                        removeTarget.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cAdmin unbound the " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cfrom your active glitches.");
                    } else {
                        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cPlayer does not have this glitch bound.");
                    }
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvalid glitch name!");
                }
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "b" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l=== GlitchSMP Admin Commands ===");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch give <player> <glitch> " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Give glitch item");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch apply <player> <glitch> " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Bind glitch to player");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch remove <player> <glitch> " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Unbind glitch from player");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch clear <player> " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Reset cooldowns");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch cooldown <player> <glitch> <sec> " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Set cooldown");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch unlock <player> <glitch> " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Unlock glitch on Action Bar");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch lock <player> <glitch> " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Lock glitch on Action Bar");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch gui " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Open admin item GUI");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch reload " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- Reload configuration");
        sender.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "3/glitch list " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7- List available glitches");
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Arrays.asList("give", "clear", "cooldown", "unlock", "lock", "list", "reload", "apply", "remove", "gui").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("list") || args[0].equalsIgnoreCase("reload") || args[0].equalsIgnoreCase("gui")) {
                return Collections.emptyList();
            }
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("cooldown") ||
                    args[0].equalsIgnoreCase("unlock") || args[0].equalsIgnoreCase("lock") ||
                    args[0].equalsIgnoreCase("apply") || args[0].equalsIgnoreCase("remove")) {
                return Arrays.stream(GlitchType.values())
                        .map(Enum::name)
                        .filter(name -> name.toLowerCase().startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        return Collections.emptyList();
    }
}
