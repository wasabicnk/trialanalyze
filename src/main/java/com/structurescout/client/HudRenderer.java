package com.structurescout.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

final class HudRenderer {
    private static boolean failed;

    private HudRenderer() {}

    private record Line(String text, int color) {}

    static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        if (failed) return;
        try {
            ScoutConfig cfg = ScoutConfig.get();
            Minecraft mc = Minecraft.getInstance();
            if (!cfg.enabled || mc.level == null) return;
            Info info = Scanner.info();
            if (info == null) return;

            int structureColor = ScoutConfig.color(cfg.structureColor, 0xFFFFD866);
            int textColor = ScoutConfig.color(cfg.textColor, 0xFFE8E8E8);
            int infoColor = ScoutConfig.color(cfg.infoColor, 0xFF8A8F98);

            List<Line> lines = new ArrayList<>();
            boolean compact = cfg.layout == ScoutConfig.Layout.COMPACT;

            if (compact) {
                lines.add(new Line(String.join(", ", info.structures), structureColor));
            } else {
                for (String s : info.structures) lines.add(new Line(s, structureColor));
            }

            if (info.trial) {
                String ge = info.complete ? "" : "≥ ";   // "≥ " when some chunks are not loaded yet
                String sp = "Trial Spawners: " + ge + info.spawners
                        + (info.ominousSpawners > 0 ? " (Ominous: " + info.ominousSpawners + ")" : "");
                String va = "Vaults: " + ge + info.vaults
                        + (info.ominousVaults > 0 ? " (Ominous: " + info.ominousVaults + ")" : "");
                if (compact && cfg.showSpawners && cfg.showVaults) {
                    lines.add(new Line(sp + "  |  " + va, textColor));
                } else {
                    if (cfg.showSpawners) lines.add(new Line(sp, textColor));
                    if (cfg.showVaults) lines.add(new Line(va, textColor));
                }
                if (cfg.showSourceLine) {
                    String src = info.exact ? "Source: exact (singleplayer)" : "Source: estimated from blocks";
                    lines.add(new Line(src + (info.complete ? "" : " · chunks not fully loaded"), infoColor));
                }
            }

            Font font = mc.font;
            int w = 0;
            for (Line l : lines) w = Math.max(w, font.width(l.text));
            int pad = cfg.padding;
            int lh = 9 + cfg.lineSpacing;
            int bw = w + pad * 2;
            int bh = lines.size() * lh - cfg.lineSpacing + pad * 2;
            if (cfg.accent == ScoutConfig.Accent.LEFT) bw += cfg.accentThickness;
            if (cfg.accent == ScoutConfig.Accent.TOP || cfg.accent == ScoutConfig.Accent.BOTTOM) bh += cfg.accentThickness;

            float s = cfg.scale;
            int sw = mc.getWindow().getGuiScaledWidth();
            int sh = mc.getWindow().getGuiScaledHeight();
            float pw = bw * s, ph = bh * s;   // size on screen after scaling

            float px, py;
            switch (cfg.anchor) {
                case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> px = cfg.offsetX;
                case TOP_CENTER, BOTTOM_CENTER -> px = (sw - pw) / 2f + cfg.offsetX;
                default -> px = sw - pw - cfg.offsetX;      // *_RIGHT
            }
            switch (cfg.anchor) {
                case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> py = cfg.offsetY;
                case MIDDLE_LEFT, MIDDLE_RIGHT -> py = (sh - ph) / 2f + cfg.offsetY;
                default -> py = sh - ph - cfg.offsetY;      // BOTTOM_*
            }

            g.pose().pushMatrix();
            try {
                g.pose().translate(px, py);
                g.pose().scale(s, s);

                // from here on, coordinates are local (0,0 = top-left of the box)
                if (cfg.showBackground) {
                    int alpha = Math.round(cfg.backgroundOpacity * 2.55f) & 0xFF;
                    int bg = (alpha << 24) | (ScoutConfig.color(cfg.backgroundColor, 0xFF000000) & 0x00FFFFFF);
                    g.fill(0, 0, bw, bh, bg);
                }

                int accentColor = ScoutConfig.color(cfg.accentColor, 0xFFFFD866);
                int t = cfg.accentThickness;
                switch (cfg.accent) {
                    case LEFT -> g.fill(0, 0, t, bh, accentColor);
                    case TOP -> g.fill(0, 0, bw, t, accentColor);
                    case BOTTOM -> g.fill(0, bh - t, bw, bh, accentColor);
                    case BORDER -> {
                        g.fill(0, 0, bw, t, accentColor);
                        g.fill(0, bh - t, bw, bh, accentColor);
                        g.fill(0, 0, t, bh, accentColor);
                        g.fill(bw - t, 0, bw, bh, accentColor);
                    }
                    default -> { }
                }

                int tx = pad + (cfg.accent == ScoutConfig.Accent.LEFT ? cfg.accentThickness : 0);
                int ty = pad + (cfg.accent == ScoutConfig.Accent.TOP ? cfg.accentThickness : 0);
                for (Line l : lines) {
                    g.text(font, l.text, tx, ty, l.color, cfg.textShadow);
                    ty += lh;
                }
            } finally {
                g.pose().popMatrix();
            }
        } catch (Throwable t) {
            failed = true; // render error -> disable the HUD instead of crashing the game
            StructureScoutClient.LOG.error("HUD render failed, overlay disabled until restart", t);
        }
    }
}
