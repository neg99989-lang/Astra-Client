
package com.astra.client.gui;

import com.astra.client.AstraClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGui extends Screen {

    private final String[] tabs = {
        "Combat", "Movement", "Player", "Misc", "Visuals"
    };

    private long openedAt;

    public ClickGui() {
        super(Text.literal("Astra Client"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float progress = Math.min(
            1f, (System.currentTimeMillis() - openedAt) / 220f
        );

        int alpha = (int) (progress * 255);

        ctx.fill(0, 0, width, height, 0x99000000);

        int panelWidth = Math.min(150, (width - 30) / 5);
        int panelHeight = Math.min(280, height - 50);
        int gap = 7;

        int totalWidth = panelWidth * 5 + gap * 4;
        int startX = (width - totalWidth) / 2;
        int startY = (height - panelHeight) / 2;

        for (int i = 0; i < tabs.length; i++) {
            int x = startX + i * (panelWidth + gap);
            int y = startY;

            ctx.fill(x, y, x + panelWidth, y + panelHeight, 0xEE15171C);
            ctx.fill(x, y, x + panelWidth, y + 2, 0xFF777D8A);

            ctx.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal(tabs[i]),
                x + panelWidth / 2,
                y + 13,
                0xFFFFFFFF
            );

            ctx.fill(
                x + 8, y + 35,
                x + panelWidth - 8, y + 36,
                0xFF383B43
            );

            if (i == 2) {
                renderAutoSprint(ctx, mouseX, mouseY, x, y + 46, panelWidth);
            }
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderAutoSprint(
        DrawContext ctx,
        int mouseX,
        int mouseY,
        int x,
        int y,
        int panelWidth
    ) {
        int left = x + 7;
        int right = x + panelWidth - 7;
        int bottom = y + 31;

        boolean hover = mouseX >= left && mouseX <= right
            && mouseY >= y && mouseY <= bottom;

        int background = hover ? 0xFF454A55 : 0xFF292C33;

        ctx.fill(left, y, right, bottom, background);

        if (hover) {
            ctx.fill(left, y, left + 2, bottom, 0xFF9CBAFF);
        }

        ctx.drawText(
            textRenderer,
            "AutoSprint",
            left + 5,
            y + 7,
            0xFFFFFFFF,
            false
        );

        int toggleColor = AstraClient.autoSprint
            ? 0xFF65D69A : 0xFF686B73;

        ctx.fill(right - 17, y + 8, right - 5, y + 21, toggleColor);

        if (hover) {
            ctx.drawTooltip(
                textRenderer,
                Text.literal("Automatically sprints forward"),
                mouseX,
                mouseY
            );
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            int panelWidth = Math.min(150, (width - 30) / 5);
            int gap = 7;

            int startX = (width - (panelWidth * 5 + gap * 4)) / 2;
            int startY = (height - Math.min(280, height - 50)) / 2;

            int x = startX + 2 * (panelWidth + gap) + 7;
            int y = startY + 46;

            if (mouseX >= x && mouseX <= x + panelWidth - 14
                && mouseY >= y && mouseY <= y + 31) {

                AstraClient.autoSprint = !AstraClient.autoSprint;
                return true;
            }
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
