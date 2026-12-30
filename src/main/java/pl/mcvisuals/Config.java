package pl.mcvisuals;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.MathHelper;
import java.nio.file.*;

public class Config {
    public String text = "McVisuals | {song}";
    public boolean textOn = true, placed = false, spin = false, rainbow = true;
    public double x, y, z;
    public float yaw, size = 0.3f, hue = 0.75f;
    public boolean musicHud = true;
    public boolean skyOn = true, skyRainbow = false;
    public float skyHue = 0.72f, skyBright = 0.7f;

    public static Config INSTANCE = load();

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("mcvisuals.json"); }

    private static Config load() {
        try {
            Config c = new GsonBuilder().create().fromJson(Files.readString(file()), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) { return new Config(); }
    }

    public void save() {
        try { Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(this)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static float time() { return (System.currentTimeMillis() % 10000) / 10000f; }

    public static int color(float hue, float bright) {
        return 0xFF000000 | MathHelper.hsvToRgb(Math.abs(hue % 1f), 0.75f, bright);
    }

    public int sky(float brightMul) {
        return color(skyRainbow ? time() : skyHue, MathHelper.clamp(skyBright * brightMul, 0f, 1f));
    }
}
