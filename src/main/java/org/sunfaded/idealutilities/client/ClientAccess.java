package org.sunfaded.idealutilities.client;

import net.minecraft.client.Minecraft;
import org.sunfaded.idealutilities.client.screen.LifeLogScreen;
import org.sunfaded.idealutilities.lifelog.LifeLogEntry;

import java.util.List;

/**
 * Client-only entry points called from common code (payload handlers, items). Call these only from
 * code that runs on the client, inside a lambda, so a dedicated server never loads this class.
 */
public final class ClientAccess {
    private ClientAccess() {
    }

    public static void openLifeLog(List<LifeLogEntry> entries) {
        Minecraft.getInstance().setScreen(new LifeLogScreen(entries));
    }
}
