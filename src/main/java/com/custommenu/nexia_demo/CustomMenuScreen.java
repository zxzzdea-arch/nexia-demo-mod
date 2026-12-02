package com.custommenu.nexia_demo;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.fml.ModList;

import java.util.List;

/** The custom main menu. Everything is driven by MenuLayout. */
public class CustomMenuScreen extends Screen {
    private final MenuLayout layout;
    private final List<MenuLayout.Element> els;
    private final float[] hover;
    private long openedAt;
    private long last;
    private float parX, parY;

    public CustomMenuScreen(MenuLayout layout) {
        super(Component.literal("Main Menu"));
        this.layout = layout;
        this.els = layout.elements;
        this.hover = new float[els.size()];
    }

    @Override
    protected void init() {
        if (openedAt == 0) openedAt = Util.getMillis();
        MenuMusic.ensure(layout);
    }

    @Override
    public void tick() {
        MenuMusic.ensure(layout);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    // ---------- layout math (mirrors the web editor) ----------

    private float uniform() {
        return Math.min(width / (float) layout.designWidth, height / (float) layout.designHeight);
    }

    /** x, y, w, h in GUI pixels, before hover / animation / parallax. */
    private float[] rect(MenuLayout.Element e) {
        float W = width, H = height, DW = layout.designWidth, DH = layout.designHeight;
        if ("stretch".equals(e.fit)) {
            float sx = W / DW, sy = H / DH;
            return new float[]{e.x * sx, e.y * sy, e.w * sx, e.h * sy};
        }
        if ("cover".equals(e.fit)) {
            float s = Math.max(W / DW, H / DH);
            float ox = (W - DW * s) / 2f, oy = (H - DH * s) / 2f;
            return new float[]{ox + e.x * s, oy + e.y * s, e.w * s, e.h * s};
        }
        float s = uniform();
        return new float[]{e.ax * W + (e.x - e.ax * DW) * s, e.ay * H + (e.y - e.ay * DH) * s, e.w * s, e.h * s};
    }

    private static boolean interactive(MenuLayout.Element e) {
        return e.visible && e.action != null && e.action.type != null && !"none".equals(e.action.type);
    }

    private static boolean inside(MenuLayout.Element e, float[] r, double mx, double my) {
        double cx = r[0] + r[2] / 2.0, cy = r[1] + r[3] / 2.0;
        double dx = mx - cx, dy = my - cy;
        if (e.rot != 0) {
            double a = Math.toRadians(-e.rot), c = Math.cos(a), s = Math.sin(a);
            double rx = dx * c - dy * s, ry = dx * s + dy * c;
            dx = rx;
            dy = ry;
        }
        return Math.abs(dx) <= r[2] / 2.0 && Math.abs(dy) <= r[3] / 2.0;
    }

    private static float ease(float p) {
        p = Math.max(0f, Math.min(1f, p));
        float q = 1f - p;
        return 1f - q * q * q;
    }

    /** {dx, dy, scale, rotation, alpha} for looping / keyframe animation. Mirrors the editor preview. */
    private static float[] loopAnim(MenuLayout.Element e, float time) {
        float[] o = {0f, 0f, 1f, 0f, 1f};
        MenuLayout.Loop l = e.loop;
        if (l == null || l.type == null || "none".equals(l.type)) return o;
        float t = time - l.delay;
        if (t < 0) t = 0;
        float p = Math.max(0.05f, l.period);
        double w = 2 * Math.PI * t / p;
        switch (l.type) {
            case "float" -> o[1] = (float) (-Math.sin(w) * l.amount);
            case "sway" -> o[3] = (float) (Math.sin(w) * l.amount);
            case "pulse" -> o[2] = (float) (1 + Math.sin(w) * l.amount / 100.0);
            case "spin" -> o[3] = (l.amount < 0 ? -360f : 360f) * (t % p) / p;
            case "blink" -> o[4] = (float) (1 - Math.min(1, Math.abs(l.amount) / 100.0) * (0.5 - 0.5 * Math.cos(w)));
            case "drift" -> {
                o[0] = (float) (Math.sin(w) * l.amount);
                o[1] = (float) (Math.cos(w * 0.7) * l.amount * 0.6);
            }
            case "custom" -> {
                List<MenuLayout.Key> k = e.keys;
                if (k == null || k.isEmpty()) return o;
                if (k.size() == 1) return keyOut(k.get(0));
                float dur = k.get(k.size() - 1).t;
                float tt = dur <= 0 ? 0 : (l.repeat ? t % dur : Math.min(t, dur));
                for (int i = 0; i < k.size() - 1; i++) {
                    MenuLayout.Key a = k.get(i), b = k.get(i + 1);
                    if (tt <= b.t || i == k.size() - 2) {
                        float span = b.t - a.t;
                        float u = span <= 0 ? 1f : Math.max(0f, Math.min(1f, (tt - a.t) / span));
                        float m = (float) (0.5 - 0.5 * Math.cos(Math.PI * u));
                        return new float[]{a.dx + (b.dx - a.dx) * m, a.dy + (b.dy - a.dy) * m, a.s + (b.s - a.s) * m,
                                a.r + (b.r - a.r) * m, a.a + (b.a - a.a) * m};
                    }
                }
            }
            default -> { }
        }
        return o;
    }

    private static float[] keyOut(MenuLayout.Key k) {
        return new float[]{k.dx, k.dy, k.s, k.r, k.a};
    }

    // ---------- rendering ----------

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = Util.getMillis();
        float dt = last == 0 ? 0f : Math.min(0.1f, (now - last) / 1000f);
        last = now;
        float t = (now - openedAt) / 1000f;
        float s = uniform();

        float tx = width > 0 ? (mouseX / (float) width - 0.5f) * 2f : 0f;
        float ty = height > 0 ? (mouseY / (float) height - 0.5f) * 2f : 0f;
        float k = Math.min(1f, dt * Math.max(0.1f, layout.parallaxSmooth));
        parX += (tx - parX) * k;
        parY += (ty - parY) * k;

        g.fill(0, 0, width, height, layout.backgroundArgb());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        boolean musicOn = MenuMusic.isOn();
        for (int i = 0; i < els.size(); i++) {
            MenuLayout.Element e = els.get(i);
            if (!e.visible) continue;
            float[] r = rect(e);
            float alpha = e.opacity, ox = 0, oy = 0, sc = 1;

            if (e.parallax != 0) {
                ox -= parX * e.parallax * s;
                oy -= parY * e.parallax * s;
            }

            MenuLayout.Anim an = e.anim;
            if (an != null && an.type != null && !"none".equals(an.type)) {
                float p = ease((t - an.delay) / Math.max(0.01f, an.duration));
                float d = an.dist * s * (1f - p);
                switch (an.type) {
                    case "slide_left" -> ox -= d;
                    case "slide_right" -> ox += d;
                    case "slide_up" -> oy += d;
                    case "slide_down" -> oy -= d;
                    case "zoom" -> sc *= 0.85f + 0.15f * p;
                    default -> { }
                }
                alpha *= p;
            }

            float[] L = loopAnim(e, t);
            ox += L[0] * s;
            oy += L[1] * s;
            sc *= L[2];
            float rot = e.rot + L[3];
            alpha *= L[4];

            boolean over = interactive(e) && minecraft != null && minecraft.getOverlay() == null
                    && inside(e, r, mouseX, mouseY);
            hover[i] += ((over ? 1f : 0f) - hover[i]) * Math.min(1f, dt * Math.max(1f, e.hover.speed));
            float h = hover[i];
            sc *= 1f + (e.hover.scale - 1f) * h;
            ox += e.hover.dx * s * h;
            oy += e.hover.dy * s * h;

            float x = r[0] + ox, y = r[1] + oy;
            if ("text_mc".equals(e.type)) {
                drawMcText(g, e, x, y, r[2], r[3], sc, rot, alpha, s);
                continue;
            }
            boolean alt = "toggle_music".equals(e.action.type) && !musicOn && e.texAlt != null;
            String base = alt ? e.texAlt : e.tex;
            String hov = alt ? e.texAltHover : e.texHover;
            if (base != null) drawTex(g, base, e, x, y, r[2], r[3], sc, rot, alpha);
            if (hov != null && h > 0.002f) drawTex(g, hov, e, x, y, r[2], r[3], sc, rot, alpha * h);
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        super.render(g, mouseX, mouseY, partialTick);
        drawStamp(g);
    }

    private void drawStamp(GuiGraphics g) {
        String c = GuiStyleCache.label();
        float k = 0.75f;
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(width - font.width(c) * k - 3f, height - 9f * k - 2f, 400f);
        ps.scale(k, k, 1f);
        g.drawString(font, c, 0, 0, 0xCCFFFFFF, true);
        g.flush();
        ps.popPose();
    }

    private ResourceLocation loc(String file) {
        return new ResourceLocation(CustomMenuMod.MODID, "textures/gui/menu/" + file);
    }

    private void drawTex(GuiGraphics g, String file, MenuLayout.Element e, float x, float y, float w, float h, float sc, float rot, float alpha) {
        if (alpha <= 0.003f || w <= 0 || h <= 0) return;
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(x + w / 2f, y + h / 2f, 0f);
        if (rot != 0) ps.mulPose(Axis.ZP.rotationDegrees(rot));
        ps.scale(sc, sc, 1f);
        ps.translate(-w / 2f, -h / 2f, 0f);
        ps.scale(w / e.texW, h / e.texH, 1f);
        RenderSystem.setShaderColor(1f, 1f, 1f, Math.min(1f, alpha));
        g.blit(loc(file), 0, 0, 0f, 0f, e.texW, e.texH, e.texW, e.texH);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        ps.popPose();
    }

    private String placeholders(String text) {
        String out = text;
        if (out.contains("{version}")) out = out.replace("{version}", SharedConstants.getCurrentVersion().getName());
        if (out.contains("{mods}")) out = out.replace("{mods}", String.valueOf(ModList.get().size()));
        if (out.contains("{player}") && minecraft != null) out = out.replace("{player}", minecraft.getUser().getName());
        return out;
    }

    private void drawMcText(GuiGraphics g, MenuLayout.Element e, float x, float y, float w, float h, float sc, float rot, float alpha, float s) {
        if (alpha <= 0.02f) return;
        String text = placeholders(e.text);
        float fs = (e.fontSize / 9f) * s; // vanilla font is 9px tall
        int tw = font.width(text);
        float drawW = tw * fs;
        float dx = "center".equals(e.align) ? (w - drawW) / 2f : "right".equals(e.align) ? (w - drawW) : 0f;
        float dy = (h - 9 * fs) / 2f;
        int a = Math.max(5, Math.min(255, Math.round(((e.color >>> 24) & 0xFF) * alpha)));
        int argb = (a << 24) | (e.color & 0xFFFFFF);
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(x + w / 2f, y + h / 2f, 0f);
        if (rot != 0) ps.mulPose(Axis.ZP.rotationDegrees(rot));
        ps.scale(sc, sc, 1f);
        ps.translate(-w / 2f + dx, -h / 2f + dy, 0f);
        ps.scale(fs, fs, 1f);
        g.drawString(font, text, 0, 0, argb, e.shadow);
        g.flush(); // keep layer order: text must not end up above later images
        ps.popPose();
    }

    // ---------- input ----------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = els.size() - 1; i >= 0; i--) {
                MenuLayout.Element e = els.get(i);
                if (!interactive(e)) continue;
                if (inside(e, rect(e), mouseX, mouseY)) {
                    if (layout.clickSound && minecraft != null) {
                        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    }
                    perform(e.action);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void perform(MenuLayout.Action a) {
        if (minecraft == null) return;
        try {
            switch (a.type) {
                case "connect" -> {
                    String ip = a.ip == null ? "" : a.ip.trim();
                    if (ip.isEmpty()) return;
                    String name = a.name == null || a.name.isBlank() ? ip : a.name;
                    ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(ip),
                            new ServerData(name, ip, false), false);
                }
                case "singleplayer" -> minecraft.setScreen(new SelectWorldScreen(this));
                case "multiplayer" -> minecraft.setScreen(new JoinMultiplayerScreen(this));
                case "mods" -> minecraft.setScreen(new ModListScreen(this));
                case "options" -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
                case "language" -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager()));
                case "quit" -> minecraft.stop();
                case "toggle_music" -> MenuMusic.toggle();
                case "url" -> {
                    String url = a.url == null ? "" : a.url.trim();
                    if (url.isEmpty()) return;
                    minecraft.setScreen(new ConfirmLinkScreen(open -> {
                        if (open) Util.getPlatform().openUri(url);
                        minecraft.setScreen(this);
                    }, url, true));
                }
                default -> { }
            }
        } catch (Exception ex) {
            CustomMenuMod.LOGGER.error("[{}] action '{}' failed", CustomMenuMod.MODID, a.type, ex);
        }
    }
}
