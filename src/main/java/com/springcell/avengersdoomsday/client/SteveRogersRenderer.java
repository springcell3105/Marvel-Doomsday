package com.springcell.avengersdoomsday.client;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import com.springcell.avengersdoomsday.entity.ModEntities;
import com.springcell.avengersdoomsday.entity.SteveRogersEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID, value = Dist.CLIENT)
public final class SteveRogersRenderer extends HumanoidMobRenderer<SteveRogersEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, "textures/entity/steve_rogers.png");

    public SteveRogersRenderer(EntityRendererProvider.Context context) {
        // Use the vanilla Alex/slim geometry: 3-pixel arms.
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM)), 0.5F);
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState state) {
        return TEXTURE;
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.STEVE_ROGERS.get(), SteveRogersRenderer::new);
    }
}
