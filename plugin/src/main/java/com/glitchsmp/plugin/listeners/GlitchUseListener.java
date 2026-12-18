package com.glitchsmp.plugin.listeners;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.core.GlitchManager;
import com.glitchsmp.plugin.core.GlitchType;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.io.IOException;
import java.util.*;

public class GlitchUseListener implements Listener {

    private final GlitchSMPPlugin plugin;

    public GlitchUseListener(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onGlitchUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null) return;

        GlitchManager manager = plugin.getGlitchManager();
        GlitchType glitch = manager.getGlitchType(item);
        if (glitch == null) return;
        if (glitch.getTier() == GlitchType.Tier.SPECIAL) return;


        event.setCancelled(true);


        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }


        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }


        if (manager.hasAppliedGlitch(player, glitch)) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou already have " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "capplied! Use /withdraw to retrieve it.");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
        } else {
            boolean success = manager.applyGlitch(player, glitch);
            if (success) {

                item.setAmount(item.getAmount() - 1);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aBound " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aas one of your active glitches.");
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.2f);
            } else {
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou already have 2 glitches applied! Use /withdraw <1/2> to remove one first.");
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            }
        }
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        GlitchManager manager = plugin.getGlitchManager();
        GlitchType glitch = manager.getGlitchType(item);
        if (glitch == null) return;

        event.setCancelled(true);

        if (event.getHand() != EquipmentSlot.HAND) return;

        if (manager.isServerWideShutdownActive()) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are disabled!");
            return;
        }

        if (!manager.areGlitchesEnabled()) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are disabled in the config!");
            return;
        }

        if (!plugin.canUseGlitch(player)) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are disabled in this region!");
            return;
        }

        if (glitch == GlitchType.MORPH && event.getRightClicked() instanceof Player target) {
            if (!manager.isGlitchEnabled(glitch)) {
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ " + glitch.getDisplayName() + " is disabled!");
                return;
            }
            if (manager.isOnCooldown(player, glitch)) {
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cMorph Glitch is on cooldown.");
                return;
            }

            if (!plugin.canAffectWithGlitch(player, target)) {
                player.sendMessage(plugin.affectDenyMessage(player, target));
                return;
            }


            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aYou have morphed into " + target.getName() + " for 30 minutes!");
            player.playSound(player.getLocation(), Sound.ENTITY_ZOMBIE_VILLAGER_CONVERTED, 1.0f, 1.2f);
            copyPlayerAppearance(player, target);

            manager.setCooldown(player, glitch, manager.getCooldownDuration(glitch));
        }
    }

    @EventHandler
    public void onPlayerSwapHandItems(org.bukkit.event.player.PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        GlitchManager manager = plugin.getGlitchManager();
        List<GlitchType> applied = manager.getAppliedGlitches(player);
        if (applied.isEmpty()) return;

        event.setCancelled(true);


        if (manager.isServerWideShutdownActive()) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are currently disabled server-wide! (" +
                    manager.getServerWideShutdownRemainingSeconds() + "s remaining)");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }

        if (!manager.areGlitchesEnabled()) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are disabled in the config!");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }


        if (manager.isNearDiffuser(player)) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Your glitches are being suppressed by a nearby Diffuser Glitch!");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }


        if (manager.getFreezeEffectActive().getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou are frozen and cannot use glitches!");
            return;
        }

        if (!plugin.canUseGlitch(player)) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are disabled in this region!");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }

        int index = player.isSneaking() ? 1 : 0;
        if (index >= applied.size()) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou do not have a glitch applied to this slot! (Need 2 applied glitches for Shift+Swap)");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.8f);
            return;
        }

        GlitchType glitch = applied.get(index);

        if (!manager.isGlitchEnabled(glitch)) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ " + glitch.getDisplayName() + " is disabled!");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }


        if (manager.isOnCooldown(player, glitch)) {
            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cis on cooldown for another " +
                    manager.getCooldownSecondsRemaining(player, glitch) + "s.");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }


        boolean activated = triggerGlitchEffect(player, glitch);

        if (activated) {
            int cooldownDuration = manager.getCooldownDuration(glitch);
            if (cooldownDuration > 0 && glitch != GlitchType.REWIND) {
                manager.setCooldown(player, glitch, cooldownDuration);
            }
        }
    }

    private boolean triggerGlitchEffect(Player player, GlitchType glitch) {
        GlitchManager manager = plugin.getGlitchManager();
        Location loc = player.getLocation();
        World world = player.getWorld();

        switch (glitch) {
            case TELEPORT:
                Block targetBlock = player.getTargetBlockExact(100);
                if (targetBlock == null || targetBlock.getType() == Material.AIR) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cNo valid target block within 100 blocks.");
                    return false;
                }
                Location dest = targetBlock.getLocation().add(0.5, 1, 0.5);
                dest.setYaw(player.getLocation().getYaw());
                dest.setPitch(player.getLocation().getPitch());


                if (dest.getBlock().getType().isSolid() || dest.clone().add(0, 1, 0).getBlock().getType().isSolid()) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cTarget location is obstructed!");
                    return false;
                }

                world.spawnParticle(Particle.PORTAL, player.getLocation(), 50, 0.5, 1.0, 0.5, 0.2);
                world.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);

                player.teleport(dest);

                world.spawnParticle(Particle.PORTAL, dest, 50, 0.5, 1.0, 0.5, 0.2);
                world.playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.2f);
                return true;

            case DASH:
                Vector dir = loc.getDirection().normalize();
                player.setVelocity(dir.multiply(2.2).setY(0.4));
                world.playSound(loc, Sound.ENTITY_WIND_CHARGE_THROW, 1.0f, 1.5f);
                world.spawnParticle(Particle.CLOUD, loc, 30, 0.3, 0.3, 0.3, 0.1);


                new BukkitRunnable() {
                    int ticks = 0;
                    @Override
                    public void run() {
                        if (ticks++ > 8 || !player.isOnline()) {
                            cancel();
                            return;
                        }
                        player.getWorld().spawnParticle(Particle.CRIT, player.getLocation(), 5, 0.1, 0.1, 0.1, 0.05);
                    }
                }.runTaskTimer(plugin, 0, 1);
                return true;

            case GLIDE:
                player.setVelocity(loc.getDirection().multiply(1.5).setY(0.8));
                player.setGliding(true);
                world.playSound(loc, Sound.ITEM_ARMOR_EQUIP_ELYTRA, 1.0f, 1.0f);
                world.spawnParticle(Particle.GUST_EMITTER_LARGE, loc, 3, 0.5, 0.5, 0.5, 0.1);


                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!player.isOnline() || player.isDead()) {
                            cancel();
                            return;
                        }
                        if (player.getLocation().add(0, -0.1, 0).getBlock().getType().isSolid()) {
                            player.setGliding(false);
                            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aLand gliding complete!");
                            cancel();
                            return;
                        }

                        Vector push = player.getLocation().getDirection().multiply(0.2);
                        player.setVelocity(player.getVelocity().add(push));
                        player.getWorld().spawnParticle(Particle.FIREWORK, player.getLocation(), 2, 0.1, 0.1, 0.1, 0.01);
                    }
                }.runTaskTimer(plugin, 5, 2);
                return true;

            case IMMUNITY:
                manager.getImmunityActive().put(player.getUniqueId(), System.currentTimeMillis() + 20000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "d" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lIMMUNITY GLITCH ACTIVE! " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eYou are invulnerable to all damage for 20 seconds!");
                world.playSound(loc, Sound.ITEM_SHIELD_BLOCK, 1.5f, 1.5f);

                new BukkitRunnable() {
                    int time = 0;
                    @Override
                    public void run() {
                        if (!player.isOnline() || time++ >= 20) {
                            cancel();
                            if (player.isOnline()) {
                                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lImmunity Glitch expired!");
                            }
                            return;
                        }
                        player.getWorld().spawnParticle(Particle.INSTANT_EFFECT, player.getLocation().add(0, 1, 0), 10, 0.4, 0.6, 0.4, 0.05);
                    }
                }.runTaskTimer(plugin, 0, 20);
                return true;

            case REWIND:
                if (!manager.getRewindCheckpoints().containsKey(player.getUniqueId())) {

                    manager.getRewindCheckpoints().put(player.getUniqueId(),
                            new GlitchManager.RewindCheckpoint(loc, (float) player.getHealth(), player.getFoodLevel()));
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eCheckpoint saved! Re-activate Rewind Glitch within 15 seconds to teleport back!");
                    player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);


                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (manager.getRewindCheckpoints().containsKey(player.getUniqueId())) {
                                manager.getRewindCheckpoints().remove(player.getUniqueId());
                                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cRewind Glitch window expired.");
                                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.8f);
                                manager.setCooldown(player, GlitchType.REWIND, manager.getCooldownDuration(GlitchType.REWIND));
                            }
                        }
                    }.runTaskLater(plugin, 300L);
                } else {

                    GlitchManager.RewindCheckpoint cp = manager.getRewindCheckpoints().remove(player.getUniqueId());
                    world.spawnParticle(Particle.REVERSE_PORTAL, player.getLocation(), 40, 0.5, 1.0, 0.5, 0.1);
                    player.teleport(cp.location);
                    player.setHealth(Math.min(player.getMaxHealth(), cp.health));
                    player.setFoodLevel(cp.foodLevel);
                    world.spawnParticle(Particle.PORTAL, cp.location, 40, 0.5, 1.0, 0.5, 0.1);
                    world.playSound(cp.location, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aRewound to your saved location!");

                    manager.setCooldown(player, GlitchType.REWIND, manager.getCooldownDuration(GlitchType.REWIND));
                }
                return true;

            case EFFECT:
                Collection<PotionEffect> effects = player.getActivePotionEffects();
                if (effects.isEmpty()) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou have no active status effects to upgrade!");
                    return false;
                }
                for (PotionEffect effect : effects) {
                    player.removePotionEffect(effect.getType());
                    player.addPotionEffect(new PotionEffect(
                            effect.getType(),
                            30 * 20,
                            effect.getAmplifier() + 1,
                            false,
                            true
                    ));
                }
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aUpgraded all active status effects by +1 Level for 30s!");
                world.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                world.spawnParticle(Particle.HAPPY_VILLAGER, loc.add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
                return true;

            case INVISIBILITY:
                manager.getInvisibilityActive().put(player.getUniqueId(), System.currentTimeMillis() + (120 * 1000L));
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 120 * 20, 0, false, false));
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aYou are now completely invisible for 2 minutes! Hiding armor and held items...");


                for (Player other : Bukkit.getOnlinePlayers()) {
                    if (other == player) continue;
                    other.sendEquipmentChange(player, EquipmentSlot.HEAD, new ItemStack(Material.AIR));
                    other.sendEquipmentChange(player, EquipmentSlot.CHEST, new ItemStack(Material.AIR));
                    other.sendEquipmentChange(player, EquipmentSlot.LEGS, new ItemStack(Material.AIR));
                    other.sendEquipmentChange(player, EquipmentSlot.FEET, new ItemStack(Material.AIR));
                    other.sendEquipmentChange(player, EquipmentSlot.HAND, new ItemStack(Material.AIR));
                    other.sendEquipmentChange(player, EquipmentSlot.OFF_HAND, new ItemStack(Material.AIR));
                }


                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (manager.getInvisibilityActive().remove(player.getUniqueId()) == null) {
                            return;
                        }
                        if (player.isOnline()) {
                            player.removePotionEffect(PotionEffectType.INVISIBILITY);
                            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cInvisibility Glitch expired! Re-showing armor.");
                            player.updateInventory();
                        }
                    }
                }.runTaskLater(plugin, 120 * 20L);

                world.playSound(loc, Sound.ENTITY_PHANTOM_BITE, 1.0f, 1.5f);
                return true;

            case SHULKER:

                Inventory shulkerInv = Bukkit.createInventory(player, 27, Component.text("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "dGlitch Virtual Shulker Box"));


                PersistentDataContainer pdc = player.getPersistentDataContainer();
                NamespacedKey shulkerDataKey = new NamespacedKey(plugin, "virtual_shulker_items");
                String serialized = pdc.get(shulkerDataKey, PersistentDataType.STRING);
                if (serialized != null && !serialized.isEmpty()) {
                    try {
                        ItemStack[] items = deserializeItemStackArray(serialized);
                        shulkerInv.setContents(items);
                    } catch (Exception e) {
                        player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cFailed to load shulker items.");
                    }
                }

                player.openInventory(shulkerInv);


                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 30 * 20, 0, false, false));
                world.playSound(loc, Sound.BLOCK_SHULKER_BOX_OPEN, 1.0f, 1.0f);
                return true;

            case XRAY:
                manager.setCooldown(player, glitch, manager.getCooldownDuration(glitch));
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eScanning for players & ores in a 25-block radius...");
                world.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.5f);


                for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                    if (entity instanceof Player target && target != player) {
                        if (!plugin.canAffectWithGlitch(player, target)) continue;
                        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 20 * 20, 0, false, false));
                    }
                }


                new BukkitRunnable() {
                    @Override
                    public void run() {
                        List<BlockDisplay> displays = new ArrayList<>();
                        Location pLoc = player.getLocation();
                        int radius = 25;


                        Scoreboard board = player.getScoreboard();
                        registerXrayTeam(board, "XrayDiamond", org.bukkit.ChatColor.AQUA);
                        registerXrayTeam(board, "XrayEmerald", org.bukkit.ChatColor.GREEN);
                        registerXrayTeam(board, "XrayGold", org.bukkit.ChatColor.GOLD);
                        registerXrayTeam(board, "XrayDebris", org.bukkit.ChatColor.RED);

                        for (int x = -radius; x <= radius; x++) {
                            for (int y = -radius; y <= radius; y++) {
                                for (int z = -radius; z <= radius; z++) {
                                    Block b = pLoc.clone().add(x, y, z).getBlock();
                                    Material type = b.getType();
                                    if (type == Material.DIAMOND_ORE || type == Material.DEEPSLATE_DIAMOND_ORE ||
                                        type == Material.EMERALD_ORE || type == Material.DEEPSLATE_EMERALD_ORE ||
                                        type == Material.GOLD_ORE || type == Material.DEEPSLATE_GOLD_ORE ||
                                        type == Material.ANCIENT_DEBRIS) {

                                        Location oreLoc = b.getLocation();


                                        new BukkitRunnable() {
                                            @Override
                                            public void run() {
                                                if (player.isOnline() && displays.size() < 80) {
                                                    BlockDisplay display = (BlockDisplay) world.spawnEntity(oreLoc, EntityType.BLOCK_DISPLAY);
                                                    display.setBlock(b.getBlockData());
                                                    display.setGlowing(true);


                                                    String teamName = "XrayDiamond";
                                                    if (type == Material.EMERALD_ORE || type == Material.DEEPSLATE_EMERALD_ORE) teamName = "XrayEmerald";
                                                    else if (type == Material.GOLD_ORE || type == Material.DEEPSLATE_GOLD_ORE) teamName = "XrayGold";
                                                    else if (type == Material.ANCIENT_DEBRIS) teamName = "XrayDebris";

                                                    Team team = board.getTeam(teamName);
                                                    if (team != null) {
                                                        team.addEntry(display.getUniqueId().toString());
                                                    }

                                                    displays.add(display);
                                                }
                                            }
                                        }.runTask(plugin);
                                    }
                                }
                            }
                        }


                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                for (BlockDisplay d : displays) {
                                    if (d.isValid()) {
                                        d.remove();
                                    }
                                }
                            }
                        }.runTaskLater(plugin, 400L);
                    }
                }.runTaskAsynchronously(plugin);
                return true;

            case HORSETAMER:
                SkeletonHorse horse = (SkeletonHorse) world.spawnEntity(loc, EntityType.SKELETON_HORSE);
                horse.setTamed(true);
                horse.setOwner(player);
                horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));


                horse.getAttribute(org.bukkit.attribute.Attribute.MOVEMENT_SPEED).setBaseValue(0.5);
                horse.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).setBaseValue(30.0);
                horse.setHealth(30.0);
                horse.setJumpStrength(1.0);

                horse.addPassenger(player);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aMax-stat Skeleton Horse summoned! Will despawn in 5 mins or on dismount.");
                world.playSound(loc, Sound.ENTITY_HORSE_ARMOR, 1.0f, 1.2f);


                new BukkitRunnable() {
                    int timer = 0;
                    @Override
                    public void run() {
                        if (!horse.isValid() || horse.isDead() || timer++ >= 300 || horse.getPassengers().isEmpty()) {
                            cancel();
                            if (horse.isValid()) {
                                horse.getWorld().spawnParticle(Particle.SMOKE, horse.getLocation(), 30, 0.3, 0.5, 0.3, 0.05);
                                horse.remove();
                                if (player.isOnline()) {
                                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYour horse has returned to the digital matrix.");
                                }
                            }
                            return;
                        }
                    }
                }.runTaskTimer(plugin, 20, 20);
                return true;

            case FAKEBLOCK:
                Block lowerBlock = player.getLocation().getBlock();
                if (lowerBlock.getType() != Material.AIR) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cCannot place fake block here, space is not air!");
                    return false;
                }
                Location blockLoc = lowerBlock.getLocation();
                BlockData fakeData = Material.DIRT.createBlockData();


                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p != player) {
                        p.sendBlockChange(blockLoc, fakeData);
                    }
                }

                manager.getFakeBlocks().add(blockLoc);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aFake block placed at your lower half! Appears solid to others, passable to you.");
                world.playSound(blockLoc, Sound.BLOCK_GRASS_PLACE, 1.0f, 0.8f);


                new BukkitRunnable() {
                    @Override
                    public void run() {
                        manager.getFakeBlocks().remove(blockLoc);
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            p.sendBlockChange(blockLoc, blockLoc.getBlock().getBlockData());
                        }
                    }
                }.runTaskLater(plugin, 216000L);
                return true;

            case DIFFUSER:
                manager.getDiffuserActive().put(player.getUniqueId(), System.currentTimeMillis() + 60000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lDiffuser Glitch activated! Disabling enemy glitches in range for 60s.");
                world.playSound(loc, Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 0.5f);


                new BukkitRunnable() {
                    int count = 0;
                    @Override
                    public void run() {
                        if (!player.isOnline() || count++ >= 120 || !manager.getDiffuserActive().containsKey(player.getUniqueId())) {
                            cancel();
                            if (player.isOnline()) {
                                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cDiffuser field has expired.");
                            }
                            return;
                        }

                        Location center = player.getLocation();
                        center.getWorld().spawnParticle(Particle.ENCHANT, center, 10, 8.0, 1.0, 8.0, 0.05);


                        for (Entity e : player.getNearbyEntities(15, 15, 15)) {
                            if (e instanceof Player enemy && enemy != player) {


                                if (count % 10 == 0) {
                                    enemy.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Your glitches are being suppressed by a nearby Diffuser Glitch!");
                                    enemy.spawnParticle(Particle.LARGE_SMOKE, enemy.getLocation().add(0, 1, 0), 5, 0.2, 0.2, 0.2, 0.02);
                                }
                            }
                        }
                    }
                }.runTaskTimer(plugin, 0, 10);
                return true;

            case RAYCAST:
                RayTraceResult ray = world.rayTraceEntities(player.getEyeLocation(), player.getLocation().getDirection(), 30.0, 1.0, (entity) -> entity != player);
                Location beamEnd = null;
                LivingEntity hitEntity = null;

                if (ray != null) {
                    beamEnd = ray.getHitPosition().toLocation(world);
                    if (ray.getHitEntity() instanceof LivingEntity le) {
                        hitEntity = le;
                    }
                } else {
                    beamEnd = player.getEyeLocation().add(player.getLocation().getDirection().multiply(30.0));
                }


                Location origin = player.getEyeLocation().subtract(0, 0.3, 0);
                Vector direction = beamEnd.toVector().subtract(origin.toVector());
                double distance = direction.length();
                direction.normalize();

                for (double d = 0; d < distance; d += 0.5) {
                    Location point = origin.clone().add(direction.clone().multiply(d));
                    world.spawnParticle(Particle.END_ROD, point, 1, 0, 0, 0, 0);
                }

                world.playSound(loc, Sound.ENTITY_BREEZE_DEATH, 1.0f, 1.8f);

                if (hitEntity != null) {
                    if (!plugin.canAffectWithGlitch(player, hitEntity)) {
                        player.sendMessage(plugin.affectDenyMessage(player, hitEntity));
                        return true;
                    }

                    Block blockBeneath = hitEntity.getLocation().subtract(0, 0.5, 0).getBlock();
                    float resistance = blockBeneath.getType().getBlastResistance();


                    double baseDamage = 10.0;
                    double damageScale = 1.0 - Math.min(0.9, resistance / 1200.0);
                    double finalDamage = baseDamage * damageScale;

                    hitEntity.damage(finalDamage, player);
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aRaycast hit " + hitEntity.getName() + " dealing " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + String.format("%.1f", finalDamage / 2.0) + " hearts " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a(resistance: " + resistance + ")");
                    hitEntity.getWorld().spawnParticle(Particle.EXPLOSION, hitEntity.getLocation(), 5, 0.2, 0.2, 0.2, 0.05);
                }
                return true;

            case TELEKINESIS:
                if (manager.getTelekinesisSuspended().containsKey(player.getUniqueId())) {
                    Entity targetEnt = manager.getTelekinesisSuspended().remove(player.getUniqueId());
                    if (targetEnt != null) {
                        targetEnt.setGravity(true);
                        player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aReleased " + targetEnt.getName() + " early.");
                        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.5f);
                    }
                    return false;
                }


                RayTraceResult trace = world.rayTraceEntities(player.getEyeLocation(), player.getLocation().getDirection(), 30.0, 1.5, (e) -> e != player);
                if (trace == null || trace.getHitEntity() == null) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cNo entity in sight within 30 blocks.");
                    return false;
                }

                Entity target = trace.getHitEntity();
                if (!plugin.canAffectWithGlitch(player, target)) {
                    player.sendMessage(plugin.affectDenyMessage(player, target));
                    return false;
                }
                manager.getTelekinesisSuspended().put(player.getUniqueId(), target);

                long duration = (target instanceof Player) ? 5000L : 30000L;
                manager.getTelekinesisActive().put(player.getUniqueId(), System.currentTimeMillis() + duration);

                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aSuspended " + target.getName() + " in mid-air! Punch (left-click) to launch them!");
                world.playSound(loc, Sound.BLOCK_BEACON_AMBIENT, 1.0f, 1.8f);


                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!player.isOnline() || !target.isValid() || target.isDead() ||
                                !manager.getTelekinesisSuspended().containsKey(player.getUniqueId()) ||
                                System.currentTimeMillis() > manager.getTelekinesisActive().getOrDefault(player.getUniqueId(), 0L)) {
                            cancel();
                            if (manager.getTelekinesisSuspended().containsKey(player.getUniqueId())) {
                                manager.getTelekinesisSuspended().remove(player.getUniqueId());
                                target.setGravity(true);
                            }
                            return;
                        }


                        Location targetLoc = player.getEyeLocation().add(player.getLocation().getDirection().multiply(5.0));
                        target.setGravity(false);
                        target.setVelocity(new Vector(0, 0, 0));
                        target.teleport(targetLoc);
                        target.getWorld().spawnParticle(Particle.PORTAL, target.getLocation(), 4, 0.2, 0.2, 0.2, 0.01);
                    }
                }.runTaskTimer(plugin, 0, 1);
                return true;

            case CALAMITY:

                Block targetB = player.getTargetBlockExact(50);
                Location bhLoc = (targetB != null) ? targetB.getLocation().add(0.5, 2, 0.5) : player.getEyeLocation().add(player.getLocation().getDirection().multiply(15.0));

                if (!plugin.canAffectWithGlitch(player, bhLoc)) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Glitches are disabled at that location!");
                    return false;
                }

                int typeChoice = new Random().nextInt(3);
                String bhName = (typeChoice == 0) ? "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "5" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lVoid Singularity" : (typeChoice == 1) ? "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "d" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lDimensional Rift" : "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "4" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lCalamity Vortex";

                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "4Summoned " + bhName + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "4at target location!");
                world.playSound(bhLoc, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);


                new BukkitRunnable() {
                    int count = 0;
                    @Override
                    public void run() {
                        if (count++ > 300) {
                            cancel();
                            return;
                        }


                        if (typeChoice == 0) {
                            world.spawnParticle(Particle.PORTAL, bhLoc, 20, 1.5, 1.5, 1.5, 0.05);
                        } else if (typeChoice == 1) {
                            world.spawnParticle(Particle.WITCH, bhLoc, 20, 1.5, 1.5, 1.5, 0.05);
                        } else {
                            world.spawnParticle(Particle.DRAGON_BREATH, bhLoc, 20, 1.5, 1.5, 1.5, 0.05);
                        }
                        world.spawnParticle(Particle.LARGE_SMOKE, bhLoc, 5, 0.5, 0.5, 0.5, 0.01);


                        for (Entity e : bhLoc.getWorld().getNearbyEntities(bhLoc, 15, 15, 15)) {
                            if (e == player) continue;
                            if (!plugin.canAffectWithGlitch(player, e)) continue;
                            if (e instanceof LivingEntity || e instanceof Item) {
                                Vector v = bhLoc.toVector().subtract(e.getLocation().toVector());
                                double dist = v.length();
                                if (dist > 1.0) {
                                    v.normalize().multiply(0.25 / dist);
                                    e.setVelocity(e.getVelocity().add(v));
                                } else {

                                    if (e instanceof LivingEntity le) {
                                        le.damage(1.0, player);
                                    }
                                }
                            }
                        }
                    }
                }.runTaskTimer(plugin, 0, 1);
                return true;

            case ANTI_GLITCH:
                player.setVelocity(new Vector(0, 2.5, 0));
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lANTI-GLITCH: LEAPING INTO THE CALAMITY...");
                world.playSound(loc, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.5f, 0.5f);


                new BukkitRunnable() {
                    boolean falling = false;
                    @Override
                    public void run() {
                        if (!player.isOnline()) {
                            cancel();
                            return;
                        }
                        if (!falling && player.getVelocity().getY() < 0) {
                            falling = true;
                            player.setVelocity(new Vector(0, -3.0, 0));
                        }
                        if (falling && player.getLocation().add(0, -0.1, 0).getBlock().getType().isSolid()) {
                            cancel();


                            Location landLoc = player.getLocation();
                            landLoc.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, landLoc, 5, 1.0, 0.5, 1.0, 0.1);
                            landLoc.getWorld().playSound(landLoc, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.5f);


                            for (Entity e : player.getNearbyEntities(10, 5, 10)) {
                                if (e instanceof LivingEntity le && le != player) {
                                    if (!plugin.canAffectWithGlitch(player, le)) continue;
                                    le.damage(12.0, player);
                                    Vector push = le.getLocation().toVector().subtract(landLoc.toVector()).normalize().multiply(2.0).setY(0.8);
                                    le.setVelocity(push);
                                }
                            }


                            manager.setServerWideShutdown(60);
                            Bukkit.broadcast(Component.text("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l⚠ SERVER-WIDE GLITCH DIFFUSION IN EFFECT FOR 60 SECONDS! ⚠"));
                            for (Player p : Bukkit.getOnlinePlayers()) {
                                p.playSound(p.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.5f, 0.5f);
                            }
                        }
                    }
                }.runTaskTimer(plugin, 5, 1);
                return true;

            case DREAM:
                manager.getDreamActive().put(player.getUniqueId(), System.currentTimeMillis() + 120000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lDREAM GLITCH ACTIVE! " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eFor the next 2 minutes, all killed mobs drop 2x loot.");
                world.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 0.5f);
                return true;

            case DUPE:
                ItemStack itemInHand = player.getInventory().getItemInMainHand();
                if (itemInHand.getType() == Material.AIR || manager.getGlitchType(itemInHand) != null) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cCannot duplicate air or other glitch items!");
                    return false;
                }

                if (manager.isDupeBlacklisted(itemInHand.getType())) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cThis item is blacklisted from duplication!");
                    return false;
                }

                int chance = new Random().nextInt(100);
                ItemStack dupeItem = itemInHand.clone();
                int multiplier = manager.getDupeMultiplier();
                int maxStack = Math.max(1, dupeItem.getMaxStackSize());

                if (chance < 10) {
                    int amount = Math.min(multiplier * 2, maxStack);
                    dupeItem.setAmount(amount);
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lDOUBLE DUPE SUCCESSFUL! " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eDuplicated " + amount + " items!");
                    world.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.8f);
                    world.spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 50, 0.5, 1.0, 0.5, 0.2);
                } else {
                    int amount = Math.min(multiplier, maxStack);
                    dupeItem.setAmount(amount);
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aDuplication successful! " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "e+" + amount);
                    world.playSound(loc, Sound.BLOCK_ANVIL_USE, 1.0f, 1.2f);
                    world.spawnParticle(Particle.HAPPY_VILLAGER, loc, 20, 0.5, 1.0, 0.5, 0.1);
                }

                HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(dupeItem);
                for (ItemStack remaining : leftover.values()) {
                    world.dropItemNaturally(loc, remaining);
                }
                return true;

            case INVENTORY:
                manager.getInventoryStrikeActive().put(player.getUniqueId(), System.currentTimeMillis() + 15000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "bInventory Scrambler primed! Hit an opponent within 15 seconds to scramble their hotbar.");
                world.playSound(loc, Sound.BLOCK_LAVA_EXTINGUISH, 1.0f, 1.5f);
                return true;

            case ITEM:
                manager.getItemGlitchStrikeActive().put(player.getUniqueId(), System.currentTimeMillis() + 15000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "bWeapon Malfunction primed! Hit an opponent within 15 seconds to disable their melee weapons.");
                world.playSound(loc, Sound.BLOCK_ANVIL_LAND, 1.0f, 1.5f);
                return true;

            case VIRUS:
                manager.getVirusStrikeActive().put(player.getUniqueId(), System.currentTimeMillis() + 15000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "bVirus Injection primed! Hit an opponent within 15 seconds to infect their HUD.");
                world.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BIT, 1.0f, 0.5f);
                return true;

            case FREEZE:
                manager.getFreezeShieldActive().put(player.getUniqueId(), System.currentTimeMillis() + 15000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "9Freeze Shield active! If an enemy hits you within 15 seconds, they will be frozen for 4 seconds.");
                world.playSound(loc, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.5f);
                return true;

            case HEROBRINE:
                manager.getHerobrineActive().put(player.getUniqueId(), System.currentTimeMillis() + 30000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "4" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lDisguised as Herobrine! NAMETAG OBFUSCATED & ARMOR HIDDEN. Speed I buff on hit.");
                world.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);


                for (Player other : Bukkit.getOnlinePlayers()) {
                    if (other != player) {
                        other.sendEquipmentChange(player, EquipmentSlot.HEAD, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.CHEST, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.LEGS, new ItemStack(Material.AIR));
                        other.sendEquipmentChange(player, EquipmentSlot.FEET, new ItemStack(Material.AIR));
                    }
                }


                manager.getOriginalProfiles().putIfAbsent(player.getUniqueId(), manager.cloneProfile(player.getPlayerProfile()));


                com.destroystokyo.paper.profile.PlayerProfile playerProfile = manager.cloneProfile(player.getPlayerProfile());
                List<com.destroystokyo.paper.profile.ProfileProperty> toRemove = new ArrayList<>();
                for (com.destroystokyo.paper.profile.ProfileProperty prop : playerProfile.getProperties()) {
                    if (prop.getName().equals("textures")) {
                        toRemove.add(prop);
                    }
                }
                playerProfile.removeProperties(toRemove);
                playerProfile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty("textures", GlitchManager.HEROBRINE_SKIN_VALUE, GlitchManager.HEROBRINE_SKIN_SIGNATURE));
                player.setPlayerProfile(playerProfile);


                manager.refreshPlayerAppearance(player);


                Scoreboard mb = Bukkit.getScoreboardManager().getMainScoreboard();
                Team origTeam = mb.getEntryTeam(player.getName());
                if (origTeam != null && !origTeam.getName().equals("HerobrineName")) {
                    manager.getOriginalTeams().put(player.getUniqueId(), origTeam.getName());
                }


                for (Player online : Bukkit.getOnlinePlayers()) {
                    Scoreboard board = online.getScoreboard();
                    Team team = board.getTeam("HerobrineName");
                    if (team == null) {
                        team = board.registerNewTeam("HerobrineName");
                    }
                    team.setPrefix("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "k");
                    team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
                    team.addEntry(player.getName());
                }


                Scoreboard mainBoard = Bukkit.getScoreboardManager().getMainScoreboard();
                Team mainTeam = mainBoard.getTeam("HerobrineName");
                if (mainTeam == null) {
                    mainTeam = mainBoard.registerNewTeam("HerobrineName");
                }
                mainTeam.setPrefix("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "k");
                mainTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
                mainTeam.addEntry(player.getName());


                player.setPlayerListName("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "k" + player.getName());


                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (player.isOnline()) {
                            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cHerobrine Disguise expired.");


                            com.destroystokyo.paper.profile.PlayerProfile orig = manager.getOriginalProfiles().remove(player.getUniqueId());
                            if (orig != null) {
                                player.setPlayerProfile(orig);
                                for (Player other : Bukkit.getOnlinePlayers()) {
                                    if (other != player) {
                                        other.hidePlayer(plugin, player);
                                        other.showPlayer(plugin, player);
                                    }
                                }
                            }


                            for (Player online : Bukkit.getOnlinePlayers()) {
                                Scoreboard board = online.getScoreboard();
                                Team team = board.getTeam("HerobrineName");
                                if (team != null) {
                                    team.removeEntry(player.getName());
                                }
                            }


                            Scoreboard mb = Bukkit.getScoreboardManager().getMainScoreboard();
                            Team mt = mb.getTeam("HerobrineName");
                            if (mt != null) {
                                mt.removeEntry(player.getName());
                            }


                            String origTeamName = manager.getOriginalTeams().remove(player.getUniqueId());
                            if (origTeamName != null) {
                                for (Player online : Bukkit.getOnlinePlayers()) {
                                    Scoreboard board = online.getScoreboard();
                                    Team team = board.getTeam(origTeamName);
                                    if (team != null) {
                                        team.addEntry(player.getName());
                                    }
                                }
                                Scoreboard mainBoard = Bukkit.getScoreboardManager().getMainScoreboard();
                                Team mainTeam = mainBoard.getTeam(origTeamName);
                                if (mainTeam != null) {
                                    mainTeam.addEntry(player.getName());
                                }
                            }


                            player.setPlayerListName(null);

                            player.updateInventory();
                        }
                    }
                }.runTaskLater(plugin, 30 * 20L);
                return true;

            case REDSTONE:
                Block b = player.getTargetBlockExact(10);
                if (b == null || b.getType() == Material.AIR) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cLook at a nearby block to glitch its redstone power.");
                    return false;
                }
                Location targetLoc = b.getLocation();
                Material oldType = b.getType();
                BlockData oldData = b.getBlockData();


                b.setType(Material.REDSTONE_BLOCK);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aRedstone power injected at targeted block!");
                world.playSound(targetLoc, Sound.BLOCK_NOTE_BLOCK_BIT, 1.0f, 1.5f);
                world.spawnParticle(Particle.DUST, targetLoc.add(0.5, 0.5, 0.5), 20, 0.3, 0.3, 0.3, new Particle.DustOptions(Color.RED, 1.5f));

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (b.getType() == Material.REDSTONE_BLOCK) {
                            b.setType(oldType);
                            b.setBlockData(oldData);
                            world.playSound(targetLoc, Sound.BLOCK_REDSTONE_TORCH_BURNOUT, 1.0f, 0.8f);
                        }
                    }
                }.runTaskLater(plugin, 200L);
                return true;

            case CRASH:

                RayTraceResult targetRes = world.rayTraceEntities(player.getEyeLocation(), player.getLocation().getDirection(), 15.0, 1.0, (e) -> e instanceof Player && e != player);
                if (targetRes == null || !(targetRes.getHitEntity() instanceof Player targetPlayer)) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cLook at a targeted opponent within 15 blocks to crash their client.");
                    return false;
                }

                if (!plugin.canAffectWithGlitch(player, targetPlayer)) {
                    player.sendMessage(plugin.affectDenyMessage(player, targetPlayer));
                    return false;
                }


                manager.getThrottledPlayers().put(targetPlayer.getUniqueId(), System.currentTimeMillis() + 15000L);
                targetPlayer.kick(Component.text("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cCONNECTION THROTTLED\n\n" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Your connection was temporarily throttled due to a server-side client crash trigger."));

                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aCrashed game client of " + targetPlayer.getName() + "! They are locked out for 15 seconds.");
                world.playSound(loc, Sound.BLOCK_GLASS_BREAK, 1.0f, 0.5f);
                world.spawnParticle(Particle.EXPLOSION, targetPlayer.getLocation(), 10, 0.2, 0.2, 0.2, 0.05);
                return true;

            case MORPH:
                RayTraceResult morphRay = world.rayTraceEntities(player.getEyeLocation(), player.getLocation().getDirection(), 15.0, 1.0, (e) -> e instanceof Player && e != player);
                if (morphRay == null || !(morphRay.getHitEntity() instanceof Player targetPlayerToMorph)) {
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cLook at a player within 15 blocks to morph into them.");
                    return false;
                }
                if (!plugin.canAffectWithGlitch(player, targetPlayerToMorph)) {
                    player.sendMessage(plugin.affectDenyMessage(player, targetPlayerToMorph));
                    return false;
                }
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aYou have morphed into " + targetPlayerToMorph.getName() + " for 30 minutes!");
                player.playSound(player.getLocation(), Sound.ENTITY_ZOMBIE_VILLAGER_CONVERTED, 1.0f, 1.2f);
                copyPlayerAppearance(player, targetPlayerToMorph);
                return true;

            case HYPNOSIS:
                manager.getHypnosisActive().put(player.getUniqueId(), System.currentTimeMillis() + 15000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "bHypnosis primed! Strike a mob or a player holding an unsigned book within 15 seconds.");
                world.playSound(loc, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.0f, 1.5f);
                return true;

            case SOUL_SPLITTER:
                manager.getSoulSplitterStrikeActive().put(player.getUniqueId(), System.currentTimeMillis() + 15000L);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "bSoul Splitter primed! Melee strike an opponent within 15 seconds to split their soul.");
                world.playSound(loc, Sound.ENTITY_VEX_CHARGE, 1.0f, 1.2f);
                return true;

            default:
                return false;
        }
    }

    private void copyPlayerAppearance(Player player, Player target) {
        GlitchManager manager = plugin.getGlitchManager();
        manager.applyMorph(player, target);


        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;
                if (manager.getMorphActive().getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {

                    return;
                }
                if (!manager.getMorphTargets().containsKey(player.getUniqueId())) {
                    return;
                }
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYour Morph has expired!");
                manager.clearMorph(player);
            }
        }.runTaskLater(plugin, 30 * 60 * 20L);
    }

    private String serializeItemStackArray(ItemStack[] items) {
        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            org.bukkit.util.io.BukkitObjectOutputStream out = new org.bukkit.util.io.BukkitObjectOutputStream(bos);
            out.writeInt(items.length);
            for (ItemStack item : items) {
                out.writeObject(item);
            }
            out.close();
            byte[] bytes = bos.toByteArray();
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            return "";
        }
    }

    private ItemStack[] deserializeItemStackArray(String data) {
        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            java.io.ByteArrayInputStream is = new java.io.ByteArrayInputStream(bytes);
            org.bukkit.util.io.BukkitObjectInputStream in = new org.bukkit.util.io.BukkitObjectInputStream(is);
            int length = in.readInt();
            ItemStack[] items = new ItemStack[length];
            for (int i = 0; i < length; i++) {
                items[i] = (ItemStack) in.readObject();
            }
            in.close();
            return items;
        } catch (Exception e) {
            return new ItemStack[27];
        }
    }

    private void registerXrayTeam(Scoreboard board, String name, org.bukkit.ChatColor color) {
        Team team = board.getTeam(name);
        if (team == null) {
            team = board.registerNewTeam(name);
        }
        team.setColor(color);
    }
}
