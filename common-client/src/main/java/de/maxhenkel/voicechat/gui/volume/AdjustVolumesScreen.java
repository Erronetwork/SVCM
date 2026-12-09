package de.maxhenkel.voicechat.gui.volume;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.widgets.IngameListScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.Locale;

public class AdjustVolumesScreen extends IngameListScreenBase {

    protected static final ResourceLocation TEXTURE = new ResourceLocation(Voicechat.MODID, "textures/gui/gui_volumes.png");
    protected static final ITextComponent TITLE = new TranslationTextComponent("gui.voicechat.adjust_volume.title");
    protected static final ITextComponent SEARCH_HINT = new TranslationTextComponent("message.voicechat.search_hint").setStyle(new Style().setColor(TextFormatting.GRAY).setItalic(true));
    protected static final ITextComponent EMPTY_SEARCH = new TranslationTextComponent("message.voicechat.search_empty").setStyle(new Style().setColor(TextFormatting.GRAY));
    protected static final ITextComponent NO_PLAYERS = new TranslationTextComponent("message.voicechat.no_players").setStyle(new Style().setColor(TextFormatting.GRAY));
    protected static final ITextComponent PLAYERS_TAB = new TranslationTextComponent("message.voicechat.volume_tab.players");
    protected static final ITextComponent OTHER_TAB = new TranslationTextComponent("message.voicechat.volume_tab.other");

    protected static final int HEADER_SIZE = 16;
    protected static final int FOOTER_SIZE = 8;
    protected static final int SEARCH_HEIGHT = 16;
    protected static final int UNIT_SIZE = 18;
    protected static final int CELL_HEIGHT = 36;
    protected static final int TAB_HEIGHT = 20;
    protected static final int TAB_SPACING = 2;

    protected AdjustVolumeList volumeList;
    protected TextFieldWidget searchBox;
    protected ButtonBase playersTab;
    protected ButtonBase otherTab;
    protected String lastSearch;
    protected int units;

    public AdjustVolumesScreen() {
        super(TITLE, 236, 0);
        this.lastSearch = "";
    }

    @Override
    public void tick() {
        super.tick();
        if (searchBox != null) searchBox.tick();
    }

    @Override
    public void initGui() {
        super.initGui();
        guiLeft = guiLeft + 2;
        guiTop = 32;
        int minUnits = MathHelper.ceil((float) (CELL_HEIGHT + SEARCH_HEIGHT + 4) / (float) UNIT_SIZE);
        units = Math.max(minUnits, (height - HEADER_SIZE - FOOTER_SIZE - guiTop * 2) / UNIT_SIZE);
        ySize = HEADER_SIZE + units * UNIT_SIZE + FOOTER_SIZE;

        mc.keyboardListener.enableRepeatEvents(true);
        if (volumeList != null) {
            volumeList.updateSize(width, units * UNIT_SIZE - SEARCH_HEIGHT, guiTop + HEADER_SIZE + SEARCH_HEIGHT, 0);
        } else {
            volumeList = new AdjustVolumeList(width, units * UNIT_SIZE - SEARCH_HEIGHT, guiTop + HEADER_SIZE + SEARCH_HEIGHT, CELL_HEIGHT, this);
        }
        volumeList.setHorizontalBounds(guiLeft + 7, xSize - 14);
        String string = searchBox != null ? searchBox.getText() : "";
        searchBox = new TextFieldWidget(fontRenderer, guiLeft + 28, guiTop + HEADER_SIZE + 6, 196, SEARCH_HEIGHT, "");
        searchBox.setMaxStringLength(16);
        searchBox.setEnableBackgroundDrawing(false);
        searchBox.setVisible(true);
        searchBox.setTextColor(0xFFFFFF);
        searchBox.setText(string);
        searchBox.func_212954_a(this::checkSearchStringUpdate);
        setList(volumeList);

        int tabY = guiTop - TAB_HEIGHT - TAB_SPACING;
        int tabWidth = (xSize - TAB_SPACING) / 2;
        playersTab = addButton(new ButtonBase(0, guiLeft, tabY, tabWidth, TAB_HEIGHT, PLAYERS_TAB) { public void onPress() { showPlayers(true); }});
        otherTab = addButton(new ButtonBase(1, guiLeft + xSize - tabWidth, tabY, tabWidth, TAB_HEIGHT, OTHER_TAB) { public void onPress() { showPlayers(false); }});
        updateTabButtons();
    }

    private void showPlayers(boolean showPlayers) {
        volumeList.setShowPlayers(showPlayers);
        updateTabButtons();
    }

    private void updateTabButtons() {
        playersTab.active = !volumeList.isShowingPlayers();
        otherTab.active = volumeList.isShowingPlayers();
    }

    @Override
    public void onClose() {
        super.onClose();
        mc.keyboardListener.enableRepeatEvents(false);
    }

    @Override
    public void renderBackground(int mouseX, int mouseY, float delta) {
        mc.getTextureManager().bindTexture(TEXTURE);
        blit(guiLeft, guiTop, 0, 0, xSize, HEADER_SIZE);
        for (int i = 0; i < units; i++) {
            blit(guiLeft, guiTop + HEADER_SIZE + UNIT_SIZE * i, 0, HEADER_SIZE, xSize, UNIT_SIZE);
        }
        blit(guiLeft, guiTop + HEADER_SIZE + UNIT_SIZE * units, 0, HEADER_SIZE + UNIT_SIZE, xSize, FOOTER_SIZE);
        blit(guiLeft + 10, guiTop + HEADER_SIZE + 6 - 2, xSize, 0, 12, 12);
    }

    @Override
    public void renderForeground(int mouseX, int mouseY, float delta) {
        fontRenderer.drawString(TITLE.getFormattedText(), width / 2 - fontRenderer.getStringWidth(TITLE.getFormattedText()) / 2, guiTop + 5, VoiceChatScreenBase.FONT_COLOR);
        if (volumeList.isEmpty() && !searchBox.getText().isEmpty()) {
            drawCenteredString(fontRenderer, EMPTY_SEARCH.getFormattedText(), width / 2, guiTop + HEADER_SIZE + (units * UNIT_SIZE) / 2 - fontRenderer.FONT_HEIGHT / 2, -1);
        } else if (volumeList.isEmpty() && volumeList.isShowingPlayers()) {
            drawCenteredString(fontRenderer, NO_PLAYERS.getFormattedText(), width / 2, guiTop + HEADER_SIZE + (units * UNIT_SIZE) / 2 - fontRenderer.FONT_HEIGHT / 2, -1);
        }
        if (!searchBox.isFocused() && searchBox.getText().isEmpty()) {
            drawString(fontRenderer, SEARCH_HINT.getFormattedText(), searchBox.x, searchBox.y, -1);
        } else {
            searchBox.renderButton(mouseX, mouseY, delta);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws java.io.IOException {
        super.mouseClicked(mouseX, mouseY, button);
        if (searchBox != null) searchBox.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {
        super.keyTyped(typedChar, keyCode);
        if (searchBox != null) searchBox.charTyped(typedChar, keyCode);
    }

    private void checkSearchStringUpdate(String string) {
        if (!(string = string.toLowerCase(Locale.ROOT)).equals(lastSearch)) {
            volumeList.setFilter(string);
            lastSearch = string;
        }
    }

}
