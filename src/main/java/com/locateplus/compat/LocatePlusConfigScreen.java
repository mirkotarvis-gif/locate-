package com.locateplus.compat;

import com.locateplus.LocatePlus;
import com.locateplus.LocatePlusConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

/** Settings screen opened from Mod Menu. Built only from vanilla widgets, so no extra library is needed. */
public class LocatePlusConfigScreen extends Screen {
    private static final Integer[] RADII = {1600, 3200, 6400, 12800, 25600};

    private final Screen parent;
    private final LocatePlusConfig cfg;

    public LocatePlusConfigScreen(Screen parent) {
        super(Text.literal("Locate+ Settings"));
        this.parent = parent;
        this.cfg = LocatePlus.config();
    }

    @Override
    protected void init() {
        int w = 260;
        int x = this.width / 2 - w / 2;
        int y = 40;
        int step = 24;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.ignoreFeedbackGamerule)
                .build(x, y, w, 20, Text.literal("Show results when feedback is off"),
                        (button, value) -> cfg.ignoreFeedbackGamerule = value));
        y += step;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.unlockVanillaLocate)
                .build(x, y, w, 20, Text.literal("/locate works without cheats"),
                        (button, value) -> cfg.unlockVanillaLocate = value));
        y += step;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.locateOpOnly())
                .build(x, y, w, 20, Text.literal("Locate commands: ops only"),
                        (button, value) -> cfg.locatePermission = value ? "op" : "everyone"));
        y += step;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.playerLocateOpOnly())
                .build(x, y, w, 20, Text.literal("/locate player: ops only"),
                        (button, value) -> cfg.playerLocatePermission = value ? "op" : "everyone"));
        y += step;

        addDrawableChild(CyclingButtonWidget.<String>builder(v -> Text.literal(v), cfg.teleportPermission)
                .values("everyone", "op", "off")
                .build(x, y, w, 20, Text.literal("Teleport (/locate tp)"),
                        (button, value) -> cfg.teleportPermission = value));
        y += step;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.broadcastToOps)
                .build(x, y, w, 20, Text.literal("Also show results to other ops"),
                        (button, value) -> cfg.broadcastToOps = value));
        y += step;

        addDrawableChild(CyclingButtonWidget.<Integer>builder(r -> Text.literal(r + " blocks"), nearestRadius(cfg.biomeSearchRadius))
                .values(RADII)
                .build(x, y, w, 20, Text.literal("Biome search radius"),
                        (button, value) -> cfg.biomeSearchRadius = value));
        y += step + 16;

        addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> close())
                .dimensions(this.width / 2 - 100, y, 200, 20)
                .build());
    }

    private static Integer nearestRadius(int r) {
        Integer best = RADII[0];
        for (Integer v : RADII) {
            if (Math.abs(v - r) < Math.abs(best - r)) best = v;
        }
        return best;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Permission changes apply after rejoining the world or /reload"),
                this.width / 2, 27, 0xFFAAAAAA);
    }

    @Override
    public void close() {
        cfg.save();
        if (this.client != null) this.client.setScreen(parent);
    }
}
