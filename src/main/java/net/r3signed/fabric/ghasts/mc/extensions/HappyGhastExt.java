package net.r3signed.fabric.ghasts.mc.extensions;

public interface HappyGhastExt {
    /**
     * Cycles to the next speed tier.
     */
    void cycleSpeed();

    /**
     * Remove the current speed modifier from the Happy Ghast.
     */
    void removeSpeed();

    /**
     * Feed a cake to the Happy Ghast.
     *
     * @return True if the cake can be fed, otherwise false
     */
    boolean feedCake();

    /**
     * @return The amount of cakes fed to the Happy Ghast.
     */
    int getCakesFed();

    /**
     * @return The current flying speed tier of the Happy Ghast.
     */
    int getSpeedTier();

    /**
     * @return The current speed multiplier of the Happy Ghast.
     */
    float getSpeedMultiplier();
}
