package dev.sprintbridge.client;

import com.google.common.base.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.List;

/**
 * Speed Telly settings, ported from the 1.21 screen. Same options and layout; the Credits button is gone
 * with the credits screen, so Presets and Done share the bottom row. Labels use the vanilla font.
 */
public final class SpeedTellyScreen extends GuiScreen {
    private static final int PANEL_HEIGHT = 190;
    private final GuiScreen parent;
    private int left, top, panelWidth;
    private GuiTextField turnAmountField;
    private TurnSlider slider;
    private boolean sliderFocused;
    private int nextId;

    /** Something that supplies a label (the original used Supplier&lt;String&gt;). */
    private interface Label { String get(); }

    public SpeedTellyScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        nextId = 0;
        Keyboard.enableRepeatEvents(true);
        panelWidth = Math.min(316, width - 8);
        left = (width - panelWidth) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        int x = left + 12;
        int full = panelWidth - 24;
        int half = (full - 4) / 2;
        option(x, top + 51, half, new Label() { public String get() {
            return "Place turn: " + (SprintBridge.settings().turnRight() ? "Right" : "Left"); } },
                new Runnable() { public void run() { SprintBridge.toggleTurnDirection(); } });
        option(x + half + 4, top + 51, half, new Label() { public String get() {
            return I18n.format(SprintBridge.settings().centered() ? "sprintbridge.style.center" : "sprintbridge.style.side"); } },
                new Runnable() { public void run() { SprintBridge.toggleClassicStyle(); } });
        option(x, top + 74, full, new Label() { public String get() {
            return I18n.format(SprintBridge.settings().changeBlocks() ? "sprintbridge.blocks_changer.on" : "sprintbridge.blocks_changer.off"); } },
                new Runnable() { public void run() { SprintBridge.toggleBlockStacks(); } });
        option(x, top + 97, full, new Label() { public String get() {
            return I18n.format(SprintBridge.missQueued() ? "sprintbridge.miss_queued" : "sprintbridge.queue_miss"); } },
                new Runnable() { public void run() { SprintBridge.queueMiss(); } });
        addTurnAmount(x, top + 121, full);
        int bottomHalf = (full - 4) / 2;
        option(x, top + 159, bottomHalf, new Label() { public String get() { return "Presets"; } },
                new Runnable() { public void run() { mc.displayGuiScreen(new PresetScreen(SpeedTellyScreen.this)); } });
        option(x + bottomHalf + 4, top + 159, full - bottomHalf - 4, new Label() { public String get() { return I18n.format("gui.done"); } },
                new Runnable() { public void run() { close(); } });
    }

    private void addTurnAmount(int x, int y, int width) {
        int percent = SprintBridge.settings().turnWhilePlacing();
        slider = new TurnSlider(nextId++, x, y, width - 44, percent);
        buttonList.add(slider);
        turnAmountField = new GuiTextField(nextId++, fontRendererObj, x + width - 37, y + 1, 36, 18);
        turnAmountField.setMaxStringLength(3);
        turnAmountField.setValidator(new Predicate<String>() {
            @Override public boolean apply(String s) {
                return s != null && (s.isEmpty() || s.matches("[0-9]{1,3}") && Integer.parseInt(s) <= 100);
            }
        });
        turnAmountField.setText(Integer.toString(percent));
    }

    private void option(int x, int y, int width, Label label, Runnable change) {
        buttonList.add(new Option(nextId++, x, y, width, label, change));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button instanceof Option) ((Option) button).press();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        boolean wasFocused = turnAmountField.isFocused();
        turnAmountField.mouseClicked(mouseX, mouseY, mouseButton);
        // Leaving the field restores the stored amount, as the original field did on unfocus.
        if (wasFocused && !turnAmountField.isFocused())
            turnAmountField.setText(Integer.toString(SprintBridge.settings().turnWhilePlacing()));
        sliderFocused = slider.isMouseOver(mouseX, mouseY);
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            close();
            return;
        }
        if (turnAmountField.isFocused()) {
            String before = turnAmountField.getText();
            turnAmountField.textboxKeyTyped(typedChar, keyCode);
            String after = turnAmountField.getText();
            if (!after.equals(before) && !after.isEmpty()) slider.typeAmount(Integer.parseInt(after));
            return;
        }
        if (sliderFocused && (keyCode == Keyboard.KEY_LEFT || keyCode == Keyboard.KEY_RIGHT)) {
            slider.typeAmount(SprintBridge.clamp(slider.percent() + (keyCode == Keyboard.KEY_RIGHT ? 1 : -1), 0, 100));
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void updateScreen() {
        turnAmountField.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    void close() { mc.displayGuiScreen(parent); }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        MenuArt.rounded(left, top, panelWidth, PANEL_HEIGHT, 9, 0xfff4f4f4);
        MenuArt.rounded(left + 1, top + 1, panelWidth - 2, PANEL_HEIGHT - 2, 8, 0xff080808);
        drawCenteredString(fontRendererObj, "By DanielAtias", width / 2, top + 11, 0xffffff);
        int statusY = top + 28;
        List<String> lines = fontRendererObj.listFormattedStringToWidth("Last 4BF: " + SprintBridge.lastOpener(), panelWidth - 20);
        for (String line : lines) {
            fontRendererObj.drawString(line, (width - fontRendererObj.getStringWidth(line)) / 2, statusY, 0xdddddd);
            statusY += fontRendererObj.FONT_HEIGHT;
        }
        String speed = "Last speed: " + SprintBridge.lastSpeed();
        fontRendererObj.drawString(speed, (width - fontRendererObj.getStringWidth(speed)) / 2, top + 146, 0xdddddd);
        super.drawScreen(mouseX, mouseY, partialTicks);
        turnAmountField.drawTextBox();
    }

    /** A rounded option button whose label follows the current setting. */
    private final class Option extends GuiButton {
        private final Label label;
        private final Runnable change;

        Option(int id, int x, int y, int width, Label label, Runnable change) {
            super(id, x, y, width, 20, label.get());
            this.label = label;
            this.change = change;
        }

        void press() {
            change.run();
            displayString = label.get();
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!visible) return;
            displayString = label.get();
            hovered = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height;
            MenuArt.rounded(xPosition, yPosition, width, height, 4, hovered ? 0xffeeeeee : 0xff47494c);
            MenuArt.rounded(xPosition + 1, yPosition + 1, width - 2, height - 2, 3, hovered ? 0xff292a2d : 0xff191a1c);
            mc.fontRendererObj.drawString(displayString, xPosition + (width - mc.fontRendererObj.getStringWidth(displayString)) / 2,
                    yPosition + 6, 0xeeeeee);
        }
    }

    /** The "Extra last-block turn" slider, drawn like the original. */
    private final class TurnSlider extends GuiButton {
        private double value;
        private boolean dragging;

        TurnSlider(int id, int x, int y, int width, int percent) {
            super(id, x, y, width, 20, "");
            value = percent / 100.0;
        }

        int percent() { return (int) Math.round(value * 100); }

        void typeAmount(int percent) {
            value = SprintBridge.clamp(percent, 0, 100) / 100.0;
            applyValue();
        }

        boolean isMouseOver(int mouseX, int mouseY) {
            return mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height;
        }

        private void setFromMouse(int mouseX) {
            value = Math.max(0, Math.min(1, (mouseX - (xPosition + 4)) / (double) (width - 8)));
            applyValue();
        }

        private void applyValue() {
            int percent = percent();
            SprintBridge.setPlacementTurnAmount(percent);
            String digits = Integer.toString(percent);
            if (turnAmountField != null && !digits.equals(turnAmountField.getText())) turnAmountField.setText(digits);
        }

        @Override
        public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
            if (!super.mousePressed(mc, mouseX, mouseY)) return false;
            setFromMouse(mouseX);
            dragging = true;
            return true;
        }

        @Override
        protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
            if (dragging) setFromMouse(mouseX);
        }

        @Override
        public void mouseReleased(int mouseX, int mouseY) {
            dragging = false;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!visible) return;
            hovered = isMouseOver(mouseX, mouseY);
            mouseDragged(mc, mouseX, mouseY);
            int x = xPosition, y = yPosition;
            mc.fontRendererObj.drawString("Extra last-block turn", x, y, 0xeeeeee);
            int thumb = x + 4 + (int) Math.round((width - 8) * value);
            MenuArt.rounded(x + 3, y + 14, width - 6, 3, 1, 0xff52565b);
            drawRect(x + 3, y + 14, thumb, y + 17, 0xffc6c9cf);
            MenuArt.rounded(thumb - 4, y + 11, 8, 8, 4, sliderFocused || hovered ? 0xffffffff : 0xffdddddd);
        }
    }
}
