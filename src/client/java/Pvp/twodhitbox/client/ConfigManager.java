package Pvp.twodhitbox.client;

import Pvp.twodhitbox.client.TwoDHitboxClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ConfigManager {
    // Ładne formatowanie JSON, żeby plik był czytelny dla człowieka
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Automatycznie pobiera ścieżkę do folderu 'config' i tworzy plik twodhitbox.json
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("twodhitbox.json").toFile();

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);

                // Wczytujemy wartości, jeśli istnieją w pliku
                if (json.has("red")) TwoDHitboxClient.red = json.get("red").getAsInt();
                if (json.has("green")) TwoDHitboxClient.green = json.get("green").getAsInt();
                if (json.has("blue")) TwoDHitboxClient.blue = json.get("blue").getAsInt();
                if (json.has("onlyWithF3B")) TwoDHitboxClient.onlyWithF3B = json.get("onlyWithF3B").getAsBoolean();
                if (json.has("fullBox")) TwoDHitboxClient.fullBox = json.get("fullBox").getAsBoolean();

            } catch (Exception e) {
                System.err.println("Nie udało się wczytać configu 2D Hitbox!");
                e.printStackTrace();
            }
        } else {
            // Jeśli plik nie istnieje (pierwsze uruchomienie moda), to go tworzymy
            save();
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("red", TwoDHitboxClient.red);
        json.addProperty("green", TwoDHitboxClient.green);
        json.addProperty("blue", TwoDHitboxClient.blue);
        json.addProperty("onlyWithF3B", TwoDHitboxClient.onlyWithF3B);
        json.addProperty("fullBox", TwoDHitboxClient.fullBox);

        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("Nie udało się zapisać configu 2D Hitbox!");
            e.printStackTrace();
        }
    }
}