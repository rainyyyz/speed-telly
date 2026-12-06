package dev.sprintbridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

/**
 * Rounded panels for the settings screens, as in the original. The original also drew its labels from
 * a pre-rendered Nunito sheet; 1.8.9 cannot load TTF fonts, so the port uses the vanilla font instead.
 */
final class MenuArt {
    private static final ResourceLocation CIRCLE = new ResourceLocation("sprintbridge", "textures/gui/circle.png");

    private MenuArt() {}

    static void rounded(int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) { Gui.drawRect(x, y, x + w, y + h, color); return; }
        Gui.drawRect(x + r, y, x + w - r, y + h, color);
        Gui.drawRect(x, y + r, x + r, y + h - r, color);
        Gui.drawRect(x + w - r, y + r, x + w, y + h - r, color);
        Minecraft.getMinecraft().getTextureManager().bindTexture(CIRCLE);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f,
                (color >>> 24) / 255f);
        for (int i = 0; i < 4; i++) {
            boolean right = (i & 1) != 0, bottom = (i & 2) != 0;
            Gui.drawScaledCustomSizeModalRect(right ? x + w - r : x, bottom ? y + h - r : y,
                    right ? 64 : 0, bottom ? 64 : 0, 64, 64, r, r, 128, 128);
        }
        GlStateManager.color(1, 1, 1, 1);
    }
}
