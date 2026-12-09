package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class TestSpeakerSupplier implements ImageButton.TooltipSupplier {

    public static final ITextComponent TEST_SPEAKER = new TranslationTextComponent("message.voicechat.test_speaker");

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        Screen screen = Minecraft.getInstance().currentScreen;
        if (screen == null) {
            return;
        }
        screen.renderTooltip(TEST_SPEAKER.getUnformattedComponentText(), mouseX, mouseY);
    }
}
