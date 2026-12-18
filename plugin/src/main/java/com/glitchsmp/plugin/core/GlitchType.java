package com.glitchsmp.plugin.core;


public enum GlitchType {
    CRASH("Crash Glitch", Tier.BASE, 120, 0xE928, "minecraft:glitches/crasher",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Strikes a targeted opponent,", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7forcing their game client to crash.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Prevents them from reconnecting for 15s."),

    REDSTONE("Redstone Glitch", Tier.BASE, 30, 0xE904, "minecraft:glitches/redstone",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Interact with and disable/power", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7redstone mechanics remotely."),

    DREAM("Dream Glitch", Tier.BASE, 300, 0xE930, "minecraft:glitches/dream",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7For 2 minutes, killed mobs drop", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "72x loot (excluding shulker boxes)."),

    DUPE("Dupe Glitch", Tier.BASE, 1500, 0xE931, "minecraft:glitches/dupe",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Instantly duplicates item in hand.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Small chance of a double duplication."),

    INVENTORY("Inventory Glitch", Tier.BASE, 600, 0xE916, "minecraft:glitches/inventory",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Next strike within 15s scrambles", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7the victim's hotbar layout."),

    ITEM("Item Glitch", Tier.BASE, 90, 0xE932, "minecraft:glitches/item",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Next strike within 15s disables", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7the victim's melee weapons for 30s."),

    HEROBRINE("Herobrine Glitch", Tier.BASE, 240, 0xE933, "minecraft:glitches/herobrine",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Disguises you as Herobrine for 30s.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Hides armor visually. Speed I on hit.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Chance for saturation & lightning on hit."),

    VIRUS("Virus Glitch", Tier.BASE, 90, 0xE906, "minecraft:glitches/virus",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Next strike within 15s blocks the", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7victim's screen with a green virus HUD."),

    FAKEBLOCK("Fake Block Glitch", Tier.BASE, 300, 0xE903, "minecraft:glitches/fakeblock",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Places a phantom block at your lower half.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Solid to others, passable to you."),

    FREEZE("Freeze Glitch", Tier.BASE, 90, 0xE902, "minecraft:glitches/freeze",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Defensive shield for 15s. If hit,", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7attacker is frozen in place for 4s."),

    EFFECT("Effect Glitch", Tier.BASE, 240, 0xE929, "minecraft:glitches/effect",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Upgrades all active status effect", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7levels on you by +1 for 30 seconds."),

    IMMUNITY("Immunity Glitch", Tier.BASE, 300, 0xE919, "minecraft:glitches/immunity",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Grants total damage immunity", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7for 20 seconds."),

    TELEPORT("Teleport Glitch", Tier.BASE, 15, 0xE915, "minecraft:glitches/teleport",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Instantly teleports you to your", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7crosshair target (up to 100 blocks)."),

    GLIDE("Glide Glitch", Tier.BASE, 20, 0xE907, "minecraft:glitches/windcharge",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Launches you into an Elytra glide", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7without needing an Elytra or firework."),

    INVISIBILITY("Invisibility Glitch", Tier.BASE, 120, 0xE924, "minecraft:glitches/invis",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Renders you completely invisible,", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7hiding armor and held items.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Broken completely if hit by a player."),

    DIFFUSER("Diffuser Glitch", Tier.BASE, 600, 0xE925, "minecraft:glitches/diffuser",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Creates a localized aura for 60s", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7that suppresses enemy player glitches."),

    MORPH("Morph Glitch", Tier.BASE, 600, 0xE922, "minecraft:glitches/morph",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Copies name, skin, and armor cosmetics", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7of target player for 30 minutes."),

    HORSETAMER("Horsetamer Glitch", Tier.MATRIX, 180, 0xE911, "minecraft:glitches/horsetamer",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Spawns a max-stat Skeleton Horse", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7and mounts you for 5 minutes."),

    DASH("Dash Glitch", Tier.MATRIX, 30, 0xE927, "minecraft:glitches/dash",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Instantly propels you forward", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7by 13 blocks."),

    SHULKER("Shulker Glitch", Tier.MATRIX, 10, 0xE935, "minecraft:glitches/shulker",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Access shulker box storage instantly.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Provides Resistance I when held."),

    REWIND("Rewind Glitch", Tier.MATRIX, 240, 0xE917, "minecraft:glitches/rewind",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Saves your location. Re-activate", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7within 15s to teleport back."),

    XRAY("Xray Glitch", Tier.MATRIX, 240, 0xE926, "minecraft:glitches/xray",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Highlights players & ores in a", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "725-block radius for 20 seconds."),

    HYPNOSIS("Hypnosis Glitch", Tier.MATRIX, 240, 0xE909, "minecraft:glitches/hypnosis",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Hypnotizes struck mob as ally or", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7forces player to sign unsigned book."),

    TELEKINESIS("Telekinesis Glitch", Tier.MATRIX, 180, 0xE912, "minecraft:glitches/telekinesis",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Suspends target in mid-air.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Left-click to launch them with velocity."),

    RAYCAST("Raycast Glitch", Tier.MATRIX, 120, 0xE913, "minecraft:glitches/raycast",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Fires energy beam dealing up to 5", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7hearts of raw armor-piercing damage."),

    SOUL_SPLITTER("Soul Splitter Glitch", Tier.MATRIX, 300, 0xE921, "minecraft:glitches/soul_splitter",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Detaches victim's soul from their", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7vulnerable, frozen physical body."),

    CALAMITY("Calamity Glitch", Tier.CALAMITY, 600, 0xE920, "minecraft:glitches/dimensional",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Summons one of 3 massive black", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7holes up to 50 blocks away."),

    ANTI_GLITCH("Anti-Glitch", Tier.CALAMITY, 900, 0xE918, "minecraft:glitches/border",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Launch up, slam down shockwave,", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7and disable all server-wide glitches."),

    CORRUPTED_CLOAK("Corrupted Cloak", Tier.SPECIAL, 0, 0xE905, "minecraft:corrupted_chestplate",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Special wearable chestplate.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Allows instantly mining out of", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7obsidian trap boxes."),

    MACE_OF_MALFUNCTION("Mace of Malfunction", Tier.SPECIAL, 0, 0xE902, "minecraft:item/mace",
            "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Glitch diffuser weapon.", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7Striking disables all glitches", "" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "7across the server for 60s.");

    public enum Tier {
        BASE("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "aBase"),
        MATRIX("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "dMatrix"),
        CALAMITY("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "4Calamity"),
        SPECIAL("" + com.glitchsmp.plugin.util.ColorUtil.SECTION + "6Special");

        private final String displayName;
        Tier(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    private final String displayName;
    private final Tier tier;
    private final int cooldown;
    private final int unicodeIcon;
    private final String itemModel;
    private final String[] description;

    GlitchType(String displayName, Tier tier, int cooldown, int unicodeIcon, String itemModel, String... description) {
        this.displayName = displayName;
        this.tier = tier;
        this.cooldown = cooldown;
        this.unicodeIcon = unicodeIcon;
        this.itemModel = itemModel;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public Tier getTier() { return tier; }
    public int getCooldown() { return cooldown; }


    public String getUnicodeIcon() {
        return com.glitchsmp.plugin.util.ColorUtil.glyph(unicodeIcon);
    }

    public String getItemModel() { return itemModel; }
    public String[] getDescription() { return description; }
}
