package com.glitchsmp.plugin.listeners;

import com.glitchsmp.plugin.GlitchSMPPlugin;
import com.glitchsmp.plugin.core.GlitchManager;
import com.glitchsmp.plugin.core.GlitchType;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.io.IOException;
import java.util.*;

public class GlitchCombatListener implements Listener {

    private final GlitchSMPPlugin plugin;

    public GlitchCombatListener(GlitchSMPPlugin plugin) {
        this.plugin = plugin;
    }


    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        GlitchManager manager = plugin.getGlitchManager();
        long now = System.currentTimeMillis();


        if (manager.isServerWideShutdownActive()) {

        }

        if (event.getEntity() instanceof Player invisVictim) {
            Player playerSource = null;
            if (event.getDamager() instanceof Player p) {
                playerSource = p;
            } else if (event.getDamager() instanceof Projectile projectile
                    && projectile.getShooter() instanceof Player shooter) {
                playerSource = shooter;
            }
            if (playerSource != null
                    && manager.getInvisibilityActive().getOrDefault(invisVictim.getUniqueId(), 0L) > now) {
                clearInvisibility(invisVictim);
            }
        }


        if (event.getDamager() instanceof Player attacker) {
            UUID attackerId = attacker.getUniqueId();
            boolean attackerDiffused = manager.isNearDiffuser(attacker) || manager.isServerWideShutdownActive()
                    || !manager.areGlitchesEnabled();


            if (manager.getItemGlitchStrikeActive().getOrDefault(attackerId, 0L) > now) {
                ItemStack weapon = attacker.getInventory().getItemInMainHand();
                Material type = weapon.getType();
                if (type.name().contains("SWORD") || type.name().contains("AXE") || type == Material.MACE) {
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Your melee weapons are currently disabled by Item Glitch!");
                    attacker.playSound(attacker.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 0.5f);
                    event.setCancelled(true);
                    return;
                }
            }


            if (manager.getFreezeEffectActive().getOrDefault(attackerId, 0L) > now) {
                event.setCancelled(true);
                return;
            }


            if (!attackerDiffused && manager.getHerobrineActive().getOrDefault(attackerId, 0L) > now) {
                attacker.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 0, false, false));

