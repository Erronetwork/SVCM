package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.ArrayList;
import java.util.List;

public class MuteTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final TranslationTextComponent MUTE_UNMUTED = new TranslationTextComponent("message.voicechat.mute.disabled");
    public static final TranslationTextComponent MUTE_MUTED = new TranslationTextComponent("message.voicechat.mute.enabled");
    public static final TranslationTextComponent MUTE_FORCED = new TranslationTextComponent("message.voicechat.mute.forced");

    private Screen screen;
    private ClientPlayerStateManager stateManager;

    public MuteTooltipSupplier(Screen screen, ClientPlayerStateManager stateManager) {
        this.screen = screen;
        this.stateManager = stateManager;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();

        if (stateManager.isForceMuted()) {
            tooltip.add(MUTE_FORCED.getUnformattedComponentText());
        } else if (stateManager.isMuted()) {
            tooltip.add(MUTE_MUTED.getUnformattedComponentText());
        } else {
            tooltip.add(MUTE_UNMUTED.getUnformattedComponentText());
        }

        screen.renderTooltip(tooltip, mouseX, mouseY);
    }

}
