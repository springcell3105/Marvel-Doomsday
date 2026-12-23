package com.springcell.avengersdoomsday.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.springcell.avengersdoomsday.network.AbilityPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public final class PowerSelectionScreen extends Screen {
    public PowerSelectionScreen() {
        super(Component.literal("Doomsday - Power Selection"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addRenderableWidget(Button.builder(
                Component.literal(PowerSelection.getSelectedPower().equals("ant_man")
                        ? "ANT-MAN - SELECTED" : "ANT-MAN - SELECT POWER"),
                button -> {
                    PowerSelection.setSelectedPower("ant_man");
                    ClientPacketDistributor.sendToServer(new AbilityPayload(0));
                    this.rebuildWidgets();
                }
        ).bounds(centerX - 100, centerY - 30, 200, 28).build());

        this.addRenderableWidget(Button.builder(
                Component.literal(PowerSelection.getSelectedPower().equals("spider_man")
                        ? "SPIDER-MAN - SELECTED" : "SPIDER-MAN - SELECT POWER"),
                button -> {
                    PowerSelection.setSelectedPower("spider_man");
                    ClientPacketDistributor.sendToServer(new AbilityPayload(10));
                    this.rebuildWidgets();
                }
        ).bounds(centerX - 100, centerY + 5, 200, 28).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("CLOSE"),
                button -> this.onClose()
        ).bounds(centerX - 50, centerY + 42, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xC9000000);
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        graphics.fill(centerX - 140, centerY - 90, centerX + 140, centerY + 85, 0xFF101915);
        graphics.fill(centerX - 140, centerY - 90, centerX + 140, centerY - 87, 0xFF39B86B);
        graphics.drawCenteredString(this.font, "DOOMSDAY", centerX, centerY - 70, 0xFF64E68B);
        graphics.drawCenteredString(this.font, "POWER SELECTION", centerX, centerY - 52, 0xFFFFFFFF);
        String selected = "ant_man".equals(PowerSelection.getSelectedPower()) ? "Ant-Man"
                : "spider_man".equals(PowerSelection.getSelectedPower()) ? "Spider-Man" : "None";
        graphics.drawCenteredString(this.font, "Selected: " + selected,
                centerX, centerY + 65, 0xFFFFD36A);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
