package pl.mcvisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import java.util.function.*;

public class MenuScreen extends Screen {
    private final Config c = Config.INSTANCE;

    public MenuScreen() { super(Text.literal("McVisuals")); }

    @Override
    protected void init() {
        int l = width / 2 - 155, r = width / 2 + 5, y = height / 2 - 75;

        TextFieldWidget field = new TextFieldWidget(textRenderer, l, y, 310, 20, Text.literal("Tekst 3D"));
        field.setMaxLength(100);
        field.setText(c.text);
        field.setChangedListener(t -> c.text = t);
        addDrawableChild(field);

        toggle(l, y + 25, "Tekst 3D", () -> c.textOn, v -> c.textOn = v);
        addDrawableChild(ButtonWidget.builder(Text.literal("Postaw tekst przede mną"), b -> place())
                .dimensions(r, y + 25, 150, 20).build());
        toggle(l, y + 50, "Tęcza tekstu", () -> c.rainbow, v -> c.rainbow = v);
        toggle(r, y + 50, "Obracanie", () -> c.spin, v -> c.spin = v);
        slider(l, y + 75, "Rozmiar", (c.size - 0.1f) / 1.9f, v -> c.size = 0.1f + v * 1.9f);
        slider(r, y + 75, "Kolor tekstu", c.hue, v -> c.hue = v);
        toggle(l, y + 100, "Własne niebo", () -> c.skyOn, v -> c.skyOn = v);
        toggle(r, y + 100, "Tęczowe niebo", () -> c.skyRainbow, v -> c.skyRainbow = v);
        slider(l, y + 125, "Kolor nieba", c.skyHue, v -> c.skyHue = v);
        slider(r, y + 125, "Jasność nieba", c.skyBright, v -> c.skyBright = v);
        toggle(l, y + 150, "Panel muzyki", () -> c.musicHud, v -> c.musicHud = v);
        addDrawableChild(ButtonWidget.builder(Text.literal("Zapisz i zamknij"), b -> close())
                .dimensions(r, y + 150, 150, 20).build());
    }

    private void place() {
        if (client.player == null) return;
        Vec3d look = Vec3d.fromPolar(0, client.player.getYaw());
        Vec3d p = client.player.getEyePos().add(look.multiply(5));
        c.x = p.x; c.y = p.y + 0.5; c.z = p.z;
        c.yaw = client.player.getYaw();
        c.placed = true;
        c.textOn = true;
        close();
    }

    private void toggle(int x, int y, String name, BooleanSupplier get, Consumer<Boolean> set) {
        Supplier<Text> label = () -> Text.literal(name + (get.getAsBoolean() ? ": §aWŁ" : ": §cWYŁ"));
        addDrawableChild(ButtonWidget.builder(label.get(), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label.get());
        }).dimensions(x, y, 150, 20).build());
    }

    private void slider(int x, int y, String name, float start, Consumer<Float> set) {
        addDrawableChild(new SliderWidget(x, y, 150, 20, Text.empty(), start) {
            { updateMessage(); }
            @Override protected void updateMessage() { setMessage(Text.literal(name + ": " + Math.round(value * 100) + "%")); }
            @Override protected void applyValue() { set.accept((float) value); }
        });
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        int x = width / 2 - 170, y = height / 2 - 108;
        ctx.fill(x, y, x + 340, y + 216, 0xD0101018);
        ctx.fill(x, y, x + 340, y + 3, Config.color(Config.time(), 1f));
        ctx.drawCenteredTextWithShadow(textRenderer, "§lMcVisuals", width / 2, y + 11, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer,
                textRenderer.trimToWidth("♪ " + Music.song(), 310), width / 2, y + 199, 0xFFAAAAAA);
    }

    @Override public void removed() { c.save(); }
    @Override public boolean shouldPause() { return false; }
}
