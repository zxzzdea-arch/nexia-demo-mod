package com.custommenu.nexia_demo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Looping menu music with an on/off switch remembered in config/MODID-music.txt. */
public final class MenuMusic {
    private static SoundInstance current;
    private static MenuLayout layout;
    private static Boolean on;
    private static int cooldown;

    private MenuMusic() {}

    private static Path pref() {
        return FMLPaths.CONFIGDIR.get().resolve(CustomMenuMod.MODID + "-music.txt");
    }

    public static boolean isOn() {
        if (on == null) {
            on = true;
            try {
                Path p = pref();
                if (Files.exists(p)) {
                    String s = new String(Files.readAllBytes(p), StandardCharsets.UTF_8).trim();
                    on = !(s.equalsIgnoreCase("off") || s.equals("0") || s.equalsIgnoreCase("false"));
                }
            } catch (Exception ignored) {
            }
        }
        return on;
    }

    public static void toggle() {
        on = !isOn();
        cooldown = 0;
        try {
            Files.write(pref(), (on ? "on" : "off").getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
        if (on) ensure(layout); else stop();
    }

    private static boolean configured() {
        return layout != null && layout.music != null && layout.music.enabled;
    }

    /** Called every tick while our screen is shown. */
    public static void ensure(MenuLayout l) {
        if (l != null) layout = l;
        Minecraft mc = Minecraft.getInstance();
        if (!configured() || !isOn() || mc.level != null || mc.getOverlay() != null) return;
        if (current != null && mc.getSoundManager().isActive(current)) return;
        if (cooldown > 0) { cooldown--; return; }
        cooldown = 40; // retry at most every 2 s (e.g. music volume set to 0)
        mc.getMusicManager().stopPlaying();
        current = new SimpleSoundInstance(new ResourceLocation(CustomMenuMod.MODID, "menu_music"), SoundSource.MUSIC,
                Math.max(0f, Math.min(1f, layout.music.volume)), 1f, SoundInstance.createUnseededRandom(),
                true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        mc.getSoundManager().play(current);
    }

    public static void stop() {
        if (current != null) {
            Minecraft.getInstance().getSoundManager().stop(current);
            current = null;
        }
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (current != null && mc.level != null) stop();
    }

    static void onPlaySound(PlaySoundEvent event) {
        SoundInstance s = event.getSound();
        if (s == null || s == current || !configured()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null && s.getSource() == SoundSource.MUSIC) {
            event.setSound(null);
        }
    }
}
