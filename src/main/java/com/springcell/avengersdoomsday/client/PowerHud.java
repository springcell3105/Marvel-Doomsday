package com.springcell.avengersdoomsday.client;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID, value = Dist.CLIENT)
public final class PowerHud {
    private PowerHud() {}

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null) return;
        String selected = PowerSelection.getSelectedPower();
        if ("none".equals(selected)) return;

        GuiGraphics g = event.getGuiGraphics();
        int x = 8;
        int y = 8;
        int width = 176;
        int height = "ant_man".equals(selected) ? 82 : 48;
        g.fill(x, y, x + width, y + height, 0xB8101915);
        g.fill(x, y, x + 3, y + height, 0xFF39B86B);

        g.drawString(mc.font, "DOOMSDAY", x + 10, y + 7, 0xFF64E68B, false);
        if ("ant_man".equals(selected)) {
            g.drawString(mc.font, "ANT-MAN", x + 10, y + 22, 0xFFFFFFFF, false);
            g.drawString(mc.font, "R - Shrink (60s)", x + 10, y + 36, 0xFFE6E6E6, false);
            g.drawString(mc.font, "F - Giant (30s)", x + 10, y + 49, 0xFFE6E6E6, false);
            g.drawString(mc.font, "G - Normal | Cooldown: 35s", x + 10, y + 62, 0xFFFFD36A, false);
        } else {
            g.drawString(mc.font, "POWER SET: " + selected, x + 10, y + 24, 0xFFFFFFFF, false);
        }
    }
}
