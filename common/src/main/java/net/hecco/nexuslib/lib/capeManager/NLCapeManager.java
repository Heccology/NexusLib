package net.hecco.nexuslib.lib.capeManager;

import com.mojang.datafixers.util.Pair;
import net.hecco.nexuslib.NexusLib;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

/**
 * The manager for player capes, mainly on the server-side. Syncs capes (Client to and from Server).
 *
 * <p>Mainly assures that people who don't have cape access can't use it.
 * @author Yirmiri (original code from RunicLib), Artyrian
 */
public final class NLCapeManager {
    public static final Component OFF_CAPE = Component.translatable("nexuslib.cape.vanilla");
    public static final Map<String, UUID> UUIDS = Map.ofEntries(
            Map.entry("Dev", UUID.fromString("380df991-f603-344c-a090-369bad2a924a")),
            Map.entry("Yirmiri", UUID.fromString("1cedf927-5c8f-4650-95e9-808fc8f94d00")),
            Map.entry("TheHecco", UUID.fromString("bc56b2c8-9ef8-4532-b045-00f44804bca4")),
            Map.entry("_Artyrian", UUID.fromString("774e37fc-1ca4-4156-827e-661afa24cb56")),
            Map.entry("arid_lizzy", UUID.fromString("d1dac9fe-3ef0-4ea8-997b-b7cdd6a92131")),
            Map.entry("SirPancakess", UUID.fromString("4d5b5fa4-684c-4c3a-8154-a8ad8f13fcd4")),
            Map.entry("Diemond_Player", UUID.fromString("32290fa8-77ed-4794-9cba-25c09e7f4e1d")),
            Map.entry("WorkGoblin", UUID.fromString("385f22c1-4661-4982-b024-80996b0edbc5")),
            Map.entry("Stellari_", UUID.fromString("9778ff53-d83d-4233-8fa6-8aab7b89c4c0")),
            Map.entry("wool___", UUID.fromString("64f0361c-a7a8-43ec-83c4-378f8e28702c")),
            Map.entry("STRANGEPARTYZ", UUID.fromString("fc3f8da9-57d6-42df-a12c-34c3cb543d46")),
            Map.entry("Lucifer_Starrr", UUID.fromString("b110eaf9-60c1-4427-9a99-950dadceec08")),
            Map.entry("JuliyJuliusMC", UUID.fromString("af5c5305-b430-43ac-8d64-117e469faf05")),
            Map.entry("Felixe_", UUID.fromString("bea56b09-adb3-4da8-831a-0016b56319a7")),
            Map.entry("cwdotpng", UUID.fromString("512751b0-481a-471d-85b7-9bfba10a016d")),
            Map.entry("PMania", UUID.fromString("ea114f80-3cec-4abb-b904-0d20716cb2d4")),
            Map.entry("AbysswalkerDeno", UUID.fromString("3562ab33-f01b-4801-aab5-807f3750ded1")),
            Map.entry("AleXsander69", UUID.fromString("c1be3aa5-e9e6-42c0-a47d-f981f4cb63e4")),
            Map.entry("StarlitStelle", UUID.fromString("1fb0ecbd-2000-4f00-aa65-002c1ccedef7")),
            Map.entry("Hyperforg", UUID.fromString("5cc8b9ad-b10e-4a5d-9ae8-33247502497d")),
            Map.entry("ClephLeSDF", UUID.fromString("7809cf0d-23c1-47e9-a366-9b023cae1583")),
            Map.entry("kemiu", UUID.fromString("f1ec4cf4-584e-4b5b-a59a-fcfdf4a8bba1")),
            Map.entry("chlowey_", UUID.fromString("692bc640-c258-4a9c-8a71-bc1e773083ac")),
            Map.entry("Jasdernn", UUID.fromString("2dd03cc0-baff-4998-ade8-db0363d881d1")),
            Map.entry("Silviodozen", UUID.fromString("4c536f4a-80b1-40d7-be0f-bec603e3889d")),
            Map.entry("Kontiolax", UUID.fromString("85cf85df-3c15-40c1-b0fa-390f45e4e6a7")),
            Map.entry("GrayAlex226", UUID.fromString("1e36cd2b-e564-4cc4-90e0-d05d6dc55df8")),
            Map.entry("Mosca__", UUID.fromString("f134adfe-b882-4260-ae14-4282e8fc84a0")),
            Map.entry("EnderKTS", UUID.fromString("f1df9144-dbd9-413b-bd10-1f92f409c622")),
            Map.entry("thenatezi11a", UUID.fromString("64420135-651e-4219-97d0-c2c80eab9046")),
            Map.entry("Derp_gamer22", UUID.fromString("d99f4d54-7301-4952-85a5-f2844ad608d6")),
            Map.entry("cucuber_321", UUID.fromString("aa2f9826-4137-4f77-8817-7bc37d2f0cf7")),
            Map.entry("estarlightp", UUID.fromString("24f93698-b326-4c4d-991d-24c424438a1d")),
            Map.entry("Grae2016", UUID.fromString("054cc975-2e89-4071-b27d-bb955ff48585")),
            Map.entry("Soul_bolt", UUID.fromString("b80e0524-dd94-4246-a611-d4ab81e7647d")),
            Map.entry("Sp71ng", UUID.fromString("f00b7e88-6847-4437-9ca2-a8c367e3f9a3")),
            Map.entry("Simeeow", UUID.fromString("e5f583c3-c3ea-4131-86b8-da100024c035")),
            Map.entry("HatsuneTreeku", UUID.fromString("eed3424a-d3a1-412f-8664-e528da458139")),
            Map.entry("TancrebitPC", UUID.fromString("348bdf55-217e-4b47-80e7-1615172726df")),
            Map.entry("astralverdance", UUID.fromString("08e81c68-0a2f-4625-882b-ddcf3c86e351")),
            Map.entry("FilenameInfinity", UUID.fromString("5a603688-39ea-46e5-a368-529d98c32363")),
            Map.entry("P_Mania", UUID.fromString("ea114f80-3cec-4abb-b904-0d20716cb2d4")),
            Map.entry("LEM0N4643", UUID.fromString("a7727c38-0417-4314-8d31-95b4354a3ced")),
            Map.entry("miloq__", UUID.fromString("83dfce82-3f69-4ae8-b661-4c2e6e0b7f6f")),
            Map.entry("gnorki", UUID.fromString("f1aafe5c-4c4c-4287-9f14-dfda7f51750f")),
            Map.entry("Minecraft_F4N", UUID.fromString("e8bedbca-9ae2-44a1-8bca-1d50e1323bdc")),
            Map.entry("TentenSwift", UUID.fromString("d9a83ea1-d639-4164-8477-77c3c51062c0")),
            Map.entry("AnoKonstella", UUID.fromString("20b286e7-c271-442f-a0b2-ecae09575d30")),
            Map.entry("hatsondogs", UUID.fromString("7d3a5f6e-ac22-43d8-8c9f-863c6f4ded1c")),
            Map.entry("MC_Polaris", UUID.fromString("f09e6351-0b45-4bc8-bc80-48cbc64ad07e")),
            Map.entry("Twisted____", UUID.fromString("f6b643c0-0710-4525-a2b0-5794414a4584"))
            //Map.entry("", UUID.fromString(""))
    );

