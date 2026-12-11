package com.isaacmod.client.renderer;

import com.isaacmod.IsaacMod;
import com.isaacmod.IsaacModClient;
import com.isaacmod.client.model.IsaacEntityModel;
import com.isaacmod.entity.IsaacEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class IsaacEntityRenderer extends MobEntityRenderer<IsaacEntity, IsaacRenderState, IsaacEntityModel> {
    private static final Identifier NORMAL_TEX = Identifier.of(IsaacMod.MOD_ID, "textures/entity/isaac.png");
    private static final Identifier DEMON_TEX = Identifier.of(IsaacMod.MOD_ID, "textures/entity/isaac_demon.png");

    public IsaacEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new IsaacEntityModel(context.getPart(IsaacModClient.ISAAC_MODEL_LAYER)), 0.42f);
    }

    @Override
    public IsaacRenderState createRenderState() {
        return new IsaacRenderState();
    }

    @Override
    public void updateRenderState(IsaacEntity entity, IsaacRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.hasBrimstone = entity.hasBrimstone();
        state.hasSacredHeart = entity.hasSacredHeart();
        state.isSitting = entity.isInSittingPose();
    }

    @Override
    public Identifier getTexture(IsaacRenderState state) {
        return state.hasBrimstone ? DEMON_TEX : NORMAL_TEX;
    }
}
