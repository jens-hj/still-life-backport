package dev.jensh.stilllifebackport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class DataDowngradeTest {
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    @Test
    void carverListMovesUnderTheAirStep() {
        JsonObject biome = json("{'carvers':['minecraft:cave','minecraft:canyon']}");
        DataDowngrade.biome(biome);
        assertEquals(json("{'carvers':{'air':['minecraft:cave','minecraft:canyon']}}"), biome);
    }

    @Test
    void oldCarverLayoutIsLeftAlone() {
        JsonObject biome = json("{'carvers':{'air':['minecraft:cave']},'effects':{'music':{'sound':'a'}}}");
        JsonObject before = biome.deepCopy();
        DataDowngrade.biome(biome);
        assertEquals(before, biome);
    }

    @Test
    void heaviestMusicTrackIsKept() {
        JsonObject biome = json("{'effects':{'music':[{'data':{'sound':'quiet'},'weight':1},{'data':{'sound':'loud'},'weight':3}]}}");
        DataDowngrade.biome(biome);
        assertEquals(json("{'effects':{'music':{'sound':'loud'}}}"), biome);
    }

    @Test
    void emptyMusicListIsDropped() {
        JsonObject biome = json("{'effects':{'music':[],'sky_color':1}}");
        DataDowngrade.biome(biome);
        assertEquals(json("{'effects':{'sky_color':1}}"), biome);
    }

    @Test
    void wolfVariantGetsTexturesAndBiomeTag() {
        JsonObject variant = json("{'assets':{'wild':'w','tame':'t','angry':'a'},"
            + "'spawn_conditions':[{'condition':{'type':'minecraft:biome','biomes':'#still_life:wolf_variant/ashen'},'priority':1}]}");
        DataDowngrade.wolfVariant(variant);
        assertEquals("w", variant.get("wild_texture").getAsString());
        assertEquals("t", variant.get("tame_texture").getAsString());
        assertEquals("a", variant.get("angry_texture").getAsString());
        assertEquals("#still_life:wolf_variant/ashen", variant.get("biomes").getAsString());
    }

    @Test
    void wolfVariantWithoutBiomeConditionSpawnsNowhereByItself() {
        JsonObject variant = json("{'assets':{'wild':'w','tame':'t','angry':'a'},'spawn_conditions':[{'priority':0}]}");
        DataDowngrade.wolfVariant(variant);
        assertEquals(0, variant.getAsJsonArray("biomes").size());
    }

    @Test
    void wolfVariantBiomeListsAreMerged() {
        JsonObject variant = json("{'assets':{'wild':'w','tame':'t','angry':'a'},'spawn_conditions':["
            + "{'condition':{'type':'minecraft:biome','biomes':'minecraft:taiga'},'priority':1},"
            + "{'condition':{'type':'minecraft:biome','biomes':['minecraft:grove','minecraft:forest']},'priority':1}]}");
        DataDowngrade.wolfVariant(variant);
        assertEquals(JsonParser.parseString("['minecraft:taiga','minecraft:grove','minecraft:forest']"), variant.get("biomes"));
    }
}
