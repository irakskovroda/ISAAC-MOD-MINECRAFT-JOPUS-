package com.isaacmod;

import com.isaacmod.client.model.IsaacEntityModel;
import com.isaacmod.client.renderer.IsaacEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class IsaacModClient implements ClientModInitializer {
    public static final EntityModelLayer ISAAC_MODEL_LAYER =
            new EntityModelLayer(Identifier.of(IsaacMod.MOD_ID, "isaac"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(ISAAC_MODEL_LAYER, IsaacEntityModel::getTexturedModelData);
        EntityRendererRegistry.register(IsaacMod.ISAAC_ENTITY, IsaacEntityRenderer::new);
        EntityRendererRegistry.register(IsaacMod.TEAR_ENTITY, FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(IsaacMod.BOMB_ENTITY, FlyingItemEntityRenderer::new);
    }
}
