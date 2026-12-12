package com.example.utility;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.*;

/** Tracery i nametagi rysowane na ekranie (2D), dzięki temu widać je przez ściany. */
public final class HudRenderer {
    private static Matrix4f projection;

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final EquipmentSlot[] ALL = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private static final Map<String, String> ABBR = new HashMap<>();
    private static final Set<String> SINGLE_LEVEL = Set.of(
            "mending", "silk_touch", "infinity", "flame", "aqua_affinity",
            "binding_curse", "vanishing_curse", "channeling", "multishot");

    static {
        String[][] a = {
                {"protection", "Prot"}, {"fire_protection", "FireP"}, {"blast_protection", "BlastP"},
                {"projectile_protection", "ProjP"}, {"feather_falling", "FF"}, {"respiration", "Resp"},
                {"aqua_affinity", "Aqua"}, {"thorns", "Thorns"}, {"depth_strider", "Depth"},
                {"frost_walker", "Frost"}, {"soul_speed", "Soul"}, {"swift_sneak", "Swift"},
                {"unbreaking", "Unb"}, {"mending", "Mend"}, {"binding_curse", "Bind"},
                {"vanishing_curse", "Van"}, {"sharpness", "Sharp"}, {"smite", "Smite"},
                {"bane_of_arthropods", "Bane"}, {"knockback", "KB"}, {"fire_aspect", "FireA"},
                {"looting", "Loot"}, {"sweeping_edge", "Sweep"}, {"efficiency", "Eff"},
                {"silk_touch", "Silk"}, {"fortune", "Fort"}, {"power", "Power"}, {"punch", "Punch"},
                {"flame", "Flame"}, {"infinity", "Inf"}, {"luck_of_the_sea", "Luck"}, {"lure", "Lure"},
                {"loyalty", "Loyal"}, {"impaling", "Impale"}, {"riptide", "Rip"}, {"channeling", "Chan"},
                {"multishot", "Multi"}, {"quick_charge", "QuickC"}, {"piercing", "Pierce"},
                {"density", "Dens"}, {"breach", "Breach"}, {"wind_burst", "Wind"}
        };
        for (String[] e : a) ABBR.put(e[0], e[1]);
    }

    private HudRenderer() {}

    public static void captureProjection() {
        projection = new Matrix4f(RenderSystem.getProjectionMatrix());
    }

    public static void render(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (projection == null || mc.world == null || mc.player == null) return;
        if (!Modules.tracers && !Modules.nametags) return;

        Camera cam = mc.gameRenderer.getCamera();
        float td = tc.getTickDelta(true);
        Vec3d camPos = cam.getPos();
        Quaternionf inv = cam.getRotation().conjugate(new Quaternionf());
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();

        // 1) tracery
        if (Modules.tracers) {
            float ox = sw / 2f;
            float oy = Modules.tracerFromBottom ? sh : sh / 2f;
            int alpha = (int) (Math.max(0, Math.min(100, Modules.tracerOpacity)) / 100.0 * 255);

            for (Entity e : mc.world.getEntities()) {
                if (!valid(mc, e)) continue;
                int cat = category(e);
                if (!Modules.tracerTargets[cat]) continue;
                if (mc.player.distanceTo(e) > Modules.tracerMaxDist) continue;

                Vec3d pos = e.getLerpedPos(td).add(0, e.getHeight() / 2.0, 0);
                float[] p = project(pos, camPos, inv, sw, sh);
                int argb = (alpha << 24) | Modules.tracerColors[cat];
                drawLine(ctx, ox, oy, p[0], p[1], (float) Modules.tracerWidth, argb);
            }
        }

        // 2) nametagi (tylko gracze)
        if (Modules.nametags) {
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof PlayerEntity pl) || !valid(mc, e)) continue;
                if (mc.player.distanceTo(e) > Modules.nametagMaxDist) continue;

