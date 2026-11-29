package org.sunfaded.idealutilities.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import org.jetbrains.annotations.Nullable;
import org.sunfaded.idealutilities.client.screen.LifeLogScreen;
import org.sunfaded.idealutilities.client.screen.NotebookScreen;
import org.sunfaded.idealutilities.notebook.PixelArt;
import org.sunfaded.idealutilities.lifelog.LifeLogEntry;

import java.util.List;

/**
 * Client-only entry points called from common code (payload handlers, items). Call these only from code
 * that runs on the client (inside a payload lambda, or behind {@code level.isClientSide()}): the JVM
 * resolves the call lazily, so a dedicated server never loads this class.
 */
public final class ClientAccess {
    private ClientAccess() {
    }

    public static void openLifeLog(List<LifeLogEntry> entries) {
        Minecraft.getInstance().setScreen(new LifeLogScreen(entries));
    }

    public static void openNotebook(InteractionHand hand, @Nullable PixelArt art) {
        Minecraft.getInstance().setScreen(new NotebookScreen(hand, art));
    }
}
