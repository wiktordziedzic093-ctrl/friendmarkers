package pl.friendmarkers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("friendmarkers.json");
    public static Config INSTANCE = load();

    public List<String> friends = new ArrayList<>();
    public boolean markers = true;
    public boolean stats = true;
    public boolean edge = true;

    public boolean isFriend(String name) {
        return friends.stream().anyMatch(name::equalsIgnoreCase);
    }

    public void add(String name) {
        if (name.matches("[A-Za-z0-9_.]{1,17}") && !isFriend(name)) {
            friends.add(name);
            save();
        }
    }

    public void remove(String name) {
        friends.removeIf(name::equalsIgnoreCase);
        save();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[FriendMarkers] Nie zapisano configu: " + e);
        }
    }

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null && c.friends != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[FriendMarkers] Zly plik configu: " + e);
        }
        return new Config();
    }
}
