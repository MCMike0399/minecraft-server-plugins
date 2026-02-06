package com.example.pizzaspleef;

/**
 * Enum representing the different topping types and their effects.
 */
public enum ToppingEffect {
    /**
     * Olive (Obsidian) - Gives blindness to all other players
     */
    OLIVE("Olive", "OBSIDIAN", "BLINDNESS", true),

    /**
     * Pepperoni (Redstone Block) - Gives speed to the miner
     */
    PEPPERONI("Pepperoni", "REDSTONE_BLOCK", "SPEED", false),

    /**
     * Pepper (Lime Wool) - Gives jump boost to the miner
     */
    PEPPER("Pepper", "LIME_WOOL", "JUMP", false),

    /**
     * Onion (White Glass) - Gives invisibility to the miner
     */
    ONION("Onion", "WHITE_STAINED_GLASS", "INVISIBILITY", false),

    /**
     * Sausage (Oak Planks) - Gives creeper spawn eggs
     */
    SAUSAGE("Sausage", "OAK_PLANKS", "ITEM", false),

    /**
     * Mushroom (Soul Sand) - Gives slowness splash potions
     */
    MUSHROOM("Mushroom", "SOUL_SAND", "ITEM", false);

    private final String displayName;
    private final String material;
    private final String effectType;
    private final boolean affectsOthers;

    ToppingEffect(String displayName, String material, String effectType, boolean affectsOthers) {
        this.displayName = displayName;
        this.material = material;
        this.effectType = effectType;
        this.affectsOthers = affectsOthers;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getMaterial() {
        return material;
    }

    public String getEffectType() {
        return effectType;
    }

    public boolean affectsOthers() {
        return affectsOthers;
    }

    /**
     * Get a ToppingEffect by its material name.
     */
    public static ToppingEffect fromMaterial(String materialName) {
        for (ToppingEffect effect : values()) {
            if (effect.getMaterial().equalsIgnoreCase(materialName)) {
                return effect;
            }
        }
        return null;
    }
}
