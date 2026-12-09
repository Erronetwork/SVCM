package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;

import java.io.IOException;

/**
 * Shared wrapper for 1.14.4 screens that render and forward input to a
 * custom scrollable list alongside the screen's own buttons.
 */
public abstract class IngameListScreenBase extends VoiceChatScreenBase {

    private Runnable postRender;
    private ListScreenListBase<?> list;

    public IngameListScreenBase(ITextComponent title, int xSize, int ySize) {
        super(title, xSize, ySize);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (list != null) {
            list.handleMouseInput();
        }
    }

    @Override
    protected void actionPerformed(Button button) throws IOException {
        super.actionPerformed(button);
        if (list != null) {
            list.actionPerformed(button);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float delta) {
        super.drawScreen(mouseX, mouseY, delta);
        if (list != null) {
            list.drawScreen(mouseX, mouseY, delta);
        }
        if (postRender != null) {
            postRender.run();
            postRender = null;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (list != null) {
            list.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        super.mouseReleased(mouseX, mouseY, mouseButton);
        if (list != null) {
            list.mouseReleased(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    public void onResize(Minecraft minecraft, int width, int height) {
        super.onResize(minecraft, width, height);
    }

    public void setList(ListScreenListBase<?> list) {
        this.list = list;
    }

    public void removeList() {
        this.list = null;
    }

    public void postRender(Runnable postRender) {
        this.postRender = postRender;
    }
}
