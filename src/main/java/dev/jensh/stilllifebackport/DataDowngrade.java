package dev.jensh.stilllifebackport;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

/** Rewrites registry JSON written for Minecraft 1.21.5 and newer into the layout 1.21.1 reads. */
public final class DataDowngrade {
    private DataDowngrade() {
    }

    public static JsonElement apply(ResourceKey<?> key, JsonElement json) {
        if (!json.isJsonObject()) return json;
        JsonObject object = json.getAsJsonObject();
        if (key.isFor(Registries.BIOME)) biome(object);
        else if (key.isFor(Registries.WOLF_VARIANT)) wolfVariant(object);
        return json;
    }

    /** Since 1.21.2 a biome lists its carvers directly; 1.21.1 wants them under the "air" generation step. */
    static void biome(JsonObject biome) {
        JsonElement carvers = biome.get("carvers");
        if (carvers != null && !carvers.isJsonObject()) {
            JsonObject steps = new JsonObject();
            steps.add("air", carvers);
            biome.add("carvers", steps);
        }
        if (biome.has("effects") && biome.get("effects").isJsonObject()) music(biome.getAsJsonObject("effects"));
    }

    /** Since 1.21.4 biome music is a weighted list of tracks; 1.21.1 wants one track, so the heaviest is kept. */
    private static void music(JsonObject effects) {
        JsonElement music = effects.get("music");
        if (music == null || !music.isJsonArray()) return;
        JsonElement best = null;
        int bestWeight = Integer.MIN_VALUE;
        for (JsonElement entry : music.getAsJsonArray()) {
            if (!entry.isJsonObject() || !entry.getAsJsonObject().has("data")) continue;
            JsonElement weight = entry.getAsJsonObject().get("weight");
            int value = weight != null && weight.isJsonPrimitive() ? weight.getAsInt() : 1;
            if (value > bestWeight) {
                bestWeight = value;
                best = entry.getAsJsonObject().get("data");
            }
        }
        if (best == null) effects.remove("music");
        else effects.add("music", best);
    }

    /** Since 1.21.5 a wolf variant has "assets" and "spawn_conditions"; 1.21.1 wants three textures and a biome set. */
    static void wolfVariant(JsonObject variant) {
        if (variant.has("wild_texture") || !variant.has("assets") || !variant.get("assets").isJsonObject()) return;
        JsonObject assets = variant.getAsJsonObject("assets");
        for (String kind : new String[] {"wild", "tame", "angry"}) {
            if (assets.has(kind)) variant.add(kind + "_texture", assets.get(kind));
        }
        if (!variant.has("biomes")) variant.add("biomes", spawnBiomes(variant.get("spawn_conditions")));
    }

    private static JsonElement spawnBiomes(JsonElement conditions) {
        JsonArray ids = new JsonArray();
        if (conditions == null || !conditions.isJsonArray()) return ids;
        for (JsonElement entry : conditions.getAsJsonArray()) {
            if (!entry.isJsonObject() || !entry.getAsJsonObject().has("condition")) continue;
            JsonElement condition = entry.getAsJsonObject().get("condition");
            if (!condition.isJsonObject()) continue;
            JsonElement biomes = condition.getAsJsonObject().get("biomes");
            if (biomes == null) continue;
            // A tag cannot be mixed into a list, so the first tag found decides the whole set.
            if (biomes.isJsonPrimitive() && biomes.getAsString().startsWith("#")) return biomes;
            if (biomes.isJsonPrimitive()) ids.add(biomes);
            else if (biomes.isJsonArray()) ids.addAll(biomes.getAsJsonArray());
        }
        return ids;
    }
}
