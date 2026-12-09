package de.maxhenkel.voicechat.gui.widgets;

import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;

public abstract class ButtonBase extends Button {

    public ButtonBase(int id, int x, int y, int width, int height, ITextComponent text) {
        super(x, y, width, height, text.getUnformattedComponentText(), b -> ((ButtonBase) b).onPress());
    }

    public ButtonBase(int id, int x, int y, int width, int height, String text) {
        super(x, y, width, height, text, b -> ((ButtonBase) b).onPress());
    }

    public abstract void onPress();

    public void renderTooltips(int mouseX, int mouseY, float delta) {
    }
}
