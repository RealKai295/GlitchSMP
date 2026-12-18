package com.glitchsmp.plugin.commands;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.core.TrustManager;
import com.glitchsmp.plugin.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

public class TrustCommand implements CommandExecutor, TabCompleter {

    private final GlitchSMPPlugin plugin;

    public TrustCommand(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ColorUtil.color("&cOnly players can use this command!"));
            return true;
        }

        TrustManager trust = plugin.getTrustManager();
        String cmd = command.getName().toLowerCase(Locale.ROOT);

        if (cmd.equals("untrust")) {
            return handleUntrust(player, trust, args);
        }
        return handleTrust(player, trust, args);
    }

    private boolean handleTrust(Player player, TrustManager trust, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            sendTrustList(player, trust);
            return true;
        }

        OfflinePlayer target = resolvePlayer(args[0]);
        if (target == null || target.getUniqueId() == null) {
            player.sendMessage(ColorUtil.color("&cPlayer not found: &f" + args[0]));
            return true;
        }
        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(ColorUtil.color("&cYou cannot trust yourself!"));
            return true;
        }

        String name = target.getName() != null ? target.getName() : args[0];
        if (trust.trust(player.getUniqueId(), target.getUniqueId())) {
            player.sendMessage(ColorUtil.color("&aTrusted &f" + name + "&a. Your glitches will not affect them."));
        } else {
            player.sendMessage(ColorUtil.color("&e" + name + " &7is already trusted."));
        }
        return true;
    }

    private boolean handleUntrust(Player player, TrustManager trust, String[] args) {
        if (args.length == 0) {
            player.sendMessage(ColorUtil.color("&cUsage: /untrust <player>"));
            sendTrustList(player, trust);
            return true;
        }

        OfflinePlayer target = resolvePlayer(args[0]);
        UUID targetId = null;
        String name = args[0];

        if (target != null && target.getUniqueId() != null
                && (target.hasPlayedBefore() || target.isOnline() || trust.isTrusted(player.getUniqueId(), target.getUniqueId()))) {
            targetId = target.getUniqueId();
            if (target.getName() != null) {
                name = target.getName();
            }
        } else {
            for (UUID trustedId : trust.getTrusted(player.getUniqueId())) {
                String trustedName = trust.displayName(trustedId);
                if (trustedName.equalsIgnoreCase(args[0])) {
                    targetId = trustedId;
                    name = trustedName;
                    break;
                }
            }
        }

        if (targetId == null) {
            player.sendMessage(ColorUtil.color("&cCould not find trusted player: &f" + args[0]));
            return true;
        }

        if (trust.untrust(player.getUniqueId(), targetId)) {
            player.sendMessage(ColorUtil.color("&cUntrusted &f" + name + "&c. They can be affected by your glitches again."));
        } else {
            player.sendMessage(ColorUtil.color("&e" + name + " &7is not on your trust list."));
        }
        return true;
    }

    private void sendTrustList(Player player, TrustManager trust) {
        var list = trust.getTrusted(player.getUniqueId());
        if (list.isEmpty()) {
            player.sendMessage(ColorUtil.color("&7You have no trusted players. Use &f/trust <player>&7."));
            return;
        }
        player.sendMessage(ColorUtil.color("&d&lTrusted players &7(" + list.size() + "):"));
        for (UUID id : list) {
            player.sendMessage(ColorUtil.color("&8- &f" + trust.displayName(id)));
        }
    }

    private OfflinePlayer resolvePlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        for (OfflinePlayer offline : Bukkit.getOfflinePlayers()) {
            if (offline.getName() != null && offline.getName().equalsIgnoreCase(name)) {
                return offline;
            }
        }
        return null;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!(sender instanceof Player player) || args.length != 1) {
            return Collections.emptyList();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        if (command.getName().equalsIgnoreCase("untrust")) {
            List<String> names = new ArrayList<>();
            for (UUID id : plugin.getTrustManager().getTrusted(player.getUniqueId())) {
                String name = plugin.getTrustManager().displayName(id);
                if (name.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                    names.add(name);
                }
            }
            return names;
        }

        List<String> suggestions = Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                .filter(name -> !name.equalsIgnoreCase(player.getName()))
                .collect(Collectors.toCollection(ArrayList::new));
        if ("list".startsWith(prefix)) {
            suggestions.add(0, "list");
        }
        return suggestions;
    }
}