                Vec3d head = e.getLerpedPos(td).add(0, e.getHeight() + 0.3, 0);
                float[] p = project(head, camPos, inv, sw, sh);
                if (p[2] != 0) continue; // za plecami
                if (p[0] < -300 || p[0] > sw + 300 || p[1] < -300 || p[1] > sh + 300) continue;
                drawNametag(ctx, mc, pl, p[0], p[1]);
            }
        }
    }

    private static final Locale PL = Locale.forLanguageTag("pl-PL");

    /** HUD: FPS + XYZ (lewy górny róg) i lista włączonych modułów (prawy górny róg). */
    public static void renderInfo(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Modules.hud || mc.player == null) return;
        if (mc.currentScreen instanceof ConfigScreen || mc.currentScreen instanceof ModuleScreen) return;
        drawInfo(ctx, mc);
    }

    public static void drawInfo(DrawContext ctx, MinecraftClient mc) {
        TextRenderer tr = mc.textRenderer;
        MatrixStack m = ctx.getMatrices();
        float s = (float) Modules.hudScale;

        // --- FPS i koordynaty ---
        List<String> info = new ArrayList<>();
        if (Modules.hudFps) info.add(mc.getCurrentFps() + " FPS");
        if (Modules.hudCoords && mc.player != null) {
            info.add(String.format(PL, "X: %.2f, Y: %.2f, Z: %.2f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (!info.isEmpty()) {
            m.push();
            m.translate((float) Modules.hudX, (float) Modules.hudY, 0);
            m.scale(s, s, 1f);
            for (int i = 0; i < info.size(); i++) {
                ctx.drawText(tr, info.get(i), 0, i * 11, 0xFFFFFFFF, true);
            }
            m.pop();
        }

        // --- lista modułów (wyrównana do prawej, najdłuższe na górze) ---
        if (Modules.hudList) {
            List<String[]> mods = new ArrayList<>();
            if (Modules.nametags) mods.add(new String[]{"NameTags", "0x55FFFF"});
            if (Modules.noPush) mods.add(new String[]{"NoPush", "0x55FF55"});
            if (Modules.noPlaceDelay) mods.add(new String[]{"NoPlaceDelay", "0xFFFF55"});
            if (Modules.toggleSprint) {
                mods.add(new String[]{"ToggleSprint" + (Modules.sprintActive ? " §7[§aON§7]" : ""), "0xFFAA55"});
            }
            if (Modules.tracers) mods.add(new String[]{"Tracers", "0x55AAFF"});
            mods.sort((x, y) -> tr.getWidth(y[0]) - tr.getWidth(x[0]));

            int sw = mc.getWindow().getScaledWidth();
            m.push();
            m.translate(sw - (float) Modules.listRight, (float) Modules.listY, 0);
            m.scale(s, s, 1f);
            for (int i = 0; i < mods.size(); i++) {
                String name = mods.get(i)[0];
                int color = 0xFF000000 | Integer.decode(mods.get(i)[1]);
                ctx.drawText(tr, name, -tr.getWidth(name), i * 11, color, true);
            }
            m.pop();
        }
    }

    private static boolean valid(MinecraftClient mc, Entity e) {
        if (e == mc.player) return false;
        if (!(e instanceof LivingEntity le) || !le.isAlive()) return false;
        if (e instanceof ArmorStandEntity) return false;
        return !(e instanceof PlayerEntity pl && pl.isSpectator());
    }

    private static int category(Entity e) {
        if (e instanceof PlayerEntity) return 0;
        if (e instanceof Monster) return 1;
        return 2;
    }

    /** Zwraca {x, y, behind}. behind=1 gdy punkt jest za kamerą (wtedy x,y wskazują kierunek). */
    private static float[] project(Vec3d world, Vec3d camPos, Quaternionf inv, int sw, int sh) {
        Vector3f v = new Vector3f(
                (float) (world.x - camPos.x),
                (float) (world.y - camPos.y),
                (float) (world.z - camPos.z));
        inv.transform(v);
        Vector4f c = new Vector4f(v.x, v.y, v.z, 1f);
        projection.transform(c);

        if (c.w > 0.01f) {
            float nx = c.x / c.w;
            float ny = c.y / c.w;
            return new float[]{(nx + 1f) * 0.5f * sw, (1f - ny) * 0.5f * sh, 0f};
        }
        float dx = v.x;
        float dy = -v.y;
        float len = (float) Math.hypot(dx, dy);
        if (len < 1e-4f) { dx = 0; dy = 1; len = 1; }
        return new float[]{sw / 2f + dx / len * sw * 2f, sh / 2f + dy / len * sw * 2f, 1f};
    }

    private static void drawLine(DrawContext ctx, float x1, float y1, float x2, float y2, float width, int argb) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 1f || Float.isNaN(len) || len > 20000f) return;

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x1, y1, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(dy, dx)));
        m.translate(0, -width / 2f, 0);
        m.scale(1f, width, 1f);
        ctx.fill(0, 0, (int) Math.ceil(len), 1, argb);
        m.pop();
    }

    private static void drawNametag(DrawContext ctx, MinecraftClient mc, PlayerEntity p, float x, float y) {
        TextRenderer tr = mc.textRenderer;
        float s = (float) Modules.nametagScale;

        String name = "§f" + p.getName().getString();
        if (Modules.ntHealth) {
            float hp = p.getHealth() + p.getAbsorptionAmount();
            String col = hp >= 15 ? "§a" : hp >= 8 ? "§e" : "§c";
            name += " " + col + (int) Math.ceil(hp);
        }
        if (Modules.ntPing && mc.getNetworkHandler() != null) {
            PlayerListEntry ple = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (ple != null) {
                int ms = ple.getLatency();
                String col = ms < 80 ? "§a" : ms < 150 ? "§e" : "§c";
                name += " " + col + ms + "ms";
            }
        }
        if (Modules.ntDistance && mc.player != null) {
            name += " §7" + String.format(Locale.ROOT, "%.1fm", mc.player.distanceTo(p));
        }
        if (Modules.ntSet) {
            String set = setName(p);
            if (!set.isEmpty()) name += " §b[" + set + "]";
        }

        List<ItemStack> stacks = new ArrayList<>();
        List<String> ench = new ArrayList<>();
        if (Modules.ntItems) {
            for (EquipmentSlot slot : ALL) {
                ItemStack st = p.getEquippedStack(slot);
                if (st.isEmpty()) continue;
                stacks.add(st);
                ench.add(Modules.ntEnchants ? enchantText(st) : "");
            }
        }

        int nameW = tr.getWidth(name);
        int maxW = nameW;
        for (int i = 0; i < stacks.size(); i++) {
            int w = 18 + (ench.get(i).isEmpty() ? 0 : tr.getWidth(ench.get(i)) + 2);
            maxW = Math.max(maxW, w);
        }
        int totalH = stacks.size() * 18 + 10;

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(s, s, 1f);

        if (Modules.ntBackground) {
            ctx.fill(-maxW / 2 - 2, -totalH - 2, maxW / 2 + 2, 1, 0x80000000);
        }
        int left = -maxW / 2;
        for (int i = 0; i < stacks.size(); i++) {
            int ry = -totalH + i * 18;
            ItemStack st = stacks.get(i);
            ctx.drawItem(st, left, ry);
            ctx.drawStackOverlay(tr, st, left, ry);
            if (!ench.get(i).isEmpty()) {
                ctx.drawText(tr, ench.get(i), left + 20, ry + 4, 0xFF55FFFF, true);
            }
        }
        ctx.drawText(tr, name, -nameW / 2, -10, 0xFFFFFFFF, true);
        m.pop();
    }

    private static String enchantText(ItemStack st) {
        var comp = EnchantmentHelper.getEnchantments(st);
        if (comp.isEmpty()) return "";
        TreeMap<String, String> out = new TreeMap<>();
        for (var en : comp.getEnchantmentEntries()) {
            String id = en.getKey().getKey().map(k -> k.getValue().getPath()).orElse("?");
            String ab = ABBR.get(id);
            if (ab == null) ab = capitalize(id.length() > 5 ? id.substring(0, 5) : id);
            int lvl = en.getIntValue();
            String text = (SINGLE_LEVEL.contains(id) && lvl == 1) ? ab : ab + " " + roman(lvl);
            out.put(ab, text);
        }
        return String.join(" ", out.values());
    }

    private static String setName(PlayerEntity p) {
        Map<String, Integer> counts = new HashMap<>();
        for (EquipmentSlot slot : ARMOR) {
            ItemStack st = p.getEquippedStack(slot);
            if (st.isEmpty()) continue;
            String path = Registries.ITEM.getId(st.getItem()).getPath();
            if (!(path.endsWith("_helmet") || path.endsWith("_chestplate")
                    || path.endsWith("_leggings") || path.endsWith("_boots"))) continue;
            counts.merge(path.substring(0, path.indexOf('_')), 1, Integer::sum);
        }
        String best = null;
        int bestCount = 0;
        for (var e : counts.entrySet()) {
            if (e.getValue() > bestCount) { best = e.getKey(); bestCount = e.getValue(); }
        }
        if (best == null || bestCount < 2) return "";
        String n = capitalize(best);
        return bestCount == 4 ? n : n + " x" + bestCount;
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }
}
