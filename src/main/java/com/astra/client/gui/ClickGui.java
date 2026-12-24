
package com.astra.client.gui;

import com.astra.client.AstraClient;
import com.astra.client.modules.XRayConfig;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGui extends Screen {

    private final String[] tabs = {
        "Combat", "Movement", "Player", "Misc", "Visuals"
    };

    private long openedAt;
    private long lastFrame;
    private float animation = 0;
    private float hoverAnimation = 0;

    private boolean xraySettings = false;

    private final String[] ores = {
        "Coal", "Iron", "Redstone", "Copper",
        "Lapis", "Gold", "Diamond", "Ancient Debris"
    };

    public ClickGui() {
        super(Text.literal("Astra Client"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        lastFrame = openedAt;
    }

    private void rounded(DrawContext ctx, int x, int y,
                         int w, int h, int color) {
        int r = 5;
        ctx.fill(x + r, y, x + w - r, y + h, color);
        ctx.fill(x, y + r, x + w, y + h - r, color);
        ctx.fill(x + 2, y + 1, x + w - 2, y + h - 1, color);
        ctx.fill(x + 1, y + 2, x + w - 1, y + h - 2, color);
    }

    private boolean inside(double mx, double my,
                           int x, int y, int w, int h) {
        return mx >= x && mx <= x + w
            && my >= y && my <= y + h;
    }

    @Override
    public void render(DrawContext ctx, int mouseX,
                       int mouseY, float delta) {

        long now = System.currentTimeMillis();
        float dt = Math.min(0.05f, (now - lastFrame) / 1000f);
        lastFrame = now;

        animation = Math.min(1f, animation + dt * 4.5f);

        ctx.fill(0, 0, width, height, 0x99000000);

        int panelWidth = Math.min(150, (width - 36) / 5);
        int panelHeight = Math.min(280, height - 38);
        int gap = 8;

        int totalWidth = panelWidth * 5 + gap * 4;
        int startX = (width - totalWidth) / 2;
        int startY = (height - panelHeight) / 2;

        int offset = (int)((1f - animation) * 18);

        for (int i = 0; i < tabs.length; i++) {

            int x = startX + i * (panelWidth + gap);
            int y = startY + offset;

            rounded(ctx, x, y, panelWidth, panelHeight, 0xF509090B);

            rounded(ctx, x + 1, y + 1,
                    panelWidth - 2, 31, 0xFF101114);

            ctx.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal(tabs[i]),
                x + panelWidth / 2,
                y + 11,
                0xFFFFFFFF
            );

            ctx.fill(x + 9, y + 37,
                    x + panelWidth - 9, y + 38,
                    0xFF292A2E);

            if (i == 2) {
                drawButton(ctx, mouseX, mouseY,
                    x + 7, y + 46, panelWidth - 14,
                    "AutoSprint", AstraClient.autoSprint, false);
            }

            if (i == 4) {
                drawButton(ctx, mouseX, mouseY,
                    x + 7, y + 46, panelWidth - 14,
                    "X-Ray", XRayConfig.enabled, true);

                int gearX = x + panelWidth - 31;
                int gearY = y + 52;

                rounded(ctx, gearX, gearY, 19, 19,
                    inside(mouseX, mouseY, gearX, gearY, 19, 19)
                        ? 0xFF555B68 : 0xFF292C33);

                ctx.drawCenteredTextWithShadow(
                    textRenderer,
                    Text.literal("⚙"),
                    gearX + 9,
                    gearY + 5,
                    0xFFFFFFFF
                );
            }
        }

        if (xraySettings) {
            drawXRaySettings(ctx, mouseX, mouseY);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawButton(DrawContext ctx,
                            int mouseX, int mouseY,
                            int x, int y, int w,
                            String name, boolean enabled,
                            boolean gear) {

        boolean hover = inside(mouseX, mouseY, x, y, w, 28);

        int background = hover
            ? 0xFF383B43 : 0xFF202125;

        rounded(ctx, x, y, w, 28, background);

        if (hover) {
            ctx.fill(x, y + 4, x + 2, y + 24, 0xFF9CBFFF);
        }

        ctx.drawText(textRenderer, name,
            x + 7, y + 9, 0xFFFFFFFF, false);

        if (enabled) {
            rounded(ctx, x + w - 19, y + 9,
                12, 10, 0xFF65D69A);
        } else if (gear) {
            ctx.drawText(textRenderer, "⚙",
                x + w - 19, y + 8, 0xFFFFFFFF, false);
        }
    }

    private void drawXRaySettings(DrawContext ctx,
                                  int mouseX, int mouseY) {

        int w = Math.min(260, width - 30);
        int h = Math.min(300, height - 30);

        int x = (width - w) / 2;
        int y = (height - h) / 2;

        rounded(ctx, x, y, w, h, 0xF5101115);

        ctx.drawCenteredTextWithShadow(
            textRenderer,
            Text.literal("X-Ray Settings"),
            width / 2, y + 12, 0xFFFFFFFF
        );

        ctx.drawText(textRenderer, "MODE",
            x + 12, y + 38, 0xFF9DA4B3, false);

        drawMode(ctx, mouseX, mouseY, x + 10, y + 53,
            w - 20, "1. Full X-Ray", 1);

        drawMode(ctx, mouseX, mouseY, x + 10, y + 85,
            w - 20, "2. Ore Finder", 2);

        if (XRayConfig.mode == 2) {
            ctx.drawText(textRenderer, "SHOW ORES",
                x + 12, y + 124, 0xFF9DA4B3, false);

            int rowY = y + 143;

            for (int i = 0; i < ores.length; i++) {
                int col = i % 2;
                int row = i / 2;

                int bx = x + 12 + col * ((w - 24) / 2);
                int by = rowY + row * 27;

                boolean selected = getOre(i);

                rounded(ctx, bx, by, (w - 30) / 2, 22,
                    inside(mouseX, mouseY, bx, by,
                        (w - 30) / 2, 22)
                        ? 0xFF393D47 : 0xFF24262B);

                ctx.drawText(textRenderer,
                    (selected ? "✓ " : "  ") + ores[i],
                    bx + 5, by + 7,
                    selected ? 0xFF85DDAA : 0xFFB8BBC3,
                    false);
            }
        }
    }

    private void drawMode(DrawContext ctx,
                          int mx, int my,
                          int x, int y, int w,
                          String label, int mode) {

        boolean selected = XRayConfig.mode == mode;

        rounded(ctx, x, y, w, 26,
            selected ? 0xFF39465A : 0xFF24262B);

        ctx.drawText(textRenderer, label,
            x + 8, y + 8,
            selected ? 0xFFB8D1FF : 0xFFFFFFFF,
            false);
    }

    private boolean getOre(int i) {
        return switch (i) {
            case 0 -> XRayConfig.coal;
            case 1 -> XRayConfig.iron;
            case 2 -> XRayConfig.redstone;
            case 3 -> XRayConfig.copper;
            case 4 -> XRayConfig.lapis;
            case 5 -> XRayConfig.gold;
            case 6 -> XRayConfig.diamond;
            case 7 -> XRayConfig.ancientDebris;
            default -> false;
        };
    }

    private void toggleOre(int i) {
        switch (i) {
            case 0 -> XRayConfig.coal = !XRayConfig.coal;
            case 1 -> XRayConfig.iron = !XRayConfig.iron;
            case 2 -> XRayConfig.redstone = !XRayConfig.redstone;
            case 3 -> XRayConfig.copper = !XRayConfig.copper;
            case 4 -> XRayConfig.lapis = !XRayConfig.lapis;
            case 5 -> XRayConfig.gold = !XRayConfig.gold;
            case 6 -> XRayConfig.diamond = !XRayConfig.diamond;
            case 7 -> XRayConfig.ancientDebris =
                !XRayConfig.ancientDebris;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {

        if (click.button() != 0) {
            return super.mouseClicked(click, doubled);
        }

        double mx = click.x();
        double my = click.y();

        if (xraySettings) {
            int w = Math.min(260, width - 30);
            int h = Math.min(300, height - 30);
            int x = (width - w) / 2;
            int y = (height - h) / 2;

            if (inside(mx, my, x + 10, y + 53, w - 20, 26)) {
                XRayConfig.mode = 1;
                return true;
            }

            if (inside(mx, my, x + 10, y + 85, w - 20, 26)) {
                XRayConfig.mode = 2;
                return true;
            }

            if (XRayConfig.mode == 2) {
                int rowY = y + 143;

                for (int i = 0; i < 8; i++) {
                    int col = i % 2;
                    int row = i / 2;

                    int bx = x + 12 + col * ((w - 24) / 2);
                    int by = rowY + row * 27;

                    if (inside(mx, my, bx, by, (w - 30) / 2, 22)) {
                        toggleOre(i);
                        return true;
                    }
                }
            }

            if (!inside(mx, my, x, y, w, h)) {
                xraySettings = false;
            }

            return true;
        }

        int panelWidth = Math.min(150, (width - 36) / 5);
        int panelHeight = Math.min(280, height - 38);
        int gap = 8;

        int startX = (width - (panelWidth * 5 + gap * 4)) / 2;
        int startY = (height - panelHeight) / 2;

        int playerX = startX + 2 * (panelWidth + gap) + 7;
        int playerY = startY + 46;

        if (inside(mx, my, playerX, playerY,
                panelWidth - 14, 28)) {
            AstraClient.autoSprint = !AstraClient.autoSprint;
            return true;
        }

        int visualsX = startX + 4 * (panelWidth + gap) + 7;
        int visualsY = startY + 46;

        if (inside(mx, my, visualsX, visualsY,
                panelWidth - 14, 28)) {
            XRayConfig.enabled = !XRayConfig.enabled;
            return true;
        }

        int gearX = startX + 4 * (panelWidth + gap)
            + panelWidth - 31;
        int gearY = startY + 52;

        if (inside(mx, my, gearX, gearY, 19, 19)) {
            xraySettings = true;
            return true;
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(null);
        }
    }
}
