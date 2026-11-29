package org.sunfaded.idealutilities;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.sunfaded.idealutilities.registry.ModBlocks;
import org.sunfaded.idealutilities.registry.ModDataComponents;
import org.sunfaded.idealutilities.registry.ModItems;
import org.sunfaded.idealutilities.registry.ModTabs;

@Mod(Idealutilities.MODID)
public class Idealutilities {
    public static final String MODID = "idealutilities";

    public Idealutilities(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModDataComponents.COMPONENTS.register(modEventBus);
        ModTabs.TABS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
