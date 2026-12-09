package de.maxhenkel.voicechat.gui.group;

import com.google.common.collect.Lists;
import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.GameProfileUtils;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.GroupType;
import de.maxhenkel.voicechat.gui.widgets.IngameListScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ListScreenEntryBase;
import de.maxhenkel.voicechat.voice.common.ClientGroup;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.*;

import java.util.ArrayList;
import java.util.List;

public class JoinGroupEntry extends ListScreenEntryBase {

    protected static final ResourceLocation LOCK = new ResourceLocation(Voicechat.MODID, "textures/icons/lock.png");
    protected static final ITextComponent GROUP_MEMBERS = new TranslationTextComponent("message.voicechat.group_members").setStyle(new Style().setColor(TextFormatting.GRAY));
    protected static final ITextComponent NO_GROUP_MEMBERS = new TranslationTextComponent("message.voicechat.no_group_members").setStyle(new Style().setColor(TextFormatting.GRAY));

    protected static final int SKIN_SIZE = 12;
    protected static final int PADDING = 4;
    protected static final int BG_FILL = VoiceChatScreenBase.color(255, 74, 74, 74);
    protected static final int BG_FILL_SELECTED = VoiceChatScreenBase.color(255, 90, 90, 90);
    protected static final int PLAYER_NAME_COLOR = VoiceChatScreenBase.color(255, 255, 255, 255);

    protected final IngameListScreenBase parent;
    protected final Minecraft minecraft;
    protected final Group group;

    public JoinGroupEntry(IngameListScreenBase parent, Group group) {
        this.parent = parent;
        this.minecraft = Minecraft.getInstance();
        this.group = group;
    }

    @Override
    public void drawEntry(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected, float partialTicks) {
        isSelected = mouseX >= x && mouseX < x + listWidth && mouseY >= y && mouseY < y + slotHeight;
        super.drawEntry(slotIndex, x, y, listWidth, slotHeight, mouseX, mouseY, isSelected, partialTicks);
        if (isSelected) {
            Screen.fill(x, y, x + listWidth, y + slotHeight, BG_FILL_SELECTED);
        } else {
            Screen.fill(x, y, x + listWidth, y + slotHeight, BG_FILL);
        }

        boolean hasPassword = group.group.hasPassword();

        if (hasPassword) {
            GlStateManager.pushMatrix();
            GlStateManager.translated(x + PADDING, y + slotHeight / 2F - 8F, 0F);
            GlStateManager.scaled(16F / 12F, 16F / 12F, 1F);
            GlStateManager.color4f(1F, 1F, 1F, 1F);
            minecraft.getTextureManager().bindTexture(LOCK);
            Screen.blit(0, 0, 0, 0, 12, 12, 16, 16);
            GlStateManager.popMatrix();
        }

        minecraft.fontRenderer.drawString(group.group.getName(), x + PADDING + (hasPassword ? 16 + PADDING : 0), y + slotHeight / 2 - minecraft.fontRenderer.FONT_HEIGHT / 2, PLAYER_NAME_COLOR);

        int textWidth = minecraft.fontRenderer.getStringWidth(group.group.getName()) + (hasPassword ? 16 + PADDING : 0);

        int headsPerRow = (listWidth - (PADDING + textWidth + PADDING + PADDING)) / (SKIN_SIZE + 1);
        int rows = 2;

        for (int i = 0; i < group.members.size(); i++) {
            PlayerState state = group.members.get(i);

            int headXIndex = i / rows;
            int headYIndex = i % rows;

            if (i >= headsPerRow * rows) {
                break;
            }

            int headPosX = x + listWidth - SKIN_SIZE - PADDING - headXIndex * (SKIN_SIZE + 1);
            int headPosY = y + slotHeight / 2 - ((SKIN_SIZE * 2 + 2) / 2) + ((SKIN_SIZE * 2 + 2) / 2) * headYIndex;

            GlStateManager.pushMatrix();
            GlStateManager.color4f(1F, 1F, 1F, 1F);
            minecraft.getTextureManager().bindTexture(GameProfileUtils.getSkin(state.getUuid()));
            GlStateManager.translated(headPosX, headPosY, 0);
            float scale = (float) SKIN_SIZE / 8F;
            GlStateManager.scaled(scale, scale, scale);
            Screen.blit(0, 0, 8, 8, 8, 8, 64, 64);
            GlStateManager.enableBlend();
            Screen.blit(0, 0, 40, 8, 8, 8, 64, 64);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }

        if (!isSelected) {
            return;
        }
        List<String> tooltip = Lists.newArrayList();

        if (group.getGroup().getType().equals(de.maxhenkel.voicechat.api.Group.Type.NORMAL)) {
            tooltip.add(new TranslationTextComponent("message.voicechat.group_title", new StringTextComponent(group.getGroup().getName())).getFormattedText());
        } else {
            tooltip.add(new TranslationTextComponent("message.voicechat.group_type_title", new StringTextComponent(group.getGroup().getName()), GroupType.fromType(group.getGroup().getType()).getTranslation()).getFormattedText());
        }
        if (group.getMembers().isEmpty()) {
            tooltip.add(NO_GROUP_MEMBERS.getFormattedText());
        } else {
            tooltip.add(GROUP_MEMBERS.getFormattedText());
            int maxMembers = 10;
            for (int i = 0; i < group.getMembers().size(); i++) {
                if (i >= maxMembers) {
                    tooltip.add(new TranslationTextComponent("message.voicechat.more_members", group.getMembers().size() - maxMembers).setStyle(new Style().setColor(TextFormatting.GRAY)).getFormattedText());
                    break;
                }
                PlayerState state = group.getMembers().get(i);
                tooltip.add(new StringTextComponent("  " + state.getName()).setStyle(new Style().setColor(TextFormatting.GRAY)).getFormattedText());
            }
        }

        parent.postRender(() -> {
            parent.renderTooltip(tooltip, mouseX, mouseY);
        });
    }

    public Group getGroup() {
        return group;
    }

    public static class Group {
        private final ClientGroup group;
        private final List<PlayerState> members;

        public Group(ClientGroup group) {
            this.group = group;
            this.members = new ArrayList<>();
        }

        public ClientGroup getGroup() {
            return group;
        }

        public List<PlayerState> getMembers() {
            return members;
        }
    }

}
