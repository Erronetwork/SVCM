package de.maxhenkel.voicechat.gui;

import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class ScreenBase extends Screen {

    public static double mouseScrollDelta;

    protected ITextComponent title;
    protected Minecraft mc;
    protected FontRenderer fontRenderer;
    protected final List<ButtonBase> buttonList = new ArrayList<>();
    protected final List<Object> labelList = new ArrayList<>();

    protected ScreenBase(ITextComponent title) {
        super(title);
        this.title = title;
    }

    @Override
    public void init(Minecraft minecraft, int w, int h) {
        this.mc = minecraft;
        this.fontRenderer = minecraft.fontRenderer;
        super.init(minecraft, w, h);
    }

    @Override
    protected void init() {
        buttonList.clear();
        labelList.clear();
        children.clear();
        buttons.clear();
        initGui();
    }

    public void initGui() {
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        drawScreen(mouseX, mouseY, delta);
    }

    public void drawScreen(int mouseX, int mouseY, float delta) {
        renderBackground();
        renderBackground(mouseX, mouseY, delta);
        for (ButtonBase b : buttonList) {
            b.render(mouseX, mouseY, delta);
        }
        renderForeground(mouseX, mouseY, delta);
        for (ButtonBase b : buttonList) {
            b.renderTooltips(mouseX, mouseY, delta);
        }
    }

    public void renderBackground(int mouseX, int mouseY, float delta) {
    }

    public void renderForeground(int mouseX, int mouseY, float delta) {
    }

    @Override
    public void tick() {
        updateScreen();
    }

    public void updateScreen() {
    }

    @Override
    public void onClose() {
        onGuiClosed();
        super.onClose();
    }

    public void onGuiClosed() {
    }

    @Override
    public void resize(Minecraft minecraft, int w, int h) {
        this.mc = minecraft;
        this.fontRenderer = minecraft.fontRenderer;
        super.resize(minecraft, w, h);
        onResize(minecraft, w, h);
    }

    public void onResize(Minecraft minecraft, int w, int h) {
    }

    @Override
    public boolean charTyped(char c, int code) {
        try {
            keyTyped(c, code);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && shouldCloseOnEsc()) {
            onClose();
            return true;
        }
        try {
            keyTyped((char) 0, keyCode);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    protected void keyTyped(char typedChar, int keyCode) throws IOException {
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        for (ButtonBase b : buttonList) {
            if (b.mouseClicked(x, y, button)) {
                b.playDownSound(mc.getSoundHandler());
                try {
                    actionPerformed(b);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                return true;
            }
        }
        try {
            mouseClicked((int) x, (int) y, button);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return super.mouseClicked(x, y, button);
    }

    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        mouseReleased((int) x, (int) y, button);
        return super.mouseReleased(x, y, button);
    }

    protected void mouseReleased(int mouseX, int mouseY, int mouseButton) {
    }

    public boolean mouseScrolled(double amount) {
        mouseScrollDelta = amount;
        try {
            handleMouseInput();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    public void handleMouseInput() throws IOException {
    }

    protected <T extends ButtonBase> T addButton(T b) {
        buttonList.add(b);
        children.add(b);
        return b;
    }

    protected void actionPerformed(Button b) throws IOException {
        // The button's action has already been triggered by Button#mouseClicked (onClick -> onPress).
        // Calling onPress() here again made every click run twice, so toggles immediately reverted.
    }

    protected boolean isIngame() {
        return mc != null && mc.world != null;
    }

    public static int color(int alpha, int red, int green, int blue) {
        return alpha << 24 | red << 16 | green << 8 | blue;
    }
}
