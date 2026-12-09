package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.RNNoiseManager;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class DenoiserButton extends BooleanConfigButton {

    private static final ITextComponent ENABLED = new TranslationTextComponent("message.voicechat.denoiser.on");
    private static final ITextComponent DISABLED = new TranslationTextComponent("message.voicechat.denoiser.off");

    public DenoiserButton(int id, int x, int y, int width, int height) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.denoiser, active -> {
            return new TranslationTextComponent("message.voicechat.denoiser", active ? ENABLED : DISABLED);
        });
        if (!RNNoiseManager.canUseDenoiser()) {
            active = false;
            setMessage(component.apply(false).getFormattedText());
        }
    }

}
