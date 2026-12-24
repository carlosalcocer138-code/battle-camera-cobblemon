package dev.cbc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/cbc.json. La tecla R se cambia en Opciones > Controles (es la de Cobblemon). */
public final class ModConfig {
    public boolean cutInWildBattles = true;
    public boolean cutInTrainerBattles = true;

    public double introSeconds = 1.2;
    public double introDistance = 3.0;
    public double introHeight = 0.4;
    public double introSideAngleDegrees = 12;

    public double behindDistance = 2.8;
    public double behindHeight = 1.2;
    public double shoulderOffset = 0.7;
    /** 0 = corte seco. */
    public double transitionSeconds = 0;

    public boolean orbitOnCobblemonKey = true;
    public double orbitMinRadius = 2;
    public double orbitMaxRadius = 16;
    public double orbitPanSpeed = 5;
    public double orbitMaxPan = 8;

    public boolean hidePlayerModel = true;

    private static ModConfig instance = new ModConfig();

    public static ModConfig get() {
        return instance;
    }

    public static void load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path file = FabricLoader.getInstance().getConfigDir().resolve("cbc.json");
        try {
            if (Files.exists(file)) {
                ModConfig read = gson.fromJson(Files.readString(file), ModConfig.class);
                if (read != null) instance = read;
            }
            Files.writeString(file, gson.toJson(instance));
        } catch (IOException | RuntimeException e) {
            // Un JSON mal escrito no debe tirar el juego, ni sobrescribirse.
            System.err.println("[cbc] No se pudo leer cbc.json: " + e.getMessage());
        }
    }
}
