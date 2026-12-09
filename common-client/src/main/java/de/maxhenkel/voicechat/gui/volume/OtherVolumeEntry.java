package de.maxhenkel.voicechat.gui.volume;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.config.CategoryVolumeConfig;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class OtherVolumeEntry extends VolumeEntry {

    protected static final ITextComponent OTHER_VOLUME = new TranslationTextComponent("message.voicechat.other_volume");
    protected static final ITextComponent OTHER_VOLUME_DESCRIPTION = new TranslationTextComponent("message.voicechat.other_volume.description");
    protected static final ResourceLocation OTHER_VOLUME_ICON = new ResourceLocation(Voicechat.MODID, "textures/icons/other_volume.png");

    public OtherVolumeEntry(AdjustVolumesScreen screen) {
        super(screen, new CategoryVolumeEntry.AdjustCategoryVolumeEntry(CategoryVolumeConfig.OTHER_CATEGORY), false, true);
    }

    @Override
    public void renderElement(int index, int left, int top, int width, int height, int mouseX, int mouseY, boolean hovered, float delta, int skinX, int skinY, int textX, int textY) {
        minecraft.getTextureManager().bindTexture(OTHER_VOLUME_ICON);
        AbstractGui.blit(skinX, skinY, SKIN_SIZE, SKIN_SIZE, 16, 16, 16, 16, 16, 16);
        minecraft.fontRenderer.drawString(OTHER_VOLUME.getFormattedText(), textX, textY, PLAYER_NAME_COLOR);
        if (hovered) {
            screen.postRender(() -> {
                screen.renderTooltip(OTHER_VOLUME_DESCRIPTION.getFormattedText(), mouseX, mouseY);
            });
        }
    }

}
