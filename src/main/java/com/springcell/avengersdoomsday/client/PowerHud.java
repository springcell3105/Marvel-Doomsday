package com.springcell.avengersdoomsday.client;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID, value = Dist.CLIENT)
public final class PowerHud {
    private static int cooldownTicks = 0;
    private static int webShotCooldown = 0;
    private static int webSwingCooldown = 0;
    private static int spiderSenseCooldown = 0;

    private PowerHud() {}

    public static void startCooldown() { cooldownTicks = 700; }
    public static void clearCooldown() { cooldownTicks = 0; }
    public static boolean isCooldownReady() { return cooldownTicks <= 0; }

    public static boolean isSpiderCooldownReady(int action) {
        return switch (action) {
            case 11 -> webShotCooldown <= 0;
            case 12 -> webSwingCooldown <= 0;
            case 13 -> spiderSenseCooldown <= 0;
            default -> false;
        };
    }

    public static void startSpiderCooldown(int action) {
        switch (action) {
            case 11 -> webShotCooldown = 60;
            case 12 -> webSwingCooldown = 100;
            case 13 -> spiderSenseCooldown = 200;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (cooldownTicks > 0) cooldownTicks--;
        if (webShotCooldown > 0) webShotCooldown--;
        if (webSwingCooldown > 0) webSwingCooldown--;
        if (spiderSenseCooldown > 0) spiderSenseCooldown--;
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null) return;
        String selected = PowerSelection.getSelectedPower();
        if ("none".equals(selected)) return;

        GuiGraphics g = event.getGuiGraphics();
        int x = 8;
        int y = 8;
        int width = 190;
        int height = "ant_man".equals(selected) ? 82 : 82;
        g.fill(x, y, x + width, y + height, 0xB8101915);
        g.fill(x, y, x + 3, y + height, 0xFF39B86B);
        g.drawString(mc.font, "DOOMSDAY", x + 10, y + 7, 0xFF64E68B, false);

        if ("ant_man".equals(selected)) {
            g.drawString(mc.font, "ANT-MAN", x + 10, y + 22, 0xFFFFFFFF, false);
            g.drawString(mc.font, "R - Shrink (60s)", x + 10, y + 36, 0xFFE6E6E6, false);
            g.drawString(mc.font, "F - Giant (30s)", x + 10, y + 49, 0xFFE6E6E6, false);
            int seconds = (cooldownTicks + 19) / 20;
            String cooldown = seconds > 0 ? "Cooldown: " + seconds + "s" : "Cooldown: Ready";
            g.drawString(mc.font, "G - Normal | " + cooldown, x + 10, y + 62, 0xFFFFD36A, false);
        } else if ("spider_man".equals(selected)) {
            g.drawString(mc.font, "SPIDER-MAN", x + 10, y + 22, 0xFFFFFFFF, false);
            g.drawString(mc.font, "R - Web Shot", x + 10, y + 36, 0xFFE6E6E6, false);
            g.drawString(mc.font, "F - Web Swing", x + 10, y + 49, 0xFFE6E6E6, false);
            g.drawString(mc.font, "G - Spider-Sense", x + 10, y + 62, 0xFFFFD36A, false);
        } else {
            g.drawString(mc.font, "POWER SET: " + selected, x + 10, y + 24, 0xFFFFFFFF, false);
        }
    }
}
