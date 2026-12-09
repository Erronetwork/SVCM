package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.gui.ScreenBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public abstract class ListScreenListBase<T extends ListScreenEntryBase> {

    private final List<T> entries;
    protected final Minecraft mc;
    protected int width;
    protected int height;
    protected int top;
    protected int bottom;
    protected int left;
    protected int right;
    protected int slotHeight;
    protected float amountScrolled;

    public ListScreenListBase(int width, int height, int top, int size) {
        this.mc = Minecraft.getInstance();
        this.width = width;
        this.height = height;
        this.top = top;
        this.bottom = top + height;
        this.left = 0;
        this.right = width;
        this.slotHeight = size;
        entries = new ArrayList<>();
    }

    public List<T> children() {
        return entries;
    }

    public void replaceEntries(Collection<T> e) {
        entries.clear();
        entries.addAll(e);
    }

    public void clearEntries() {
        entries.clear();
    }

    public T getEntry(int index) {
        return entries.get(index);
    }

    public void removeEntry(T entry) {
        entries.remove(entry);
    }

    public void addEntry(T entry) {
        entries.add(entry);
    }

    public T getListEntry(int index) {
        return entries.get(index);
    }

    protected int getSize() {
        return entries.size();
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public void updateSize(int width, int height, int y, int x) {
        this.width = width;
        this.height = height;
        this.top = y;
        this.bottom = y + height;
        this.left = x;
        this.right = x + width;
    }

    /**
     * Restricts the list to a horizontal area (for example the inside of a dialog)
     */
    public void setHorizontalBounds(int left, int width) {
        this.left = left;
        this.width = width;
        this.right = left + width;
    }

    protected int getContentHeight() {
        return Math.max(getSize() * slotHeight, 1);
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int y = top - (int) amountScrolled;
        for (int i = 0; i < getSize(); i++) {
            int ey = y + i * slotHeight;
            if (ey + slotHeight < top || ey > bottom) {
                continue;
            }
            getEntry(i).updatePosition(i, left, ey, partialTicks);
            getEntry(i).drawEntry(i, left, ey, right - left, slotHeight, mouseX, mouseY, false, partialTicks);
        }
    }

    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        int y = top - (int) amountScrolled;
        for (int i = 0; i < getSize(); i++) {
            int ey = y + i * slotHeight;
            if (getEntry(i).mousePressed(i, mouseX, mouseY, button, mouseX - left, mouseY - ey)) {
                return true;
            }
        }
        return false;
    }

    public void mouseReleased(int mouseX, int mouseY, int button) {
        int y = top - (int) amountScrolled;
        for (int i = 0; i < getSize(); i++) {
            int ey = y + i * slotHeight;
            getEntry(i).mouseReleased(i, mouseX, mouseY, button, mouseX - left, mouseY - ey);
        }
    }

    public void handleMouseInput() {
        double d = ScreenBase.mouseScrollDelta;
        if (d != 0) {
            amountScrolled -= d * slotHeight / 2;
            int max = Math.max(0, getContentHeight() - height);
            amountScrolled = Math.max(0, Math.min(amountScrolled, max));
        }
    }

    public void actionPerformed(Button button) {
    }
}
