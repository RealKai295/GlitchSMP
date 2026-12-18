package com.glitchsmp.plugin.core;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.List;

public class ActionBarHUD extends BukkitRunnable {

    private final GlitchSMPPlugin plugin;

    public ActionBarHUD(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        GlitchManager manager = plugin.getGlitchManager();
        long now = System.currentTimeMillis();

        for (Player player : Bukkit.getOnlinePlayers()) {
            sendHUD(player);


            if (manager.getHerobrineActive().getOrDefault(player.getUniqueId(), 0L) > now) {
                ItemStack herobrineHead = manager.createHerobrineSkull();
                for (Player other : Bukkit.getOnlinePlayers()) {
                    if (other != player && other.getWorld() == player.getWorld() && other.getLocation().distance(player.getLocation()) < 80.0) {
                        other.sendEquipmentChange(player, EquipmentSlot.HEAD, herobrineHead);
                        other.sendEquipmentChange(player, EquipmentSlot.CHEST, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.LEGS, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.FEET, new ItemStack(Material.AIR));
                    }
                }


                for (Player online : Bukkit.getOnlinePlayers()) {
                    Scoreboard board = online.getScoreboard();
                    Team team = board.getTeam("HerobrineName");
                    if (team == null) {
                        team = board.registerNewTeam("HerobrineName");
                    }
                    team.setPrefix(ColorUtil.color("&k"));
                    team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
                    if (!team.hasEntry(player.getName())) {
                        team.addEntry(player.getName());
                    }
                }


                Scoreboard mainBoard = Bukkit.getScoreboardManager().getMainScoreboard();
                Team mainTeam = mainBoard.getTeam("HerobrineName");
                if (mainTeam == null) {
                    mainTeam = mainBoard.registerNewTeam("HerobrineName");
                }
                mainTeam.setPrefix(ColorUtil.color("&k"));
                mainTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
                if (!mainTeam.hasEntry(player.getName())) {
                    mainTeam.addEntry(player.getName());
                }
            }


            if (manager.getInvisibilityActive().getOrDefault(player.getUniqueId(), 0L) > now) {
                for (Player other : Bukkit.getOnlinePlayers()) {
                    if (other != player && other.getWorld() == player.getWorld() && other.getLocation().distance(player.getLocation()) < 80.0) {
                        other.sendEquipmentChange(player, EquipmentSlot.HEAD, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.CHEST, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.LEGS, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.FEET, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.HAND, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.OFF_HAND, new ItemStack(Material.AIR));
                    }
                }
            }


            if (manager.getMorphActive().getOrDefault(player.getUniqueId(), 0L) > now) {
                manager.tickMorphNametag(player);
                String targetName = manager.getMorphTargets().get(player.getUniqueId());
                if (targetName != null) {
                    Player target = Bukkit.getPlayerExact(targetName);
                    if (target != null && target.isOnline()) {
                        manager.spoofMorphEquipment(player, target);
                    }
                }
            }
        }
    }

    private void sendHUD(Player player) {
        GlitchManager manager = plugin.getGlitchManager();
        List<GlitchType> applied = manager.getAppliedGlitches(player);

        if (applied.isEmpty()) {
            if (manager.isServerWideShutdownActive()) {
                long remaining = manager.getServerWideShutdownRemainingSeconds();
                player.sendActionBar(ColorUtil.component("&c⚠ SERVER GLITCH SYSTEM MALFUNCTION: " + remaining + "s ⚠"));
            }
            return;
        }


        StringBuilder hudBuilder = new StringBuilder();
        int count = 0;
        for (GlitchType glitch : applied) {
            if (count > 0) {
                hudBuilder.append("  ");
            }

            hudBuilder.append(glitch.getUnicodeIcon()).append(" ");

            boolean isActive = false;
            long now = System.currentTimeMillis();

            if (glitch == GlitchType.HEROBRINE && manager.getHerobrineActive().getOrDefault(player.getUniqueId(), 0L) > now) {
                isActive = true;
            } else if (glitch == GlitchType.DREAM && manager.getDreamActive().getOrDefault(player.getUniqueId(), 0L) > now) {
                isActive = true;
            } else if (glitch == GlitchType.IMMUNITY && manager.getImmunityActive().getOrDefault(player.getUniqueId(), 0L) > now) {
                isActive = true;
            } else if (glitch == GlitchType.DIFFUSER && manager.getDiffuserActive().getOrDefault(player.getUniqueId(), 0L) > now) {
                isActive = true;
            }

            if (isActive) {
                hudBuilder.append("&d&lACTIVE");
            } else if (manager.isOnCooldown(player, glitch)) {
                int secs = manager.getCooldownSecondsRemaining(player, glitch);
                hudBuilder.append("&c").append(secs).append("s");
            } else {
                hudBuilder.append("&aReady&r");
            }
            count++;
        }

        if (manager.isServerWideShutdownActive()) {
            long remaining = manager.getServerWideShutdownRemainingSeconds();
            hudBuilder.append(" &8| &c⚠ SHUTDOWN: ").append(remaining).append("s");
        }

        player.sendActionBar(ColorUtil.component(hudBuilder.toString()));
    }
}
