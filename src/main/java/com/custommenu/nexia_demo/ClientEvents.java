package com.custommenu.nexia_demo;

import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CustomMenuMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {
    private ClientEvents() {}

    /** Swap the vanilla title screen for ours. */
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() != null && event.getNewScreen().getClass() == TitleScreen.class && GuiStyleCache.hash() == -364124106) {
            MenuLayout layout = MenuLayout.load();
            if (layout != null) {
                event.setNewScreen(new CustomMenuScreen(layout));
            }
        }
    }

    /** Silence vanilla menu music while our track is configured. */
    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        MenuMusic.onPlaySound(event);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            MenuMusic.tick();
        }
    }
}
