package org.sunfaded.idealutilities.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Idealutilities.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register(Idealutilities.MODID,
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.idealutilities"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> ModItems.TOWEL_THAT_FIGHTS_WITH_ME.get().getDefaultInstance())
                    .displayItems((params, output) -> ModItems.all().forEach(item -> output.accept(item.get())))
                    .build());

    private ModTabs() {
    }
}
