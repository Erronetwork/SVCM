package de.maxhenkel.voicechat.gui.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;

public class KeybindButton extends ButtonBase {

    private static final Minecraft mc = Minecraft.getInstance();

    protected KeyBinding keyMapping;
    @Nullable
    protected ITextComponent description;
    protected boolean listening;

    public KeybindButton(int id, KeyBinding mapping, int x, int y, int width, int height, @Nullable ITextComponent description) {
        super(id, x, y, width, height, "");
        this.keyMapping = mapping;
        this.description = description;
        updateText();
    }

    public KeybindButton(int id, KeyBinding mapping, int x, int y, int width, int height) {
        this(id, mapping, x, y, width, height, null);
    }

    protected void updateText() {
        ITextComponent text;
        if (listening) {
            text = new StringTextComponent("> ").appendSibling(getText(keyMapping).setStyle(new Style().setColor(TextFormatting.BOLD).setColor(TextFormatting.UNDERLINE))).appendText(" <").setStyle(new Style().setColor(TextFormatting.YELLOW));
        } else {
            text = getText(keyMapping);
        }

        if (description != null) {
            text = new StringTextComponent("").appendSibling(description).appendText(": ").appendSibling(text);
        }

        setMessage(text.getFormattedText());
    }

    private static ITextComponent getText(KeyBinding keyMapping) {
        return new StringTextComponent(keyMapping.getLocalizedName());
    }

    public boolean isHovered() {
        return isHovered;
    }

    @Override
    public void onPress() {
        listening = true;
        updateText();
    }

    public boolean mousePressed(int button) {
        if (listening) {
            if (button == 0) {
                // Don't allow left click when accidentally clicking the button twice
                listening = false;
                updateText();
                return isHovered();
            }
            setKeyBind(button - 100);
            listening = false;
            updateText();
            return true;
        }
        return false;
    }

    public boolean keyPressed(int key) {
        if (listening) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                setKeyBind(GLFW.GLFW_KEY_UNKNOWN);
            } else {
                setKeyBind(key);
            }
            listening = false;
            updateText();
            return true;
        }
        return false;
    }

    protected void setKeyBind(int key) {
        mc.gameSettings.setKeyBindingCode(keyMapping, InputMappings.getInputByCode(key, 0));
        KeyBinding.resetKeyBindingArrayAndHash();
    }

    public boolean isListening() {
        return listening;
    }

    public void resetListening() {
        listening = false;
        updateText();
    }
}
