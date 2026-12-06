package dev.sprintbridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collections;

/** The small "·" button in the top-left corner of Controls that opens the settings, as in the original. */
final class ControlsButton {
    private static final int ID = 0x5717;
    private static final String NAME = "Speed Telly settings";

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof GuiControls) event.buttonList.add(new GuiButton(ID, 4, 4, 14, 14, "·"));
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.gui instanceof GuiControls && event.button.id == ID)
            Minecraft.getMinecraft().displayGuiScreen(new SpeedTellyScreen(event.gui));
    }

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.gui instanceof GuiControls)) return;
        if (event.mouseX >= 4 && event.mouseX < 18 && event.mouseY >= 4 && event.mouseY < 18) {
            GuiUtils.drawHoveringText(Collections.singletonList(NAME), event.mouseX, event.mouseY,
                    event.gui.width, event.gui.height, -1, Minecraft.getMinecraft().fontRendererObj);
        }
    }
}
