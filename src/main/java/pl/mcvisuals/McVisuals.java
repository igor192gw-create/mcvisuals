package pl.mcvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class McVisuals implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "McVisuals menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "McVisuals"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new MenuScreen());
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> hud(ctx));
        WorldRenderEvents.AFTER_ENTITIES.register(McVisuals::text3d);
        Music.start();
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.INSTANCE.musicHud || mc.options.hudHidden || Music.title.isEmpty()) return;
        String head = (Music.playing ? "▶ " : "|| ") + Music.app;
        String song = mc.textRenderer.trimToWidth(Music.song(), 220);
        int w = Math.max(mc.textRenderer.getWidth(head), mc.textRenderer.getWidth(song)) + 16;
        ctx.fill(6, 6, 6 + w, 36, 0xB0101018);
        ctx.fill(6, 6, 9, 36, Config.color(Config.time(), 1f));
        ctx.drawTextWithShadow(mc.textRenderer, head, 14, 11, 0xFFAAAAAA);
        ctx.drawTextWithShadow(mc.textRenderer, song, 14, 23, 0xFFFFFFFF);
    }

    private static void text3d(WorldRenderContext ctx) {
        Config c = Config.INSTANCE;
        if (!c.textOn || !c.placed || ctx.consumers() == null) return;
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        String s = c.text.replace("{song}", Music.song());
        Vec3d cam = ctx.camera().getPos();
        MatrixStack m = ctx.matrixStack();
        float scale = c.size / 8f;
        m.push();
        m.translate(c.x - cam.x, c.y - cam.y, c.z - cam.z);
        float angle = c.spin ? (System.currentTimeMillis() % 6000) / 6000f * 360f : -c.yaw + 180f;
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));
        float hue = c.rainbow ? Config.time() : c.hue;
        for (int side = 0; side < 2; side++) {
            m.push();
            if (side == 1) m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
            m.scale(scale, -scale, scale);
            // warstwy dają efekt głębi: ciemne z tyłu, jasna z przodu
            for (int i = 0; i <= 6; i++) {
                m.push();
                m.translate(0, 0, i * 0.3f);
                tr.draw(s, -tr.getWidth(s) / 2f, -4, Config.color(hue, i == 6 ? 1f : 0.45f), false,
                        m.peek().getPositionMatrix(), ctx.consumers(), TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);
                m.pop();
            }
            m.pop();
        }
        m.pop();
    }
}
