package de.maxhenkel.voicechat.resourcepacks;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.maxhenkel.voicechat.Voicechat;
import net.minecraft.resources.IResourcePack;
import net.minecraft.resources.ResourcePackType;
import net.minecraft.resources.data.IMetadataSectionSerializer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.function.Predicate;

public class VoiceChatResourcePack implements IResourcePack {

    protected String path;
    protected ITextComponent name;

    public VoiceChatResourcePack(String path, ITextComponent name) {
        this.path = path;
        this.name = name;
    }

    private InputStream get(String name) {
        return Voicechat.class.getResourceAsStream("/packs/" + path + "/" + name);
    }

    private InputStream getAsset(String name) {
        return Voicechat.class.getResourceAsStream("/packs/" + path + "/assets/" + Voicechat.MODID + "/" + name);
    }

    @Override
    public InputStream getRootResourceStream(String name) throws IOException {
        InputStream in = get(name);
        if (in == null) {
            throw new FileNotFoundException(name);
        }
        return in;
    }

    @Override
    public InputStream getResourceStream(ResourcePackType type, ResourceLocation location) throws IOException {
        if (!location.getNamespace().equals(Voicechat.MODID)) {
            throw new FileNotFoundException(location.toString());
        }
        InputStream in = getAsset(location.getPath());
        if (in == null) {
            throw new FileNotFoundException(location.toString());
        }
        return in;
    }

    @Override
    public Collection<ResourceLocation> getAllResourceLocations(ResourcePackType type, String namespace, int maxDepth, Predicate<String> predicate) {
        return Collections.emptyList();
    }

    @Override
    public boolean resourceExists(ResourcePackType type, ResourceLocation location) {
        return location.getNamespace().equals(Voicechat.MODID) && getAsset(location.getPath()) != null;
    }

    @Override
    public Set<String> getResourceNamespaces(ResourcePackType type) {
        return ImmutableSet.of(Voicechat.MODID);
    }

    @Override
    public <T> T getMetadata(IMetadataSectionSerializer<T> serializer) throws IOException {
        InputStream in = get("pack.mcmeta");
        if (in == null) {
            throw new FileNotFoundException("pack.mcmeta");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
            return serializer.deserialize(json.getAsJsonObject(serializer.getSectionName()));
        }
    }

    @Override
    public String getName() {
        return name.getFormattedText();
    }

    @Override
    public void close() {
    }
}
