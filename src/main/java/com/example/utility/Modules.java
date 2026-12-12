package com.example.utility;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Modules {
    // --- funkcje ---
    public static boolean noPush = false;
    public static boolean noPlaceDelay = false;
    public static boolean tracers = false;
    public static boolean nametags = false;
    public static boolean toggleSprint = false;
    public static boolean sprintActive = false; // aktualny stan "sprint wciśnięty na stałe" (nie zapisywany)

    // --- HUD ---
    public static boolean hud = true;       // lista modułów (prawy górny róg)
    public static boolean hudList = true;
    public static boolean hudFps = true;    // FPS (lewy górny róg)
    public static boolean hudCoords = true; // XYZ (lewy górny róg)
    public static double hudX = 4;          // pozycja bloku FPS/XYZ
    public static double hudY = 4;
    public static double listRight = 4;     // odległość listy modułów od prawej krawędzi
    public static double listY = 4;
    public static double hudScale = 1.0;

    // --- tracery: 0 = gracze, 1 = moby (wrogie), 2 = inne (zwierzęta itp.) ---
    public static final boolean[] tracerTargets = {true, false, false};
    public static final int[] tracerColors = {0xFF5555, 0xFFAA00, 0x55FF55};
    public static double tracerMaxDist = 128;
    public static double tracerWidth = 1.5;
    public static double tracerOpacity = 100; // %
    public static boolean tracerFromBottom = false;

    // --- nametagi ---
    public static double nametagScale = 1.0;
    public static double nametagMaxDist = 128;
    public static boolean ntItems = true;
    public static boolean ntEnchants = true;
    public static boolean ntHealth = true;
    public static boolean ntBackground = true;
    public static boolean ntSet = true;
    public static boolean ntScaleDist = true;
    public static boolean ntPing = true;
    public static boolean ntDistance = true;

    private Modules() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("utilitymod.properties");
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("noPush", String.valueOf(noPush));
        p.setProperty("noPlaceDelay", String.valueOf(noPlaceDelay));
        p.setProperty("tracers", String.valueOf(tracers));
        p.setProperty("nametags", String.valueOf(nametags));
        p.setProperty("toggleSprint", String.valueOf(toggleSprint));
        p.setProperty("hud", String.valueOf(hud));
        p.setProperty("hudCoords", String.valueOf(hudCoords));
        p.setProperty("hudList", String.valueOf(hudList));
        p.setProperty("hudFps", String.valueOf(hudFps));
        p.setProperty("listRight", String.valueOf(listRight));
        p.setProperty("listY", String.valueOf(listY));
        p.setProperty("ntPing", String.valueOf(ntPing));
        p.setProperty("ntScaleDist", String.valueOf(ntScaleDist));
        p.setProperty("ntDistance", String.valueOf(ntDistance));
        p.setProperty("hudX", String.valueOf(hudX));
        p.setProperty("hudY", String.valueOf(hudY));
        p.setProperty("hudScale", String.valueOf(hudScale));
        for (int i = 0; i < 3; i++) {
            p.setProperty("tracerTarget" + i, String.valueOf(tracerTargets[i]));
            p.setProperty("tracerColor" + i, String.valueOf(tracerColors[i]));
        }
        p.setProperty("tracerMaxDist", String.valueOf(tracerMaxDist));
        p.setProperty("tracerWidth", String.valueOf(tracerWidth));
        p.setProperty("tracerOpacity", String.valueOf(tracerOpacity));
        p.setProperty("tracerFromBottom", String.valueOf(tracerFromBottom));
        p.setProperty("nametagScale", String.valueOf(nametagScale));
        p.setProperty("nametagMaxDist", String.valueOf(nametagMaxDist));
        p.setProperty("ntItems", String.valueOf(ntItems));
        p.setProperty("ntEnchants", String.valueOf(ntEnchants));
        p.setProperty("ntHealth", String.valueOf(ntHealth));
        p.setProperty("ntBackground", String.valueOf(ntBackground));
        p.setProperty("ntSet", String.valueOf(ntSet));
        try (var out = Files.newOutputStream(file())) {
            p.store(out, "Utility Mod");
        } catch (IOException ignored) {}
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (var in = Files.newInputStream(f)) {
            Properties p = new Properties();
            p.load(in);
            noPush = b(p, "noPush", noPush);
            noPlaceDelay = b(p, "noPlaceDelay", noPlaceDelay);
            tracers = b(p, "tracers", tracers);
            nametags = b(p, "nametags", nametags);
            toggleSprint = b(p, "toggleSprint", toggleSprint);
            hud = b(p, "hud", hud);
            hudCoords = b(p, "hudCoords", hudCoords);
            hudList = b(p, "hudList", hudList);
            hudFps = b(p, "hudFps", hudFps);
            listRight = d(p, "listRight", listRight);
            listY = d(p, "listY", listY);
            ntPing = b(p, "ntPing", ntPing);
            ntScaleDist = b(p, "ntScaleDist", ntScaleDist);
            ntDistance = b(p, "ntDistance", ntDistance);
            hudX = d(p, "hudX", hudX);
            hudY = d(p, "hudY", hudY);
            hudScale = d(p, "hudScale", hudScale);
            for (int i = 0; i < 3; i++) {
                tracerTargets[i] = b(p, "tracerTarget" + i, tracerTargets[i]);
                tracerColors[i] = (int) d(p, "tracerColor" + i, tracerColors[i]) & 0xFFFFFF;
            }
            tracerMaxDist = d(p, "tracerMaxDist", tracerMaxDist);
            tracerWidth = d(p, "tracerWidth", tracerWidth);
            tracerOpacity = d(p, "tracerOpacity", tracerOpacity);
            tracerFromBottom = b(p, "tracerFromBottom", tracerFromBottom);
            nametagScale = d(p, "nametagScale", nametagScale);
            nametagMaxDist = d(p, "nametagMaxDist", nametagMaxDist);
            ntItems = b(p, "ntItems", ntItems);
            ntEnchants = b(p, "ntEnchants", ntEnchants);
            ntHealth = b(p, "ntHealth", ntHealth);
            ntBackground = b(p, "ntBackground", ntBackground);
            ntSet = b(p, "ntSet", ntSet);
        } catch (Exception ignored) {}
    }

    private static boolean b(Properties p, String k, boolean def) {
        String v = p.getProperty(k);
        return v == null ? def : Boolean.parseBoolean(v);
    }

    private static double d(Properties p, String k, double def) {
        String v = p.getProperty(k);
        return v == null ? def : Double.parseDouble(v);
    }
}
