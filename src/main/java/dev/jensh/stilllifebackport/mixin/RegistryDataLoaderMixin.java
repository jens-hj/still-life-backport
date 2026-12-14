package dev.jensh.stilllifebackport.mixin;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.jensh.stilllifebackport.DataDowngrade;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RegistryDataLoader.class)
abstract class RegistryDataLoaderMixin {
    @ModifyExpressionValue(method = "loadElementFromResource", at = @At(value = "INVOKE",
        target = "Lcom/google/gson/JsonParser;parseReader(Ljava/io/Reader;)Lcom/google/gson/JsonElement;", remap = false))
    private static JsonElement stillLifeBackport$downgrade(JsonElement json, @Local(argsOnly = true) ResourceKey<?> key) {
        return DataDowngrade.apply(key, json);
    }
}