    private static final List<NLCape> CAPES = new ArrayList<>();
    private static final Map<UUID, Integer> SELECTED = new HashMap<>();

    private static boolean INITED = false;

    public static void initialize() {
        if (INITED) {
            NexusLib.LOGGER.warn("NLCapeManager was already initialized");
            return;
        }
        INITED = true;

        CAPES.add(new NLCape(
                "nexuslib",
                List.of(
                        "Dev",
                        "Yirmiri",
                        "TheHecco",
                        "_Artyrian"
                )
        ));
        CAPES.add(new NLCape(
                "bountifulfares",
                List.of(
                        "Dev",
                        "Yirmiri",
                        "TheHecco",
                        "_Artyrian",
                        "arid_lizzy",
                        "Diemond_Player",
                        "WorkGoblin",
                        "Stellari_",
                        "wool___",
                        "STRANGEPARTYZ",
                        "Lucifer_Starrr",
                        "JuliyJuliusMC",
                        "Felixe_",
                        "kemiu"
                )
        ));
        CAPES.add(new NLCape(
                "bountifulfares_super",
                List.of(
                        "Dev",
                        "Yirmiri",
                        "TheHecco",
                        "_Artyrian",
                        "Diemond_Player"
                )
        ));
        CAPES.add(new NLCape(
                "subterrous",
                List.of(
                        "Dev",
                        "Yirmiri",
                        "TheHecco",
                        "_Artyrian",
                        "SirPancakess",
                        "WorkGoblin",
                        "STRANGEPARTYZ",
                        "JuliyJuliusMC",
                        "cwdotpng",
                        "PMania",
                        "AbysswalkerDeno",
                        "AleXsander69",
                        "StarlitStelle",
                        "Hyperforg",
                        "ClephLeSDF",
                        "kemiu",
                        "chlowey_",
                        "Jasdernn",
                        "Silviodozen",
                        "Kontiolax",
                        "GrayAlex226",
                        "Mosca__",
                        "EnderKTS",
                        "thenatezi11a",
                        "Derp_gamer22",
                        "cucuber_321",
                        "estarlightp",
                        "Grae2016",
                        "Soul_bolt",
                        "Sp71ng",
                        "Simeeow",
                        "HatsuneTreeku",
                        "TancrebitPC",
                        "astralverdance",
                        "FilenameInfinity",
                        "P_Mania",
                        "LEM0N4643",
                        "miloq__",
                        "gnorki",
                        "Minecraft_F4N",
                        "TentenSwift",
                        "AnoKonstella",
                        "MC_Polaris",
                        "Twisted____"
                )
        ));
        CAPES.add(new NLCape(
                "subterrous_1_0",
                List.of(
                        "Dev",
                        "Yirmiri",
                        "TheHecco",
                        "_Artyrian",
                        "SirPancakess",
                        "WorkGoblin",
                        "STRANGEPARTYZ",
                        "JuliyJuliusMC",
                        "PMania",
                        "AbysswalkerDeno",
                        "AleXsander69",
                        "StarlitStelle",
                        "Hyperforg",
                        "ClephLeSDF",
                        "kemiu",
                        "chlowey_",
                        "Jasdernn",
                        "Silviodozen",
                        "GrayAlex226",
                        "Mosca__",
                        "Derp_gamer22",
                        "cucuber_321",
                        "Grae2016",
                        "Soul_bolt",
                        "Sp71ng",
                        "HatsuneTreeku",
                        "TancrebitPC",
                        "astralverdance",
                        "FilenameInfinity",
                        "P_Mania",
                        "LEM0N4643",
                        "miloq__",
                        "gnorki",
                        "Minecraft_F4N",
                        "TentenSwift",
                        "AnoKonstella",
                        "MC_Polaris",
                        "Twisted____"
                )
        ));
        CAPES.add(new NLCape(
                "subterrous_super",
                List.of(
                        "Dev",
                        "Yirmiri",
                        "TheHecco",
                        "_Artyrian",
                        "SirPancakess"
                )
        ));
        CAPES.add(new NLCape(
                "feldspar",
                List.of(
                        "Dev",
                        "Yirmiri",
                        "_Artyrian",
                        "arid_lizzy",
                        "Diemond_Player"
                )
        ));
    }

