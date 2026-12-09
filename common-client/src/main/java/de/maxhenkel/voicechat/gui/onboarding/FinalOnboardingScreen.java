package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.VoiceChatScreen;
import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.voice.client.KeyEvents;
import de.maxhenkel.voicechat.voice.client.MicrophoneActivationType;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.*;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.io.IOException;

public class FinalOnboardingScreen extends OnboardingScreenBase {

    private static final ITextComponent TITLE = new TranslationTextComponent("message.voicechat.onboarding.final").setStyle(new Style().setBold(true));
    private static final ITextComponent FINISH_SETUP = new TranslationTextComponent("message.voicechat.onboarding.final.finish_setup");

    protected ITextComponent description;

    public FinalOnboardingScreen(@Nullable Screen previous) {
        super(TITLE, previous);
        description = new StringTextComponent("");
    }

    @Override
    public void initGui() {
        super.initGui();

        ITextComponent text = new TranslationTextComponent("message.voicechat.onboarding.final.description.success",
                new StringTextComponent(KeyEvents.KEY_VOICE_CHAT.getLocalizedName()).setStyle(new Style().setBold(true).setUnderlined(true))
        ).appendText("\n\n");

        if (VoicechatClient.CLIENT_CONFIG.microphoneActivationType.get().equals(MicrophoneActivationType.PTT)) {
            text = text.appendSibling(new TranslationTextComponent("message.voicechat.onboarding.final.description.ptt",
                    new StringTextComponent(KeyEvents.KEY_PTT.getLocalizedName()).setStyle(new Style().setBold(true).setUnderlined(true))
            ).setStyle(new Style().setBold(true))).appendText("\n\n");
        } else {
            text = text.appendSibling(new TranslationTextComponent("message.voicechat.onboarding.final.description.voice",
                    new StringTextComponent(KeyEvents.KEY_MUTE.getLocalizedName()).setStyle(new Style().setBold(true).setUnderlined(true))
            ).setStyle(new Style().setBold(true))).appendText("\n\n");
        }

        description = text.appendSibling(new TranslationTextComponent("message.voicechat.onboarding.final.description.configuration"));

        addBackOrCancelButton(0);
        addPositiveButton(1, FINISH_SETUP, button -> OnboardingManager.finishOnboarding());
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderTitle(TITLE);
        renderMultilineText(description);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            OnboardingManager.finishOnboarding();
            return;
        }
        if (keyCode == ClientCompatibilityManager.INSTANCE.getBoundKeyOf(KeyEvents.KEY_VOICE_CHAT).getKeyCode()) {
            OnboardingManager.finishOnboarding();
            mc.displayGuiScreen(new VoiceChatScreen());
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

}
