package net.hecco.nexuslib.lib.capeManager;

import net.hecco.nexuslib.NexusLib;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * An instance of a cape. Contains its name, translatable pointer, texture location, and a list of allowed UUIDs.
 */
public class NLCape {
    private final List<UUID> allowedUsers;
    private final ResourceLocation texture;
    private final String translatable;
    private final String rawName;

    public NLCape(String name, List<String> users) {
        this.rawName = name;
        this.texture = NexusLib.id("textures/capes/" + name + ".png");
        this.translatable = "nexuslib.cape." + name;

        List<UUID> list = new ArrayList<>();
        for (String usr : users) {
            if (NLCapeManager.UUIDS.containsKey(usr)) list.add(NLCapeManager.UUIDS.get(usr));
        }
        this.allowedUsers = list.stream().toList();
    }

    public ResourceLocation getTexture() { return this.texture; }
    public String getComponentID() { return this.translatable; }
    public String getCapeName() { return this.rawName; }
    public boolean userIsWorthy(UUID uuid) { return this.allowedUsers.contains(uuid); }
}
