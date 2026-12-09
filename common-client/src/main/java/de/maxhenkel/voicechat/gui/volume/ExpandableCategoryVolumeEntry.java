package de.maxhenkel.voicechat.gui.volume;

import de.maxhenkel.voicechat.plugins.impl.VolumeCategoryImpl;
import net.minecraft.client.gui.AbstractGui;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ExpandableCategoryVolumeEntry extends CategoryVolumeEntry {

    protected static final int ARROW_SIZE = 8;
    protected static final int ARROW_SPACING = 4;

    protected final boolean expanded;
    protected final Runnable onToggle;

    public ExpandableCategoryVolumeEntry(VolumeCategoryImpl category, List<VolumeCategoryImpl> children, AdjustVolumesScreen screen, boolean expanded, Runnable onToggle) {
        super(category, children, screen, false, true);
        this.expanded = expanded;
        this.onToggle = onToggle;
    }

    @Override
    public void renderElement(int index, int left, int top, int width, int height, int mouseX, int mouseY, boolean hovered, float delta, int skinX, int skinY, int textX, int textY) {
        super.renderElement(index, left, top, width, height, mouseX, mouseY, hovered, delta, skinX, skinY, textX, textY);
        boolean highlighted = hovered && !volumeSlider.isMouseOver(mouseX, mouseY);
        int u = 236 + (highlighted ? ARROW_SIZE : 0);
        int v = 12 + (expanded ? ARROW_SIZE : 0);
        minecraft.getTextureManager().bindTexture(AdjustVolumesScreen.TEXTURE);
        AbstractGui.blit(left + ARROW_SPACING, top + (height - ARROW_SIZE) / 2, u, v, ARROW_SIZE, ARROW_SIZE, 256, 256);
    }

    @Override
    public boolean mousePressed(int slotIndex, int mouseX, int mouseY, int button, int relativeX, int relativeY) {
        if (super.mousePressed(slotIndex, mouseX, mouseY, button, relativeX, relativeY)) {
            return true;
        }
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || relativeX > ARROW_SPACING + ARROW_SIZE) {
            return false;
        }
        onToggle.run();
        return true;
    }

}