    /////////////////////////////////////////////////////////////

    /**
     * Syncs the player's data into the UUID system.
     */
    public static void sync(UUID uuid, String string) {
        if (string.isEmpty()) {
            SELECTED.put(uuid, -1);
            return;
        }

        NLCape cape = getAssociatedCape(string);
        int setTo = (cape.userIsWorthy(uuid)) ? CAPES.indexOf(cape) : -1;
        directIDSet(uuid, setTo);
    }

    /**
     * Frees the UUID from the UUID system.
     */
    public static void free(UUID uuid) {
        SELECTED.remove(uuid);
    }

    public static void directIDSet(UUID uuid, int id) {
        SELECTED.put(uuid, id);
    }

    /////////////////////////////////////////////////////////////

    public static NLCape getAssociatedCape(int id) {
        if (id >= CAPES.size() || id < 0) return null;
        else return CAPES.get(id);
    }

    public static NLCape getAssociatedCape(String id) {
        int maxSize = CAPES.size();
        NLCape pointer;
        int setTo = -1;
        for (int i = 0; i < maxSize; i++) {
            pointer = getAssociatedCape(i);
            if (pointer.getCapeName().equals(id)) return pointer;
        }
        return null;
    }
    public static Pair<String, Component> getNextCapeNotInGame(String id, UUID uuid) {
        int maxSize = CAPES.size();

        String idname = "";
        Component cmpnt = OFF_CAPE;

        NLCape pointer;
        int pntrID = -1;
        for (int i = 0; i < maxSize; i++)
        {
            pointer = getAssociatedCape(i);

            if (pntrID > -1 || id.isEmpty()) {
                if (i > pntrID && pointer.userIsWorthy(uuid)) {
                    idname = pointer.getCapeName();
                    cmpnt = Component.translatable(pointer.getComponentID());
                    break;
                }
            }
            else {
                if (pointer.getCapeName().equals(id)) pntrID = i;
            }
        }

        return Pair.of(idname, cmpnt);
    }

