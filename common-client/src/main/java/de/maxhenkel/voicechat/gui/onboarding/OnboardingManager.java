package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.voice.client.ChatUtils;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.KeyEvents;
import de.maxhenkel.voicechat.voice.client.MicrophoneActivationType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

import javax.annotation.Nullable;

public class OnboardingManager {

    private static final Minecraft MC = Minecraft.getInstance();

    public static boolean isOnboarding() {
        return !VoicechatClient.CLIENT_CONFIG.onboardingFinished.get();
    }

    public static void startOnboarding(@Nullable Screen parent) {
        MC.displayGuiScreen(getOnboardingScreen(parent));
    }

    public static Screen getOnboardingScreen(@Nullable Screen parent) {
        return new IntroductionOnboardingScreen(parent);
    }

    public static void finishOnboarding() {
        boolean voiceActivation = VoicechatClient.CLIENT_CONFIG.microphoneActivationType.get().equals(MicrophoneActivationType.VOICE);
        VoicechatClient.CLIENT_CONFIG.muted.set(voiceActivation).save();
        VoicechatClient.CLIENT_CONFIG.disabled.set(false).save();
        VoicechatClient.CLIENT_CONFIG.onboardingFinished.set(true).save();
        ClientManager.getPlayerStateManager().onFinishOnboarding();
        MC.displayGuiScreen(null);
    }

    public static void onJoinWorld() {
        if (!isOnboarding()) {
            return;
        }
        ChatUtils.sendModMessage(new TranslationTextComponent("message.voicechat.set_up",
                new StringTextComponent(KeyEvents.KEY_VOICE_CHAT.getLocalizedName()).setStyle(new Style().setBold(true).setUnderlined(true))
        ));
    }
}
