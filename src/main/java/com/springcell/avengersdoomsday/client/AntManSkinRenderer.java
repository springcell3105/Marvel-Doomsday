package com.springcell.avengersdoomsday.client;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * Applies the Ant-Man skin only to this client’s own player while Ant-Man is selected.
 * Other players keep their normal skins. When the power is cleared, vanilla skin rendering resumes.
 */
@EventBusSubscriber(modid = MarvelDoomsday.MOD_ID, value = Dist.CLIENT)
public final class AntManSkinRenderer {
    private static final Identifier ANT_MAN_TEXTURE =
            Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, "textures/entity/ant_man.png");

    private AntManSkinRenderer() {}

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !"ant_man".equals(PowerSelection.getSelectedPower())) {
            return;
        }

        var localName = minecraft.player.getDisplayName();
        var renderedName = event.getRenderState().displayName;
        if (renderedName == null || !renderedName.equals(localName)) {
            return;
        }

        event.getRenderState().skin = PlayerSkin.insecure(
                new ClientAsset.ResourceTexture(ANT_MAN_TEXTURE),
                null,
                null,
                PlayerModelType.SLIM
        );
    }
}
