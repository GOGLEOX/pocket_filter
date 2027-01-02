package com.pocketfilter.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class PickupFilterInventoryButton extends Button {
    private static final ItemStack ICON = new ItemStack(Items.PAPER);

    private final InventoryScreen screen;
    private boolean rightClick;
    private boolean tooltipReady;
    private boolean shownSupported;
    private boolean shownPaused;

    PickupFilterInventoryButton(Builder builder, InventoryScreen screen) {
        super(builder);
        this.screen = screen;
        followInventory();
        updateTooltip();
    }

    @Override
    protected boolean isValidClickButton(int button) {
        return button == InputConstants.MOUSE_BUTTON_LEFT
                || button == InputConstants.MOUSE_BUTTON_RIGHT && ClientPauseState.isSupported();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.rightClick = button == InputConstants.MOUSE_BUTTON_RIGHT;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.rightClick) {
            ClientPauseState.requestToggle();
        } else {
            super.onClick(mouseX, mouseY);
        }
    }

    private void updateTooltip() {
        boolean supported = ClientPauseState.isSupported();
        boolean paused = ClientPauseState.isPaused();
        if (this.tooltipReady && supported == this.shownSupported && paused == this.shownPaused) {
            return;
        }

        this.tooltipReady = true;
        this.shownSupported = supported;
        this.shownPaused = paused;
        MutableComponent tooltip = Component.translatable("button.pocketfilter.open.tooltip");
        if (supported) {
            tooltip.append("\n").append(Component.translatable(paused
                    ? "button.pocketfilter.open.tooltip.turn_on"
                    : "button.pocketfilter.open.tooltip.turn_off").withStyle(ChatFormatting.GRAY));
        }

        this.setTooltip(Tooltip.create(tooltip));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        followInventory();
        updateTooltip();
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    // The recipe book moves the inventory sideways without rebuilding the screen.
    private void followInventory() {
        this.setPosition(this.screen.getGuiLeft() + 154, this.screen.getGuiTop() + 61);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int background = this.isHoveredOrFocused() ? 0xFFE8E8E8 : 0xFFC6C6C6;
        graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, 0xFF555555);
        graphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, background);
        graphics.renderItem(ICON, this.getX() + 1, this.getY() + 1);
        if (ClientPauseState.isPaused()) {
            drawCross(graphics);
        }
    }

    private void drawCross(GuiGraphics graphics) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        for (int step = 0; step < 12; step++) {
            int y = this.getY() + 3 + step;
            graphics.fill(this.getX() + 3 + step, y, this.getX() + 5 + step, y + 1, 0xFFC02020);
            graphics.fill(this.getX() + 14 - step, y, this.getX() + 16 - step, y + 1, 0xFFC02020);
        }

        graphics.pose().popPose();
    }
}
