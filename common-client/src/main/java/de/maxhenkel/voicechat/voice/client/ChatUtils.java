package de.maxhenkel.voicechat.voice.client;

import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.text.*;
import net.minecraft.util.text.event.HoverEvent;

import javax.annotation.Nullable;

public class ChatUtils {

    public static void sendModErrorMessage(String translationKey, @Nullable String errorMessage) {
        ITextComponent error = createModMessage(new TranslationTextComponent(translationKey).setStyle(new Style().setColor(TextFormatting.RED)));
        if (errorMessage != null) {
            error.setStyle(error.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new StringTextComponent(errorMessage).setStyle(new Style().setColor(TextFormatting.RED)))));
        }
        sendPlayerMessage(error);
    }

    public static void sendModErrorMessage(String translationKey, @Nullable Exception e) {
        sendModErrorMessage(translationKey, e == null ? null : e.getMessage());
    }

    public static void sendModErrorMessage(String translationKey) {
        sendModErrorMessage(translationKey, (String) null);
    }

    public static void sendModMessage(ITextComponent message) {
        sendPlayerMessage(createModMessage(message));
    }

    public static ITextComponent createModMessage(ITextComponent message) {
        StringTextComponent result = new StringTextComponent("");
        result.appendSibling(TextComponentUtils.wrapInSquareBrackets(new StringTextComponent(CommonCompatibilityManager.INSTANCE.getModName()).setStyle(new Style().setColor(TextFormatting.GREEN))));
        result.appendText(" ");
        result.appendSibling(message);
        return result;
    }

    /**
     * Must not be called from the main thread. This will ensure its on the main thread
     */
    public static void sendPlayerMessage(ITextComponent component) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            ClientPlayerEntity player = mc.player;
            if (player == null) {
                return;
            }
            player.sendMessage(component);
        });
    }
}
