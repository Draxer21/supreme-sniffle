package com.draxer.draxwaypoints.travel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Lista de Portales de ruta del mundo, compartida por todos los jugadores. Se guarda en
 * &lt;mundo&gt;/data/drax_waypoints_portals.json.
 */
public final class PortalRegistry {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<Stored> portals = null;
    private static Path loadedFrom = null;

    private PortalRegistry() {}

    public static final class Stored {
        public String name;
        public String dimension;
        public int x;
        public int y;
        public int z;

        public Stored(String name, String dimension, BlockPos pos) {
            this.name = name;
            this.dimension = dimension;
            this.x = pos.getX();
            this.y = pos.getY();
            this.z = pos.getZ();
        }

        public BlockPos pos() {
            return new BlockPos(this.x, this.y, this.z);
        }

        public boolean is(String dimension, BlockPos pos) {
            return this.dimension.equals(dimension) && this.x == pos.getX() && this.y == pos.getY() && this.z == pos.getZ();
        }

        public PortalPayloads.Entry entry() {
            return new PortalPayloads.Entry(this.name, this.dimension, this.pos());
        }
    }

    private static Path file(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("drax_waypoints_portals.json");
    }

    public static List<Stored> all(MinecraftServer server) {
        Path path = file(server);
        if (portals == null || !path.equals(loadedFrom)) {
            loadedFrom = path;
            portals = new ArrayList<>();
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    List<Stored> read = GSON.fromJson(reader, new TypeToken<List<Stored>>() {}.getType());
                    if (read != null) portals = new ArrayList<>(read);
                } catch (IOException | RuntimeException e) {
                    portals = new ArrayList<>();
                }
            }
        }
        return portals;
    }

    public static void save(MinecraftServer server) {
        Path path = file(server);
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(all(server), writer);
            }
        } catch (IOException ignored) {
        }
    }

    public static Stored find(MinecraftServer server, String dimension, BlockPos pos) {
        for (Stored s : all(server)) if (s.is(dimension, pos)) return s;
        return null;
    }

    /** Registra el portal si no estaba. Devuelve la entrada. */
    public static Stored add(MinecraftServer server, String dimension, BlockPos pos, String name) {
        Stored existing = find(server, dimension, pos);
        if (existing != null) return existing;
        Stored stored = new Stored(name, dimension, pos);
        all(server).add(stored);
        save(server);
        return stored;
    }

    public static void remove(MinecraftServer server, String dimension, BlockPos pos) {
        if (all(server).removeIf(s -> s.is(dimension, pos))) save(server);
    }

    /** Al cerrar el servidor (o cambiar de mundo) se vuelve a leer del disco. */
    public static void reset() {
        portals = null;
        loadedFrom = null;
    }
}
