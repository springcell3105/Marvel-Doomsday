package com.springcell.avengersdoomsday.client;

/**
 * Client-side selection for the first version of the Doomsday power menu.
 * The selected power is currently a menu prototype; server-side abilities
 * will be connected in the next implementation step.
 */
public final class PowerSelection {
    private static String selectedPower = "none";

    private PowerSelection() {}

    public static String getSelectedPower() {
        return selectedPower;
    }

    public static void setSelectedPower(String power) {
        selectedPower = power;
    }
}
