package dev.jensh.stilllifebackport.test;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Audits the world a dedicated server generated with Still Life, writes the result and stops the server. */
@Mod("still_life_backport_test")
public final class Probe {
    /** Blocks that only exist on 1.21.1 through VanillaBackport; finding them proves the newer features placed. */
    private static final Set<String> WATCHED = Set.of(
        "minecraft:leaf_litter", "minecraft:wildflowers", "minecraft:bush", "minecraft:firefly_bush",
        "minecraft:short_dry_grass", "minecraft:tall_dry_grass", "minecraft:cactus_flower",
        "minecraft:pale_oak_log", "minecraft:pale_oak_leaves", "minecraft:pale_moss_block",
        "minecraft:pale_moss_carpet", "minecraft:pale_hanging_moss", "minecraft:creaking_heart");

    private static final List<String> lines = new ArrayList<>();
    private static final ArrayDeque<Map.Entry<String, long[]>> pending = new ArrayDeque<>();
    private static final TreeMap<String, Integer> blocks = new TreeMap<>();
    private static boolean started;
    private static int generated;
    private static int failed;

    public Probe() {
        if (!Boolean.getBoolean("still_life_backport.probe")) return;
        NeoForge.EVENT_BUS.addListener(Probe::sample);
        NeoForge.EVENT_BUS.addListener(Probe::generate);
    }

    private static void sample(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        try {
            var biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
            lines.add("registered_still_life_biomes="
                + biomes.keySet().stream().filter(id -> id.getNamespace().equals("still_life")).count());
            ServerLevel overworld = server.overworld();
            var sampler = overworld.getChunkSource().randomState().sampler();
            var source = overworld.getChunkSource().getGenerator().getBiomeSource();
            TreeMap<String, Integer> seen = new TreeMap<>();
            TreeMap<String, long[]> where = new TreeMap<>();
            for (int x = -40000; x <= 40000; x += 500) {
                for (int z = -40000; z <= 40000; z += 500) {
                    Holder<Biome> biome = source.getNoiseBiome(x >> 2, 80 >> 2, z >> 2, sampler);
                    String id = biome.unwrapKey().map(key -> key.location().toString()).orElse("?");
                    seen.merge(id, 1, Integer::sum);
                    where.putIfAbsent(id, new long[] {x, z});
                }
            }
            lines.add("sampled_biomes=" + seen.size());
            lines.add("sampled_still_life_biomes=" + seen.keySet().stream().filter(id -> id.startsWith("still_life:")).count());
            seen.forEach((id, count) -> lines.add("biome " + id + " " + count));
            int limit = Integer.getInteger("still_life_backport.probe.biomes", Integer.MAX_VALUE);
            where.entrySet().stream().filter(entry -> entry.getKey().startsWith("still_life:")).limit(limit).forEach(pending::add);
            started = true;
        } catch (Throwable problem) {
            lines.add("status=failed " + problem);
            finish(server);
        }
    }

    /** One biome per tick: a 2x2 chunk patch is generated in full, so that biome's features really get placed. */
    private static void generate(ServerTickEvent.Post event) {
        if (!started) return;
        MinecraftServer server = event.getServer();
        Map.Entry<String, long[]> next = pending.poll();
        if (next == null) {
            lines.add("generated_chunks=" + generated);
            lines.add("failed_biomes=" + failed);
            blocks.forEach((id, count) -> lines.add("block " + id + " " + count));
            lines.add(failed == 0 ? "status=ok" : "status=failed generation");
            finish(server);
            return;
        }
        int chunkX = (int) next.getValue()[0] >> 4;
        int chunkZ = (int) next.getValue()[1] >> 4;
        try {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    var chunk = server.overworld().getChunk(chunkX + dx, chunkZ + dz);
                    for (var section : chunk.getSections()) {
                        if (section.hasOnlyAir()) continue;
                        section.getStates().count((state, count) -> {
                            String block = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                            if (WATCHED.contains(block)) blocks.merge(block, count, Integer::sum);
                            // Dynamic Trees and its add-ons, when present: one total per mod.
                            else if (block.startsWith("dt") || block.startsWith("dynamictrees")) {
                                blocks.merge(block.substring(0, block.indexOf(':')) + ":*", count, Integer::sum);
                            }
                        });
                    }
                    generated++;
                }
            }
        } catch (Throwable problem) {
            failed++;
            Throwable root = problem;
            while (root.getCause() != null) root = root.getCause();
            lines.add("generation_failed " + next.getKey() + " " + root);
        }
    }

    private static void finish(MinecraftServer server) {
        started = false;
        try {
            Files.write(server.getServerDirectory().resolve("probe-result.txt"), lines);
        } catch (IOException ignored) {
        }
        server.halt(false);
    }
}
