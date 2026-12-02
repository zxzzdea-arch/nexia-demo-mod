package com.custommenu.nexia_demo;

import com.google.gson.Gson;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Layout exported by the editor (assets/MODID/menu/layout.json).
 * Put an edited copy at config/MODID/layout.json to override it without rebuilding
 * (positions, text, server IPs ... textures still come from the jar).
 */
public final class MenuLayout {
    public int designWidth = 1920;
    public int designHeight = 1080;
    public String background = "#000000";
    public boolean clickSound = true;
    public float parallaxSmooth = 4f;
    public Music music = new Music();
    public List<Element> elements = new ArrayList<>();

    public static final class Music {
        public boolean enabled = false;
        public float volume = 1f;
    }

    public static final class Element {
        public String id = "";
        public String type = "image"; // image | text_mc
        public String tex, texHover, texAlt, texAltHover;
        public int texW = 1, texH = 1;
        public float x, y, w = 100, h = 100, rot = 0, opacity = 1;
        public float ax, ay;              // anchor (0..1) on the screen
        public String fit = "anchor";     // anchor | stretch | cover
        public boolean visible = true;
        public float parallax = 0;        // max offset in design px
        public Anim anim = new Anim();
        public Loop loop = new Loop();
        public List<Key> keys = new ArrayList<>();
        public Hover hover = new Hover();
        public Action action = new Action();
        // text_mc
        public String text = "";
        public int color = 0xFFFFFFFF;
        public float fontSize = 18;
        public boolean shadow = true;
        public String align = "left";
    }

    public static final class Anim {
        public String type = "none"; // none | fade | slide_left | slide_right | slide_up | slide_down | zoom
        public float delay = 0, duration = 0.5f, dist = 60;
    }

    /** Looping / custom keyframe animation that runs while the menu is open. */
    public static final class Loop {
        public String type = "none"; // none | float | sway | pulse | spin | blink | drift | custom
        public float period = 2f, amount = 10f, delay = 0f;
        public boolean repeat = true;   // custom keyframes: loop or play once
    }

    /** One keyframe: time (s), offset (design px), scale, extra rotation (deg), alpha multiplier. */
    public static final class Key {
        public float t, dx, dy, s = 1, r, a = 1;
    }

    public static final class Hover {
        public float scale = 1, dx = 0, dy = 0, speed = 12;
    }

    public static final class Action {
        public String type = "none"; // none|connect|singleplayer|multiplayer|mods|options|language|quit|url|toggle_music
        public String ip = "", name = "", url = "";
    }

    public static MenuLayout load() {
        Gson gson = new Gson();
        try {
            Path override = FMLPaths.CONFIGDIR.get().resolve(CustomMenuMod.MODID).resolve("layout.json");
            if (Files.exists(override)) {
                try (Reader r = Files.newBufferedReader(override, StandardCharsets.UTF_8)) {
                    MenuLayout l = gson.fromJson(r, MenuLayout.class);
                    if (l != null) return l.fix();
                }
            }
        } catch (Exception ex) {
            CustomMenuMod.LOGGER.error("[{}] bad config/{}/layout.json, using built-in layout", CustomMenuMod.MODID, CustomMenuMod.MODID, ex);
        }
        String path = "/assets/" + CustomMenuMod.MODID + "/menu/layout.json";
        try (InputStream in = MenuLayout.class.getResourceAsStream(path)) {
            if (in == null) {
                CustomMenuMod.LOGGER.error("[{}] {} not found, keeping vanilla title screen", CustomMenuMod.MODID, path);
                return null;
            }
            MenuLayout l = gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), MenuLayout.class);
            return l == null ? null : l.fix();
        } catch (Exception ex) {
            CustomMenuMod.LOGGER.error("[{}] failed to read layout", CustomMenuMod.MODID, ex);
            return null;
        }
    }

    private MenuLayout fix() {
        if (elements == null) elements = new ArrayList<>();
        elements.removeIf(e -> e == null);
        if (music == null) music = new Music();
        if (designWidth <= 0) designWidth = 1920;
        if (designHeight <= 0) designHeight = 1080;
        for (Element e : elements) {
            if (e.anim == null) e.anim = new Anim();
            if (e.hover == null) e.hover = new Hover();
            if (e.loop == null) e.loop = new Loop();
            if (e.keys == null) e.keys = new ArrayList<>();
            e.keys.removeIf(k -> k == null);
            e.keys.sort((a, b) -> Float.compare(a.t, b.t));
            if (e.action == null) e.action = new Action();
            if (e.type == null) e.type = "image";
            if (e.fit == null) e.fit = "anchor";
            if (e.text == null) e.text = "";
            if (e.texW <= 0) e.texW = 1;
            if (e.texH <= 0) e.texH = 1;
            if (!(e.opacity >= 0)) e.opacity = 1;
            if (!(e.hover.scale > 0)) e.hover.scale = 1;
            if (e.align == null) e.align = "left";
        }
        return this;
    }

    public int backgroundArgb() {
        try {
            String s = background == null ? "000000" : background.replace("#", "").trim();
            long v = Long.parseLong(s, 16);
            if (s.length() <= 6) v |= 0xFF000000L;
            return (int) v;
        } catch (Exception e) {
            return 0xFF000000;
        }
    }
}
