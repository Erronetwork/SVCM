package de.maxhenkel.voicechat.gui.widgets;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.util.math.MathHelper;

public abstract class Slider extends ButtonBase {

    protected double value;
    private boolean dragging;

    public Slider(int buttonId, int x, int y, int width, int height, double value) {
        super(buttonId, x, y, width, height, "");
        this.value = value;
    }

    @Override
    public void onPress() {
    }

    protected int getHoverState(boolean mouseOver) {
        return 0;
    }

    protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        if (dragging) {
            updateSliderValue(mouseX, mouseY);
        }
        renderSlider(mc);
    }

    protected void renderSlider(Minecraft mc) {
        mc.getTextureManager().bindTexture(WIDGETS_LOCATION);
        GlStateManager.color4f(1F, 1F, 1F, 1F);
        blit(x + (int) (value * (float) (width - 8)), y, 0, 66, 4, 20);
        blit(x + (int) (value * (float) (width - 8)) + 4, y, 196, 66, 4, 20);
    }

    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (active && visible && clicked(mouseX, mouseY)) {
            updateSliderValue(mouseX, mouseY);
            this.dragging = true;
            return true;
        }
        return false;
    }

    private void updateSliderValue(int mouseX, int mouseY) {
        value = MathHelper.clamp((double) (mouseX - (x + 4)) / (double) (width - 8), 0D, 1D);
        updateMessage();
    }

    public void mouseReleased(int mouseX, int mouseY) {
        this.dragging = false;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        return mousePressed(Minecraft.getInstance(), (int) mx, (int) my);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        mouseDragged(Minecraft.getInstance(), (int) mx, (int) my);
        return dragging;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int b) {
        mouseReleased((int) mx, (int) my);
        return true;
    }

    @Override
    public void renderButton(int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        // Dark slider track (same as the vanilla slider background)
        mc.getTextureManager().bindTexture(WIDGETS_LOCATION);
        GlStateManager.color4f(1F, 1F, 1F, 1F);
        blit(x, y, 0, 46, width / 2, height);
        blit(x + width / 2, y, 200 - width / 2, 46, width / 2, height);
        // Per frame hook: updates the value while dragging and renders the slider handle
        mouseDragged(mc, mouseX, mouseY);
        drawCenteredString(mc.fontRenderer, getMessage(), x + width / 2, y + (height - 8) / 2, active ? 0xFFFFFF : 0xA0A0A0);
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY, float delta) {
        renderButton(mouseX, mouseY, delta);
    }

    protected abstract void updateMessage();
}