    /////////////////////////////////////////////////////////////

    public static int getAssociatedOrdinal(UUID uuid) {
        if (!SELECTED.containsKey(uuid)) throw new NoSuchElementException("The player UUID is not in the list");
        return SELECTED.getOrDefault(uuid, -1);
    }

    public static ResourceLocation fetchCape(UUID uuid) {
        if (!SELECTED.containsKey(uuid)) return null;

        int id = getAssociatedOrdinal(uuid);
        if (id < 0 || id >= CAPES.size()) return null;

        NLCape cape = CAPES.get(id);
        return cape.getTexture();
    }

    public static String next(UUID uuid) {
        int id = getAssociatedOrdinal(uuid);

        int maxSize = CAPES.size();
        NLCape pointer;
        int setTo = -1;
        String ret = "";
        for (int i = 0; i < maxSize; i++) {
            if (i <= id) continue;

            pointer = getAssociatedCape(i);
            if (pointer.userIsWorthy(uuid)) {
                setTo = i;
                ret = pointer.getCapeName();
                break;
            }
        }

        SELECTED.put(uuid, setTo);
        return ret;
    }

    public static Component getSelectedName(UUID uuid) {
        int id = getAssociatedOrdinal(uuid);
        if (id < 0 || id >= CAPES.size()) return OFF_CAPE;

        NLCape texture = getAssociatedCape(id);
        return Component.translatable(texture.getComponentID());
    }

    /////////////////////////////////////////////////////////////

    public static String getFirstApplicableCape(UUID uuid) {
        if (!NLCapeManager.UUIDS.values().contains(uuid) || uuid.equals(NLCapeManager.UUIDS.get("Yirmiri"))) return "";

        int maxSize = CAPES.size();
        NLCape pointer;
        String ret = "";
        for (int i = 0; i < maxSize; i++) {
            pointer = getAssociatedCape(i);
            if (pointer.userIsWorthy(uuid)) {
                ret = pointer.getCapeName();
                break;
            }
        }

        return ret;
    }

    public static String toClientID(UUID uuid) {
        int id = getAssociatedOrdinal(uuid);
        if (id < 0 || id >= CAPES.size()) return "";

        NLCape texture = getAssociatedCape(id);
        return texture.getCapeName();
    }
}