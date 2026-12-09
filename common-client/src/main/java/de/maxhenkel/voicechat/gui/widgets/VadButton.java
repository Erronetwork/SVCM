package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.RNNoiseManager;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class VadButton extends BooleanConfigButton {

    private static final ITextComponent AUTO = new TranslationTextComponent("message.voicechat.voice_activation_detection.auto");
    private static final ITextComponent MANUAL = new TranslationTextComponent("message.voicechat.voice_activation_detection.manual");

    public VadButton(int id, int x, int y, int width, int height) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.vad, e -> {
            return new TranslationTextComponent("message.voicechat.voice_activation_detection", e ? AUTO : MANUAL);
        });
        if (!RNNoiseManager.canUseDenoiser()) {
            active = false;
            setMessage(component.apply(false).getFormattedText());
        }
    }

}
