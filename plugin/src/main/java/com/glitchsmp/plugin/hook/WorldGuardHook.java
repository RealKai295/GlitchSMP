package com.glitchsmp.plugin.hook;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;


public final class WorldGuardHook {

    private static Object glitchFlag;
    private static boolean available;

    private WorldGuardHook() {
    }


    public static void registerFlag() throws Exception {
        Plugin wgPlugin = Bukkit.getPluginManager().getPlugin("WorldGuard");
        if (wgPlugin == null) {
            available = false;
            return;
        }

        Class<?> worldGuardClass = Class.forName("com.sk89q.worldguard.WorldGuard");
        Object worldGuard = worldGuardClass.getMethod("getInstance").invoke(null);
        Object flagRegistry = worldGuardClass.getMethod("getFlagRegistry").invoke(worldGuard);

        Class<?> stateFlagClass = Class.forName("com.sk89q.worldguard.protection.flags.StateFlag");
        Constructor<?> stateFlagCtor = stateFlagClass.getConstructor(String.class, boolean.class);

        try {
            Object flag = stateFlagCtor.newInstance("glitch", true);
            flagRegistry.getClass().getMethod("register", Class.forName("com.sk89q.worldguard.protection.flags.Flag"))
                    .invoke(flagRegistry, flag);
            glitchFlag = flag;
        } catch (ReflectiveOperationException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            if (cause.getClass().getName().contains("FlagConflictException")
                    || (e.getCause() != null && e.getCause().getClass().getName().contains("FlagConflictException"))) {
                Object existing = flagRegistry.getClass().getMethod("get", String.class).invoke(flagRegistry, "glitch");
                if (existing != null && stateFlagClass.isInstance(existing)) {
                    glitchFlag = existing;
                } else {
                    throw new IllegalStateException("WorldGuard flag 'glitch' conflict with non-StateFlag", cause);
                }
            } else {
                throw e;
            }
        }

        available = glitchFlag != null;
    }

    public static boolean isAvailable() {
        return available && glitchFlag != null;
    }

    public static boolean canUseGlitch(Player player) {
        return testGlitch(player, player.getLocation());
    }

    public static boolean canAffect(Player actor, Entity target) {
        if (target == null) {
            return true;
        }
        return testGlitch(actor, target.getLocation());
    }

    public static boolean canAffect(Player actor, Location targetLocation) {
        if (targetLocation == null) {
            return true;
        }
        return testGlitch(actor, targetLocation);
    }

    private static boolean testGlitch(Player actor, Location location) {
        if (!isAvailable() || location.getWorld() == null) {
            return true;
        }

        try {
            Class<?> bukkitAdapter = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
            Object weLoc = bukkitAdapter.getMethod("adapt", Location.class).invoke(null, location);
            Object weWorld = bukkitAdapter.getMethod("adapt", org.bukkit.World.class).invoke(null, location.getWorld());

            Class<?> wgPluginClass = Class.forName("com.sk89q.worldguard.bukkit.WorldGuardPlugin");
            Object wgPlugin = wgPluginClass.getMethod("inst").invoke(null);
            Object localPlayer = wgPluginClass.getMethod("wrapPlayer", Player.class).invoke(wgPlugin, actor);

            Class<?> worldGuardClass = Class.forName("com.sk89q.worldguard.WorldGuard");
            Object worldGuard = worldGuardClass.getMethod("getInstance").invoke(null);
            Object platform = worldGuardClass.getMethod("getPlatform").invoke(worldGuard);
            Object sessionManager = platform.getClass().getMethod("getSessionManager").invoke(platform);

            Boolean bypass = (Boolean) sessionManager.getClass()
                    .getMethod("hasBypass", Class.forName("com.sk89q.worldguard.LocalPlayer"),
                            Class.forName("com.sk89q.worldedit.world.World"))
                    .invoke(sessionManager, localPlayer, weWorld);
            if (Boolean.TRUE.equals(bypass)) {
                return true;
            }

            Object regionContainer = platform.getClass().getMethod("getRegionContainer").invoke(platform);
            Object query = regionContainer.getClass().getMethod("createQuery").invoke(regionContainer);

            Class<?> stateFlagClass = Class.forName("com.sk89q.worldguard.protection.flags.StateFlag");
            Method testState = null;
            for (Method method : query.getClass().getMethods()) {
                if (!method.getName().equals("testState")) {
                    continue;
                }
                Class<?>[] params = method.getParameterTypes();
                if (params.length >= 3
                        && params[0].getName().contains("Location")
                        && params[1].getName().contains("RegionAssociable")) {
                    testState = method;
                    break;
                }
            }
            if (testState == null) {
                return true;
            }


            Object flags = java.lang.reflect.Array.newInstance(stateFlagClass, 1);
            java.lang.reflect.Array.set(flags, 0, glitchFlag);
            Object result = testState.invoke(query, weLoc, localPlayer, flags);
            return Boolean.TRUE.equals(result);
        } catch (Throwable t) {

            return true;
        }
    }
}
