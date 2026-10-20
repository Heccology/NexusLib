package net.hecco.nexuslib.lib.capeManager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.platform.NLServices;
import net.minecraft.FileUtil;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * The client-side manager for capes. Communicates with the server and attempts to tell it what cape to display on this user.
 *
 * @author Yirmiri (original code from RunicLib), Artyrian
 */
public class NLCapeClientManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static boolean CAPE_WORTHY = true;
    private static boolean INITED = false;
    private static Path FILE;

    private static String CAPE_ID = "";

    public static void initialize() {
        if (INITED) throw new IllegalArgumentException("NLCapeClientManager was already initialized");
        INITED = true;

        UUID uid = Minecraft.getInstance().getUser().getProfileId();
        String uidStr = Minecraft.getInstance().getUser().getProfileId().toString();
        FILE = NLServices.PLATFORM.gameDir().resolve("nexuslib").resolve("capecache").resolve(uidStr + ".nxlb");

        NexusLib.LOGGER.info("Initializing NLCapeClientManager if applicable");

        if (!NLCapeManager.UUIDS.values().contains(uid)) {
            CAPE_WORTHY = false;
            NexusLib.LOGGER.info("Active user isn't allowed to have a cape - ignoring cape manager");
            return;
        }

        boolean loaded = load();
        if (!loaded) {
            CAPE_ID = NLCapeManager.getFirstApplicableCape(uid);
            save();
        }
    }

    /////////////////////////////////////////////////////////////

    public static String capeID() { return CAPE_ID; }
    public static boolean isCapeWorthy() { return CAPE_WORTHY; }

    public static void setCape(String capeID) {
        CAPE_ID = capeID;
        save();
    }

    /////////////////////////////////////////////////////////////

    public static boolean load() {
        try {
            if (FILE.getParent() != null) FileUtil.createDirectoriesSafe(FILE.getParent());
            Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8);

            char[] xmi = new char[64];
            reader.read(xmi);
            String str = String.valueOf(xmi).trim();
            reader.close();

            if (str != null) CAPE_ID = str;
            else return false;
        }
        catch (IOException ignored) {
            NexusLib.LOGGER.error("e", ignored);
            return false;
        }

        return true;
    }

    public static void save() {
        Minecraft minecraft = Minecraft.getInstance();

        try {
            if (FILE.getParent() != null) FileUtil.createDirectoriesSafe(FILE.getParent());
            Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8);
            writer.write(CAPE_ID);
            writer.close();
        }
        catch (IOException ignored) {
        }
    }
}