                Random r = new Random();
                int roll = r.nextInt(100);
                if (roll < 5) {
                    attacker.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 100, 0, false, false));
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "6" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l[Herobrine] " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aReceived saturation boost!");
                }

                roll = r.nextInt(100);
                if (roll < 10) {
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "6" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l[Herobrine] " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eUnleashing lightning strike shockwaves!");
                    for (Entity entity : attacker.getNearbyEntities(8, 8, 8)) {
                        if (entity instanceof LivingEntity le && le != attacker) {
                            if (!plugin.canAffectWithGlitch(attacker, le)) continue;
                            attacker.getWorld().strikeLightningEffect(le.getLocation());
                            le.damage(4.0, attacker);
                        }
                    }
                }
            }


            if (event.getEntity() instanceof Player victim) {
                UUID victimId = victim.getUniqueId();
                boolean victimDiffused = manager.isNearDiffuser(victim) || manager.isServerWideShutdownActive()
                        || !manager.areGlitchesEnabled();
                boolean canAffectVictim = plugin.canAffectWithGlitch(attacker, victim);


                if (!victimDiffused && manager.getFreezeShieldActive().getOrDefault(victimId, 0L) > now
                        && plugin.canAffectWithGlitch(victim, attacker)) {
                    manager.getFreezeShieldActive().remove(victimId);
                    manager.getFreezeEffectActive().put(attackerId, now + 4000L);
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lYOU HAVE BEEN FROZEN BY A FREEZE SHIELD!");
                    victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aYour Freeze Shield froze " + attacker.getName() + "!");
                    attacker.playSound(attacker.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 0.5f);


                    attacker.setVelocity(new Vector(0, 0, 0));

                    new BukkitRunnable() {
                        int count = 0;
                        @Override
                        public void run() {
                            if (count++ > 80 || !attacker.isOnline()) {
                                cancel();
                                return;
                            }

                            if (attacker.isOnline()) {
                                attacker.spawnParticle(Particle.SNOWFLAKE, attacker.getLocation().add(0, 1, 0), 5, 0.3, 0.5, 0.3, 0.01);
                            }
                        }
                    }.runTaskTimer(plugin, 0, 1);
                }


                if (canAffectVictim && !attackerDiffused && manager.getInventoryStrikeActive().getOrDefault(attackerId, 0L) > now) {
                    manager.getInventoryStrikeActive().remove(attackerId);
                    scrambleInventory(victim);
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aScrambled the hotbar of " + victim.getName() + "!");
                    victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lYOUR HOTBAR HAS BEEN SCRAMBLED!");
                    victim.playSound(victim.getLocation(), Sound.BLOCK_DISPENSER_FAIL, 1.0f, 0.5f);
                }


                if (canAffectVictim && !attackerDiffused && manager.getItemGlitchStrikeActive().getOrDefault(attackerId, 0L) > now) {
                    manager.getItemGlitchStrikeActive().remove(attackerId);

                    manager.getItemGlitchStrikeActive().put(victimId, now + 30000L);
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aDisabled the melee weapons of " + victim.getName() + " for 30s!");
                    victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lYOUR MELEE WEAPONS ARE DISABLED FOR 30 SECONDS!");
                    victim.playSound(victim.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 0.5f);
                }


                if (canAffectVictim && !attackerDiffused && manager.getVirusStrikeActive().getOrDefault(attackerId, 0L) > now) {
                    manager.getVirusStrikeActive().remove(attackerId);

                    manager.getVirusEffectActive().put(victimId, now + 10000L);
                    attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aInjected virus into " + victim.getName() + "'s HUD!");
                    victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lWARNING: VIRUS DETECTED IN HUD LAYOUT!");


                    new BukkitRunnable() {
                        int duration = 0;
                        @Override
                        public void run() {
                            if (duration++ >= 10 || !victim.isOnline() || !manager.getVirusEffectActive().containsKey(victimId)) {
                                cancel();
                                return;
                            }

                            victim.sendTitle("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a" + com.glitchsmp.plugin.util.ColorUtil.glyph(0xE005), "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cGlitch Virus Active", 0, 22, 0);
                            victim.playSound(victim.getLocation(), Sound.BLOCK_NOTE_BLOCK_BIT, 0.3f, 0.5f);
                        }
                    }.runTaskTimer(plugin, 0, 20);
                }


                if (canAffectVictim && !attackerDiffused && manager.getSoulSplitterStrikeActive().getOrDefault(attackerId, 0L) > now) {
                    manager.getSoulSplitterStrikeActive().remove(attackerId);
                    executeSoulSplit(victim, attacker);
                }


                if (canAffectVictim && !attackerDiffused && manager.getHypnosisActive().getOrDefault(attackerId, 0L) > now) {
                    manager.getHypnosisActive().remove(attackerId);

                    ItemStack attackerOff = attacker.getInventory().getItemInOffHand();
                    ItemStack attackerMain = attacker.getInventory().getItemInMainHand();
                    ItemStack book = null;
                    EquipmentSlot slot = null;
                    boolean isAttackerBook = false;

                    if (attackerOff != null && attackerOff.getType() == Material.WRITABLE_BOOK) {
                        book = attackerOff;
                        slot = EquipmentSlot.OFF_HAND;
                        isAttackerBook = true;
                    } else if (attackerMain != null && attackerMain.getType() == Material.WRITABLE_BOOK) {
                        book = attackerMain;
                        slot = EquipmentSlot.HAND;
                        isAttackerBook = true;
                    }

                    if (book == null) {
                        ItemStack victimOff = victim.getInventory().getItemInOffHand();
                        ItemStack victimMain = victim.getInventory().getItemInMainHand();
                        if (victimOff != null && victimOff.getType() == Material.WRITABLE_BOOK) {
                            book = victimOff;
                            slot = EquipmentSlot.OFF_HAND;
                        } else if (victimMain != null && victimMain.getType() == Material.WRITABLE_BOOK) {
                            book = victimMain;
                            slot = EquipmentSlot.HAND;
                        }
                    }

                    if (book != null) {

                        ItemStack signed = new ItemStack(Material.WRITTEN_BOOK);
                        org.bukkit.inventory.meta.BookMeta originalMeta = (org.bukkit.inventory.meta.BookMeta) book.getItemMeta();
                        org.bukkit.inventory.meta.BookMeta meta = (org.bukkit.inventory.meta.BookMeta) signed.getItemMeta();

                        if (meta != null && originalMeta != null) {

                            if (originalMeta.hasPages()) {
                                meta.setPages(originalMeta.getPages());
                            }


                            String title = "Book";
                            if (originalMeta.hasDisplayName()) {

                                title = originalMeta.getDisplayName();
                            } else if (originalMeta.hasTitle() && originalMeta.getTitle() != null && !originalMeta.getTitle().isEmpty()) {
                                title = originalMeta.getTitle();
                            }
                            meta.setTitle(title);


                            meta.setAuthor(victim.getName());

                            signed.setItemMeta(meta);
                        }

                        if (isAttackerBook) {
                            attacker.getInventory().setItem(slot, signed);
                            attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aHypnotized " + victim.getName() + " into signing your book!");
                            victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lYou were hypnotized into signing " + attacker.getName() + "'s book!");
                        } else {
                            victim.getInventory().setItem(slot, null);
                            victim.getWorld().dropItemNaturally(victim.getLocation(), signed);
                            attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aHypnotized " + victim.getName() + " into signing their book!");
                            victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lYou were hypnotized into signing and dropping your book!");
                        }
                        victim.playSound(victim.getLocation(), Sound.ENTITY_ILLUSIONER_PREPARE_BLINDNESS, 1.0f, 1.0f);
                    }
                }
            }


            if (!attackerDiffused && manager.getHypnosisActive().getOrDefault(attackerId, 0L) > now && event.getEntity() instanceof Creature mob) {
                if (!plugin.canAffectWithGlitch(attacker, mob)) {
                    return;
                }
                manager.getHypnosisActive().remove(attackerId);

                mob.setCustomName("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a" + attacker.getName() + "'s Thrall");
                mob.setCustomNameVisible(true);


                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!mob.isValid() || mob.isDead() || !attacker.isOnline()) {
                            cancel();
                            return;
                        }
                        if (mob.getLocation().distance(attacker.getLocation()) > 30.0) {
                            mob.teleport(attacker.getLocation());
                        }


                        double minDist = 15.0;
                        LivingEntity target = null;
                        for (Entity e : mob.getNearbyEntities(15, 10, 15)) {
                            if (e instanceof Monster monster) {
                                double d = monster.getLocation().distance(mob.getLocation());
                                if (d < minDist) {
                                    minDist = d;
                                    target = monster;
                                }
                            }
                        }
                        if (target != null) {
                            mob.setTarget(target);
                        }
                    }
                }.runTaskTimer(plugin, 0, 40);

                attacker.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aHypnotized the mob! It is now your passive ally.");
                mob.getWorld().spawnParticle(Particle.HEART, mob.getLocation().add(0, 1, 0), 10, 0.2, 0.2, 0.2, 0.05);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            GlitchManager manager = plugin.getGlitchManager();
            long now = System.currentTimeMillis();
            UUID uuid = player.getUniqueId();


            if (manager.getImmunityActive().getOrDefault(uuid, 0L) > now) {
                event.setCancelled(true);
                return;
            }

            if (manager.getHerobrineActive().getOrDefault(uuid, 0L) > now) {

                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 0, false, false));

                Random r = new Random();
                int roll = r.nextInt(100);
                if (roll < 5) {

                    player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 100, 0, false, false));
                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "6" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l[Herobrine] " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aReceived saturation boost!");
                }

                roll = r.nextInt(100);
                if (roll < 10) {

                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "6" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l[Herobrine] " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eUnleashing lightning strike shockwaves!");
                    for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
                        if (entity instanceof LivingEntity le && le != player) {
                            if (!plugin.canAffectWithGlitch(player, le)) continue;
                            player.getWorld().strikeLightningEffect(le.getLocation());
                            le.damage(4.0, player);
                        }
                    }
                }
            }
        }
    }


    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            GlitchManager manager = plugin.getGlitchManager();
            if (manager.getFreezeEffectActive().getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {
                event.setCancelled(true);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYour inventory is locked while frozen!");
            }
        }
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        GlitchManager manager = plugin.getGlitchManager();
        if (manager.getFreezeEffectActive().getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {
            event.setCancelled(true);
        }
    }


    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player && event.getView().getTitle().equals("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "dGlitch Virtual Shulker Box")) {
            Inventory inv = event.getInventory();
            ItemStack[] contents = inv.getContents();


            String serialized = serializeItemStackArray(contents);

            PersistentDataContainer pdc = player.getPersistentDataContainer();
            NamespacedKey shulkerDataKey = new NamespacedKey(plugin, "virtual_shulker_items");
            pdc.set(shulkerDataKey, PersistentDataType.STRING, serialized);

            player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "dVirtual Shulker Box saved successfully.");
            player.playSound(player.getLocation(), Sound.BLOCK_SHULKER_BOX_CLOSE, 1.0f, 1.0f);
        }
    }


    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        GlitchManager manager = plugin.getGlitchManager();
        long expiry = manager.getThrottledPlayers().getOrDefault(player.getUniqueId(), 0L);
        if (System.currentTimeMillis() < expiry) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Component.text("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cCONNECTION THROTTLED\n\n" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Please wait 15 seconds before trying to reconnect."));
        }
    }


    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();
        if (killer == null) return;

        GlitchManager manager = plugin.getGlitchManager();
        if (manager.getDreamActive().getOrDefault(killer.getUniqueId(), 0L) > System.currentTimeMillis()
                && manager.hasAppliedGlitch(killer, GlitchType.DREAM)
                && manager.isGlitchEnabled(GlitchType.DREAM)) {

            if (entity.getType() == EntityType.SHULKER) {
                return;
            }


            List<ItemStack> drops = event.getDrops();
            List<ItemStack> newDrops = new ArrayList<>();
            for (ItemStack drop : drops) {
                if (drop.getType() == Material.WITHER_SKELETON_SKULL || drop.getType().name().contains("SHULKER_BOX")) {
                    newDrops.add(drop);
                    continue;
                }

                ItemStack copy = drop.clone();
                copy.setAmount(Math.min(drop.getMaxStackSize(), drop.getAmount() * 2));
                newDrops.add(copy);
            }

            drops.clear();
            drops.addAll(newDrops);

            killer.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "a" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l[Dream Glitch] " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eMultiplied drops of " + entity.getName() + " by 2x!");
            killer.playSound(killer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.5f);
        }
    }

    private void scrambleInventory(Player player) {
        List<ItemStack> items = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            ItemStack it = player.getInventory().getItem(i);
            if (it != null && it.getType() != Material.AIR) {
                items.add(it);
            }
            player.getInventory().setItem(i, null);
        }

        Collections.shuffle(items);

        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < 9; i++) slots.add(i);
        Collections.shuffle(slots);

        for (ItemStack it : items) {
            int slot = slots.remove(0);
            player.getInventory().setItem(slot, it);
        }
    }

    private void clearInvisibility(Player player) {
        GlitchManager manager = plugin.getGlitchManager();
        manager.getInvisibilityActive().remove(player.getUniqueId());
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
        player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYour Invisibility Glitch was broken by player damage!");

        ItemStack air = new ItemStack(Material.AIR);
        ItemStack helmet = player.getInventory().getHelmet() != null ? player.getInventory().getHelmet() : air;
        ItemStack chest = player.getInventory().getChestplate() != null ? player.getInventory().getChestplate() : air;
        ItemStack legs = player.getInventory().getLeggings() != null ? player.getInventory().getLeggings() : air;
        ItemStack boots = player.getInventory().getBoots() != null ? player.getInventory().getBoots() : air;

        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other == player) continue;
            other.sendEquipmentChange(player, EquipmentSlot.HEAD, helmet);
            other.sendEquipmentChange(player, EquipmentSlot.CHEST, chest);
            other.sendEquipmentChange(player, EquipmentSlot.LEGS, legs);
            other.sendEquipmentChange(player, EquipmentSlot.FEET, boots);
            other.sendEquipmentChange(player, EquipmentSlot.HAND, player.getInventory().getItemInMainHand());
            other.sendEquipmentChange(player, EquipmentSlot.OFF_HAND, player.getInventory().getItemInOffHand());
        }

        player.updateInventory();
    }

    private void executeSoulSplit(Player victim, Player attacker) {
        GlitchManager manager = plugin.getGlitchManager();
        UUID victimId = victim.getUniqueId();
        Location orgLoc = victim.getLocation();
        org.bukkit.GameMode originalMode = victim.getGameMode();


        ArmorStand bodyStand = (ArmorStand) victim.getWorld().spawnEntity(orgLoc, EntityType.ARMOR_STAND);
        bodyStand.setCustomName("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "b" + victim.getName() + "'s Physical Body");
        bodyStand.setCustomNameVisible(true);
        bodyStand.setGravity(true);
        bodyStand.setBasePlate(false);
        bodyStand.setArms(true);


        bodyStand.getEquipment().setHelmet(victim.getInventory().getHelmet());
        bodyStand.getEquipment().setChestplate(victim.getInventory().getChestplate());
        bodyStand.getEquipment().setLeggings(victim.getInventory().getLeggings());
        bodyStand.getEquipment().setBoots(victim.getInventory().getBoots());


        manager.getSoulSplitStates().put(victimId, new GlitchManager.SoulSplitState(orgLoc, bodyStand, originalMode));


        Vector push = orgLoc.getDirection().multiply(-1.5).setY(0.4);
        victim.setVelocity(push);


        victim.setGameMode(GameMode.SPECTATOR);

        victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "lYOUR SOUL HAS BEEN SPLIT FROM YOUR BODY!");
        victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "eFly back close to your physical body to reconnect!");
        victim.playSound(victim.getLocation(), Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1.5f, 0.5f);


        new BukkitRunnable() {
            @Override
            public void run() {
                if (manager.getSoulSplitStates().containsKey(victimId)) {
                    GlitchManager.SoulSplitState state = manager.getSoulSplitStates().remove(victimId);
                    if (state != null && state.soulStand.isValid()) {
                        state.soulStand.remove();
                    }
                    if (victim.isOnline()) {
                        victim.setGameMode(state.originalGameMode);
                        victim.teleport(state.physicalLocation);
                        victim.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cSoul split expired. Reconnected automatically.");
                    }
                }
            }
        }.runTaskLater(plugin, 300L);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        GlitchManager manager = plugin.getGlitchManager();
        List<GlitchType> applied = manager.getAppliedGlitches(player);
        if (applied.isEmpty()) return;


        Random random = new Random();
        int index = random.nextInt(applied.size());
        GlitchType glitch = applied.get(index);


        manager.removeAppliedGlitch(player, glitch);


        ItemStack itemStack = manager.createGlitchItem(glitch);
        Item droppedItem = player.getWorld().dropItemNaturally(player.getLocation(), itemStack);
        droppedItem.setGlowing(true);


        player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "l[Glitch Drop] " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "cYou died and dropped your " + glitch.getDisplayName() + " " + com.glitchsmp.plugin.util.ColorUtil.SECTION + "con the floor!");
        player.playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.8f);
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

    @EventHandler
    public void onPlayerSwing(org.bukkit.event.player.PlayerAnimationEvent event) {
        Player player = event.getPlayer();
        GlitchManager manager = plugin.getGlitchManager();
        if (manager.getTelekinesisSuspended().containsKey(player.getUniqueId())) {
            Entity target = manager.getTelekinesisSuspended().remove(player.getUniqueId());
            if (target != null) {
                target.setGravity(true);
                if (!plugin.canAffectWithGlitch(player, target)) {
                    player.sendMessage(plugin.affectDenyMessage(player, target));
                    return;
                }

                Vector dir = player.getLocation().getDirection().multiply(2.5).setY(0.8);
                target.setVelocity(dir);
                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aLaunched " + target.getName() + "!");
                player.playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_THROW, 1.0f, 1.2f);
            }
        }
    }

    @EventHandler
    public void onPlayerMove(org.bukkit.event.player.PlayerMoveEvent event) {
        Player player = event.getPlayer();
        GlitchManager manager = plugin.getGlitchManager();
        if (manager.getFreezeEffectActive().getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {
            Location from = event.getFrom();
            Location to = event.getTo();
            if (from.getX() != to.getX() || from.getZ() != to.getZ() || from.getY() != to.getY()) {
                Location loc = from.clone();
                loc.setYaw(to.getYaw());
                loc.setPitch(to.getPitch());
                event.setTo(loc);
            }
        }


        if (manager.getSoulSplitStates().containsKey(player.getUniqueId())) {
            GlitchManager.SoulSplitState state = manager.getSoulSplitStates().get(player.getUniqueId());
            if (state != null && state.soulStand.isValid()) {
                if (player.getLocation().distance(state.soulStand.getLocation()) <= 1.5) {
                    manager.getSoulSplitStates().remove(player.getUniqueId());
                    state.soulStand.remove();

                    player.setGameMode(state.originalGameMode);
                    player.teleport(state.physicalLocation);

                    player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aReconnected with your physical body!");
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerMoveFakeBlock(org.bukkit.event.player.PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        GlitchManager manager = plugin.getGlitchManager();
        Location below = player.getLocation().getBlock().getLocation();
        Location below2 = player.getLocation().subtract(0, 0.5, 0).getBlock().getLocation();

        boolean onFakeBlock = manager.getFakeBlocks().contains(below) || manager.getFakeBlocks().contains(below2);

        if (onFakeBlock) {
            if (!player.getAllowFlight()) {
                player.setAllowFlight(true);
            }
        } else {
            if (player.getAllowFlight()) {
                boolean nearAny = false;
                for (Location loc : manager.getFakeBlocks()) {
                    if (loc.getWorld() == player.getWorld() && loc.distanceSquared(player.getLocation()) < 4.0) {
                        nearAny = true;
                        break;
                    }
                }
                if (!nearAny) {
                    player.setAllowFlight(false);
                    player.setFlying(false);
                }
            }
        }
    }

    @EventHandler
    public void onBodyInteract(org.bukkit.event.player.PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity clicked = event.getRightClicked();
        GlitchManager manager = plugin.getGlitchManager();
        UUID uuid = player.getUniqueId();

        if (manager.getSoulSplitStates().containsKey(uuid)) {
            GlitchManager.SoulSplitState state = manager.getSoulSplitStates().get(uuid);
            if (state != null && clicked == state.soulStand) {
                event.setCancelled(true);
                manager.getSoulSplitStates().remove(uuid);
                state.soulStand.remove();

                player.setGameMode(state.originalGameMode);
                player.teleport(state.physicalLocation);

                player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aReconnected with your physical body!");
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
            }
        }
    }

    @EventHandler
    public void onBodyDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof ArmorStand stand) {
            GlitchManager manager = plugin.getGlitchManager();
            for (Map.Entry<UUID, GlitchManager.SoulSplitState> entry : manager.getSoulSplitStates().entrySet()) {
                if (entry.getValue().soulStand == stand) {
                    Player player = Bukkit.getPlayer(entry.getKey());
                    if (player != null && player.isOnline()) {
                        player.damage(event.getFinalDamage());
                        player.sendMessage("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "c⚠ Your physical body is taking damage!");
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(org.bukkit.event.player.PlayerQuitEvent event) {
        Player player = event.getPlayer();
        GlitchManager manager = plugin.getGlitchManager();
        UUID uuid = player.getUniqueId();

        if (manager.getHerobrineActive().containsKey(uuid)) {
            manager.getHerobrineActive().remove(uuid);


            com.destroystokyo.paper.profile.PlayerProfile orig = manager.getOriginalProfiles().remove(uuid);
            if (orig != null) {
                player.setPlayerProfile(orig);
            }


            for (Player online : Bukkit.getOnlinePlayers()) {
                org.bukkit.scoreboard.Scoreboard board = online.getScoreboard();
                org.bukkit.scoreboard.Team team = board.getTeam("HerobrineName");
                if (team != null) {
                    team.removeEntry(player.getName());
                }
            }


            org.bukkit.scoreboard.Scoreboard mb = Bukkit.getScoreboardManager().getMainScoreboard();
            org.bukkit.scoreboard.Team mt = mb.getTeam("HerobrineName");
            if (mt != null) {
                mt.removeEntry(player.getName());
            }


            String origTeamName = manager.getOriginalTeams().remove(uuid);
            if (origTeamName != null) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    org.bukkit.scoreboard.Scoreboard board = online.getScoreboard();
                    org.bukkit.scoreboard.Team team = board.getTeam(origTeamName);
                    if (team != null) {
                        team.addEntry(player.getName());
                    }
                }
                org.bukkit.scoreboard.Scoreboard mainBoard = Bukkit.getScoreboardManager().getMainScoreboard();
                org.bukkit.scoreboard.Team mainTeam = mainBoard.getTeam(origTeamName);
                if (mainTeam != null) {
                    mainTeam.addEntry(player.getName());
                }
            }
        }

        manager.getInvisibilityActive().remove(uuid);

        if (manager.getSoulSplitStates().containsKey(uuid)) {
            GlitchManager.SoulSplitState state = manager.getSoulSplitStates().remove(uuid);
            if (state != null) {
                state.soulStand.remove();
                player.setGameMode(state.originalGameMode);
                player.teleport(state.physicalLocation);
            }
        }

        if (manager.getMorphActive().containsKey(uuid)) {
            manager.clearMorph(player);
        }
    }
}
