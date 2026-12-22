package com.springcell.avengersdoomsday.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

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
                        ? "ANT-MAN  •  SELECTED"
                        : "ANT-MAN  •  SELECT POWER"),
                button -> {
                    PowerSelection.setSelectedPower("ant_man");
                    this.minecraft.player.displayClientMessage(
                            Component.literal("Ant-Man powers selected! Shrink, grow and return to normal."),
                            true
                    );
                    this.minecraft.setScreen(new PowerSelectionScreen());
                }
        ).bounds(centerX - 110, centerY - 12, 220, 30).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("CLOSE"),
                button -> this.onClose()
        ).bounds(centerX - 55, centerY + 30, 110, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        graphics.fill(centerX - 155, centerY - 105, centerX + 155, centerY + 75, 0xE5101915);
        graphics.fill(centerX - 155, centerY - 105, centerX + 155, centerY - 102, 0xFF39B86B);
        graphics.fill(centerX - 155, centerY + 72, centerX + 155, centerY + 75, 0xFF39B86B);

        graphics.drawCenteredString(this.font, "DOOMSDAY", centerX, centerY - 88, 0xFF64E68B);
        graphics.drawCenteredString(this.font, "POWER SELECTION", centerX, centerY - 70, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, "Choose a hero power set", centerX, centerY - 43, 0xFFB9C8BE);

        graphics.drawCenteredString(this.font,
                "Selected: " + (PowerSelection.getSelectedPower().equals("ant_man") ? "Ant-Man" : "None"),
                centerX, centerY + 58, 0xFFFFD36A);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
