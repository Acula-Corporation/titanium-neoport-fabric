package com.acula.neoport.mixin;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.GsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Supports the {@code remove} list in tag files, which takes entries out that were added by other files or tags. */
@Mixin(TagLoader.class)
public abstract class TagLoaderMixin<T> {
    @Unique
    private final Set<TagLoader.EntryWithSource> neoport$removals = Collections.newSetFromMap(new IdentityHashMap<>());

    @Inject(method = "load", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", shift = At.Shift.AFTER))
    private void neoport$readRemovals(ResourceManager resources, CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> cir, @Local JsonElement json, @Local Resource resource, @Local List<TagLoader.EntryWithSource> entries) {
        if (!json.isJsonObject() || !json.getAsJsonObject().has("remove")) return;
        JsonArray removals = GsonHelper.getAsJsonArray(json.getAsJsonObject(), "remove");
        for (JsonElement removal : removals) {
            String id = removal.isJsonObject() ? GsonHelper.getAsString(removal.getAsJsonObject(), "id") : removal.getAsString();
            TagEntry entry = id.startsWith("#") ? TagEntry.optionalTag(ResourceLocation.parse(id.substring(1))) : TagEntry.optionalElement(ResourceLocation.parse(id));
            TagLoader.EntryWithSource entryWithSource = new TagLoader.EntryWithSource(entry, resource.sourcePackId());
            this.neoport$removals.add(entryWithSource);
            entries.add(entryWithSource);
        }
    }

    @Inject(method = "build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/List;)Lcom/mojang/datafixers/util/Either;", at = @At("HEAD"), cancellable = true)
    private void neoport$buildWithRemovals(TagEntry.Lookup<T> lookup, List<TagLoader.EntryWithSource> entries, CallbackInfoReturnable<Either<Collection<TagLoader.EntryWithSource>, Collection<T>>> cir) {
        if (this.neoport$removals.isEmpty() || entries.stream().noneMatch(this.neoport$removals::contains)) return;
        Set<T> values = new LinkedHashSet<>();
        List<TagLoader.EntryWithSource> missing = new ArrayList<>();
        for (TagLoader.EntryWithSource entry : entries) {
            boolean remove = this.neoport$removals.contains(entry);
            if (!entry.entry().build(lookup, remove ? values::remove : values::add)) missing.add(entry);
        }
        cir.setReturnValue(missing.isEmpty() ? Either.right(List.copyOf(values)) : Either.left(missing));
    }
}
