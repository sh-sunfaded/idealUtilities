package org.sunfaded.idealutilities.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.menu.BelongingsMenu;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Idealutilities.MODID);

    /** #12: the extra data is the locked player-inventory slot (-1 = none). */
    public static final DeferredHolder<MenuType<?>, MenuType<BelongingsMenu>> EVERYDAY_BELONGINGS =
            MENUS.register("everyday_belongings", () -> IMenuTypeExtension.create(BelongingsMenu::fromNetwork));

    private ModMenus() {
    }
}
