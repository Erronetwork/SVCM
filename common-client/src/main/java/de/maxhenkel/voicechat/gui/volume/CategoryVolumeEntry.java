package de.maxhenkel.voicechat.gui.volume;

import com.mojang.blaze3d.platform.GlStateManager;
import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.plugins.impl.VolumeCategoryImpl;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import de.maxhenkel.voicechat.voice.common.AudioUtils;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.List;

public class CategoryVolumeEntry extends VolumeEntry {
    protected static final ResourceLocation OTHER_VOLUME_ICON_PATH = new ResourceLocation(Voicechat.MODID, "textures/icons/other_volume.png");
    protected final VolumeCategoryImpl category;
    protected final ResourceLocation texture;
    protected final List<VolumeCategoryImpl> children;
    protected final boolean showDescription;

    public CategoryVolumeEntry(VolumeCategoryImpl category, AdjustVolumesScreen screen) {
        this(category, Collections.emptyList(), screen, false, true);
    }

    public CategoryVolumeEntry(VolumeCategoryImpl category, List<VolumeCategoryImpl> children, AdjustVolumesScreen screen, boolean indented, boolean showDescription) {
        super(screen, new AdjustCategoryVolumeEntry(category.getId()));
        this.category = category;
        this.children = children;
        this.indented = indented;
        this.showDescription = showDescription;
        this.texture = ClientManager.getCategoryManager().getTexture(category.getId(), OTHER_VOLUME_ICON_PATH);
    }

    public VolumeCategoryImpl getCategory() { return category; }

    @Override
    public void renderElement(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected, float partialTicks, int skinX, int skinY, int textX, int textY) {
        GlStateManager.color4f(1F, 1F, 1F, 1F);
        minecraft.getTextureManager().bindTexture(texture);
        AbstractGui.blit(skinX, skinY, 16, 16, 16, 16, SKIN_SIZE, SKIN_SIZE, 16, 16);
        minecraft.fontRenderer.drawString(category.getDisplayName().getFormattedText(), textX, textY, PLAYER_NAME_COLOR);
        if (isSelected && showDescription && category.getDescription() != null) {
            screen.postRender(() -> screen.renderTooltip(category.getDisplayDescription().getFormattedText(), mouseX, mouseY));
        }
    }

    protected static class AdjustCategoryVolumeEntry implements AdjustVolumeSlider.AdjustVolumeEntry {
        private final String category;
        public AdjustCategoryVolumeEntry(String category) { this.category = category; }
        @Override public void save(double value) { VoicechatClient.CATEGORY_VOLUME_CONFIG.setVolume(category, value); VoicechatClient.CATEGORY_VOLUME_CONFIG.save(); }
        @Override public double get() { return VoicechatClient.CATEGORY_VOLUME_CONFIG.getVolume(category); }
        @Override public double getAudioLevel() {
            ClientVoicechat client = ClientManager.getClient();
            return client == null ? AudioUtils.LOWEST_DB : client.getTalkCache().getCategoryAudioLevel(category);
        }
    }
}
