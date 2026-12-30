package pl.friendmarkers;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class MarkerHud {
    private static final int CYAN = 0xFF55FFFF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full");
    private static final Identifier ARMOR = Identifier.withDefaultNamespace("hud/armor_full");

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Config cfg = Config.INSTANCE;
        if (!cfg.markers || mc.player == null || mc.level == null || mc.options.hideGui) return;

        float pt = delta.getGameTimeDeltaPartialTick(true);
        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 camPos = cam.position();

        double yaw = Math.toRadians(cam.yRot());
        double pitch = Math.toRadians(cam.xRot());
        Vec3 forward = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 up = right.cross(forward);

        double fov = mc.options.fov().get() * mc.player.getFieldOfViewModifier(
                mc.options.getCameraType().isFirstPerson(), mc.options.fovEffectScale().get().floatValue());
        int w = g.guiWidth(), h = g.guiHeight();
        double focal = (h / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);

        for (AbstractClientPlayer p : mc.level.players()) {
            if (p == mc.player || !cfg.isFriend(p.getGameProfile().name())) continue;

            Vec3 d = p.getPosition(pt).add(0, p.getBbHeight() + 0.5, 0).subtract(camPos);
            double depth = d.dot(forward);
            double x = d.dot(right), y = d.dot(up);
            double sx = w / 2.0 + x / Math.max(depth, 0.05) * focal;
            double sy = h / 2.0 - y / Math.max(depth, 0.05) * focal;

            boolean off = depth <= 0.05 || sx < 0 || sx > w || sy < 0 || sy > h;
            if (off) {
                if (!cfg.edge) continue;
                if (depth <= 0.05) { // za plecami: przyklej do boku ekranu
                    sx = x >= 0 ? w : 0;
                    sy = h / 2.0;
                }
            }
            int px = Mth.clamp((int) Math.round(sx), 24, Math.max(24, w - 48));
            int py = Mth.clamp((int) Math.round(sy), 56, Math.max(56, h - 8));
            draw(g, mc, p, px, py, (int) Math.round(mc.player.getPosition(pt).distanceTo(p.getPosition(pt))));
        }
    }

    /** (x, y) to czubek trojkata pod glowa. */
    private static void draw(GuiGraphics g, Minecraft mc, AbstractClientPlayer p, int x, int y, int meters) {
        // trojkat
        for (int i = 0; i < 5; i++) g.fill(x - 4 + i, y - 5 + i, x + 5 - i, y - 4 + i, CYAN);

        // glowa w ramce
        int top = y - 30;
        g.fill(x - 12, top, x + 12, top + 24, 0xFF000000);
        g.fill(x - 11, top + 1, x + 11, top + 23, CYAN);
        PlayerFaceRenderer.draw(g, p.getSkin(), x - 10, top + 2, 20);

        if (Config.INSTANCE.stats) {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, HEART, x + 15, top + 2, 9, 9);
            g.drawString(mc.font, String.valueOf(Mth.ceil(p.getHealth())), x + 26, top + 3, WHITE, true);
            g.blitSprite(RenderPipelines.GUI_TEXTURED, ARMOR, x + 15, top + 13, 9, 9);
            g.drawString(mc.font, String.valueOf(p.getArmorValue()), x + 26, top + 14, WHITE, true);
        }

        big(g, mc, meters + "m", x, top - 11, 1.2f, WHITE);
        big(g, mc, p.getGameProfile().name(), x, top - 23, 1.2f, CYAN);
    }

    private static void big(GuiGraphics g, Minecraft mc, String text, int x, int y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(mc.font, text, -mc.font.width(text) / 2, 0, color, true);
        g.pose().popMatrix();
    }
}
