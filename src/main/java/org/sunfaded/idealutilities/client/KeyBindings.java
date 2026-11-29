package org.sunfaded.idealutilities.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.network.OpenBelongingsPayload;

/** Key mappings. B = open Everyday Belongings (the server checks the belt slot). */
@EventBusSubscriber(modid = Idealutilities.MODID, value = Dist.CLIENT)
public final class KeyBindings {
    public static final String CATEGORY = "key.categories." + Idealutilities.MODID;
    public static final KeyMapping OPEN_BELONGINGS = new KeyMapping("key." + Idealutilities.MODID + ".open_belongings",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);

    private KeyBindings() {
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_BELONGINGS);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_BELONGINGS.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(OpenBelongingsPayload.INSTANCE);
            }
        }
    }
}
