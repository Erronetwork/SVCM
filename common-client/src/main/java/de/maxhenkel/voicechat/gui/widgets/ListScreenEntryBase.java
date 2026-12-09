package de.maxhenkel.voicechat.gui.widgets;

import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;

import java.util.List;

public abstract class ListScreenEntryBase {

    protected final Minecraft mc;
    protected Minecraft minecraft;
    protected final List<Button> children;
    protected boolean selected;

    public ListScreenEntryBase() {
        this.children = Lists.newArrayList();
        mc = Minecraft.getInstance();
        minecraft = mc;
    }

    public List<? extends Button> children() {
        return children;
    }

    public void updatePosition(int slotIndex, int x, int y, float partialTicks) {
    }

    public void drawEntry(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected, float partialTicks) {
        selected = isSelected;
    }

    public boolean mousePressed(int slotIndex, int mouseX, int mouseY, int mouseEvent, int relativeX, int relativeY) {
        for (Button button : children) {
            if (button.mouseClicked(mouseX, mouseY, mouseEvent)) {
                return true;
            }
        }
        return false;
    }

    public void mouseReleased(int slotIndex, int x, int y, int mouseEvent, int relativeX, int relativeY) {
        for (Button button : children) {
            button.mouseReleased(x, y, mouseEvent);
        }
    }

    public boolean isSelected() {
        return selected;
    }
}
