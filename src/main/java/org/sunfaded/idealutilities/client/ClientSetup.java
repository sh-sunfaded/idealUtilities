package org.sunfaded.idealutilities.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.client.renderer.DrawingPageFrameRenderer;
import org.sunfaded.idealutilities.client.renderer.DrawingPageRenderer;
import org.sunfaded.idealutilities.client.renderer.curio.CardiganRenderer;
import org.sunfaded.idealutilities.client.renderer.curio.CurioModelRenderer;
import org.sunfaded.idealutilities.client.renderer.curio.CurioModelRenderer.Anchor;
import org.sunfaded.idealutilities.client.screen.BelongingsScreen;
import org.sunfaded.idealutilities.registry.ModItems;
import org.sunfaded.idealutilities.notebook.PixelArtTooltip;
import org.sunfaded.idealutilities.registry.ModEntities;
import org.sunfaded.idealutilities.registry.ModMenus;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

import java.util.List;

@EventBusSubscriber(modid = Idealutilities.MODID, value = Dist.CLIENT)
public final class ClientSetup {
    /** Items drawn with a models/curio/<id>.json model (SPEC §4.5). */
    private record CurioModel(DeferredItem<? extends Item> item, Anchor anchor, boolean charm, float chestplatePush) {
    }

    private static final List<CurioModel> CURIO_MODELS = List.of(
            new CurioModel(ModItems.TOWEL_THAT_FIGHTS_WITH_ME, Anchor.BODY, false, 1f),
            new CurioModel(ModItems.EARPHONES_THAT_SHIELD_ME, Anchor.HEAD, false, 0f),
            new CurioModel(ModItems.EARRINGS_OF_INNER_LIGHT, Anchor.HEAD, false, 0f),
            new CurioModel(ModItems.ARCADE_PRIZE, Anchor.BODY, true, 0f),
            new CurioModel(ModItems.TRUE_TO_SELF_LADY_LIPSTICK, Anchor.BODY, true, 0f),
            new CurioModel(ModItems.EVER_ROLLING_SOURCE_OF_ENERGY, Anchor.BODY, true, 0f),
            new CurioModel(ModItems.EVERYDAY_BELONGINGS, Anchor.BODY, false, 0f));

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        for (CurioModel m : CURIO_MODELS) {
            String id = m.item().getId().getPath();
            CuriosRendererRegistry.register(m.item().get(),
                    () -> new CurioModelRenderer(id, m.anchor(), m.charm(), m.chestplatePush()));
        }
        CuriosRendererRegistry.register(ModItems.SECRET_TRAINING_CARDIGAN.get(), CardiganRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        for (CurioModel m : CURIO_MODELS) {
            event.register(CurioModelRenderer.modelLocation(m.item().getId().getPath()));
        }
        event.register(DrawingPageFrameRenderer.EMPTY_FRAME); // item frame holding a drawing page

    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.EVERYDAY_BELONGINGS.get(), BelongingsScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SOUND_WAVE.get(), NoopRenderer::new); // particles only
    }

    @SubscribeEvent
    public static void onRegisterTooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(PixelArtTooltip.class, ClientPixelArtTooltip::new);
    }

    /** The drawing page item is drawn by DrawingPageRenderer (its model's parent is builtin/entity). */
    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        DrawingPageRenderer[] renderer = new DrawingPageRenderer[1]; // created lazily on the render thread
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer[0] == null) {
                    renderer[0] = new DrawingPageRenderer();
                }
                return renderer[0];
            }
        }, ModItems.DRAWING_PAGE.get());
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CardiganRenderer.LAYER, CardiganRenderer::createLayer);
    }
}
