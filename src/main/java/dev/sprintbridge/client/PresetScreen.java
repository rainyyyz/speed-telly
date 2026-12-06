package dev.sprintbridge.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.List;

/** Save, rename and load named settings, ported from the 1.21 preset screen. */
final class PresetScreen extends GuiScreen {
    private static final int SELECTED = 0, SAVE = 1, RENAME = 2, LOAD = 3, DONE = 4;
    private final GuiScreen parent;
    private PresetBook book;
    private String selection, status = "";
    private GuiTextField name;
    private GuiButton selected, save, load, rename;
    private int mid, top;

    PresetScreen(GuiScreen parent) {
        this.parent = parent;
        try {
            book = new PresetBook(SpeedTellyMod.configDir().toPath().resolve("speed-telly-presets.json"));
            if (!book.names().isEmpty()) selection = book.names().get(0);
        } catch (IOException e) {
            status = "Could not read the preset file";
            SpeedTellyMod.LOG.warn(status, e);
        }
    }

    @Override public void initGui() {
        buttonList.clear();
        Keyboard.enableRepeatEvents(true);
        mid = width / 2;
        top = height / 2 - 91;
        int left = mid - 117;
        selected = button(SELECTED, left, 28, 234, "");
        name = new GuiTextField(5, fontRendererObj, left + 1, top + 71, 232, 18);
        name.setMaxStringLength(40);
        name.setText(selection == null ? "" : selection);
        save = button(SAVE, left, 97, 76, "Save new");
        rename = button(RENAME, left + 79, 97, 76, "Rename");
        load = button(LOAD, left + 158, 97, 76, "Load");
        button(DONE, left, 145, 234, "Done");
        refresh();
    }

    private GuiButton button(int id, int x, int y, int w, String text) {
        GuiButton b = new GuiButton(id, x, top + y, w, 20, text);
        buttonList.add(b);
        return b;
    }

    @Override protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case SELECTED: {
                List<String> names = book.names();
                selection = names.get((names.indexOf(selection) + 1) % names.size());
                name.setText(selection);
                status = "";
                refresh();
                break;
            }
            case SAVE: edit(false); break;
            case RENAME: edit(true); break;
            case LOAD:
                SprintBridge.applyPreset(book.get(selection));
                close();
                break;
            case DONE: close(); break;
            default: break;
        }
    }

    private void refresh() {
        selected.enabled = book != null && !book.names().isEmpty();
        selected.displayString = selection == null ? "No saved presets" : "Selected: " + selection;
        String input = name.getText().trim();
        boolean valid = book != null && PresetBook.validName(input);
        boolean same = input.equals(selection);
        save.displayString = same ? "Update" : "Save new";
        save.enabled = valid && (same || book.get(input) == null);
        rename.enabled = valid && selection != null && book.get(input) == null;
        load.enabled = selection != null;
    }

    private void edit(boolean changeName) {
        String input = name.getText().trim();
        try {
            if (changeName) book.rename(selection, input);
            else book.save(input, SprintBridge.settings());
            selection = input;
            status = changeName ? "Renamed" : "Saved";
        } catch (IOException e) {
            status = "Could not save presets";
            SpeedTellyMod.LOG.warn(status, e);
        }
        refresh();
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            close();
            return;
        }
        if (name.textboxKeyTyped(typedChar, keyCode)) {
            refresh();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        name.mouseClicked(mouseX, mouseY, mouseButton);
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override public void updateScreen() { name.updateCursorCounter(); }
    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }

    private void close() { mc.displayGuiScreen(parent); }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        MenuArt.rounded(mid - 128, top, 256, 177, 8, 0xffeeeeee);
        MenuArt.rounded(mid - 127, top + 1, 254, 175, 7, 0xff111214);
        drawCenteredString(fontRendererObj, "Speed Telly presets", mid, top + 10, 0xffffff);
        fontRendererObj.drawString("Preset name", mid - 117, top + 56, 0xeeeeee);
        drawCenteredString(fontRendererObj, status, mid, top + 127, 0xdddddd);
        super.drawScreen(mouseX, mouseY, partialTicks);
        name.drawTextBox();
    }
}
