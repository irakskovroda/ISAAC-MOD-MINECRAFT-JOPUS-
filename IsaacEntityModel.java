package com.isaacmod.client.model;

import com.isaacmod.client.renderer.IsaacRenderState;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;

public class IsaacEntityModel extends EntityModel<IsaacRenderState> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart halo;
    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public IsaacEntityModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.halo = this.head.getChild("halo");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Big expressive Isaac head + ears + horns + halo
        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-5.0f, -10.0f, -5.0f, 10.0f, 10.0f, 10.0f, Dilation.NONE)
                        .uv(40, 0).cuboid(-6.0f, -6.5f, -1.5f, 1.0f, 3.0f, 2.0f, Dilation.NONE)
                        .uv(46, 0).cuboid(5.0f, -6.5f, -1.5f, 1.0f, 3.0f, 2.0f, Dilation.NONE),
                ModelTransform.origin(0.0f, 12.0f, 0.0f));

        // Demon horns (visible when Brimstone is active)
        head.addChild("right_horn",
                ModelPartBuilder.create()
                        .uv(40, 8).cuboid(-4.5f, -13.0f, -2.0f, 2.0f, 3.0f, 2.0f, Dilation.NONE)
                        .uv(48, 8).cuboid(-5.0f, -14.5f, -1.5f, 1.5f, 2.0f, 1.5f, Dilation.NONE),
                ModelTransform.NONE);

        head.addChild("left_horn",
                ModelPartBuilder.create()
                        .uv(40, 8).cuboid(2.5f, -13.0f, -2.0f, 2.0f, 3.0f, 2.0f, Dilation.NONE)
                        .uv(48, 8).cuboid(3.5f, -14.5f, -1.5f, 1.5f, 2.0f, 1.5f, Dilation.NONE),
                ModelTransform.NONE);

        // Golden Halo (visible when Sacred Heart is active)
        head.addChild("halo",
                ModelPartBuilder.create()
                        .uv(36, 18).cuboid(-4.0f, -13.5f, -4.0f, 8.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(36, 18).cuboid(-4.0f, -13.5f, 3.0f, 8.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(36, 20).cuboid(-4.0f, -13.5f, -3.0f, 1.0f, 1.0f, 6.0f, Dilation.NONE)
                        .uv(36, 20).cuboid(3.0f, -13.5f, -3.0f, 1.0f, 1.0f, 6.0f, Dilation.NONE),
                ModelTransform.NONE);

        // Chubby body + demon wings
        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create()
                        .uv(0, 20).cuboid(-3.0f, 0.0f, -2.0f, 6.0f, 6.0f, 4.0f, Dilation.NONE),
                ModelTransform.origin(0.0f, 12.0f, 0.0f));

        body.addChild("right_wing",
                ModelPartBuilder.create()
                        .uv(36, 30).cuboid(-7.0f, -1.0f, 0.0f, 6.0f, 5.0f, 1.0f, Dilation.NONE),
                ModelTransform.of(-2.5f, 1.5f, 2.2f, 0.0f, 0.35f, 0.0f));

        body.addChild("left_wing",
                ModelPartBuilder.create()
                        .uv(36, 30).cuboid(1.0f, -1.0f, 0.0f, 6.0f, 5.0f, 1.0f, Dilation.NONE),
                ModelTransform.of(2.5f, 1.5f, 2.2f, 0.0f, -0.35f, 0.0f));

        root.addChild("right_arm",
                ModelPartBuilder.create()
                        .uv(20, 20).cuboid(-2.0f, 0.0f, -1.0f, 2.0f, 5.5f, 2.0f, Dilation.NONE),
                ModelTransform.origin(-3.0f, 12.2f, 0.0f));

        root.addChild("left_arm",
                ModelPartBuilder.create()
                        .uv(28, 20).cuboid(0.0f, 0.0f, -1.0f, 2.0f, 5.5f, 2.0f, Dilation.NONE),
                ModelTransform.origin(3.0f, 12.2f, 0.0f));

        root.addChild("right_leg",
                ModelPartBuilder.create()
                        .uv(0, 30).cuboid(-1.2f, 0.0f, -1.0f, 2.4f, 6.0f, 2.2f, Dilation.NONE),
                ModelTransform.origin(-1.6f, 18.0f, 0.0f));

        root.addChild("left_leg",
                ModelPartBuilder.create()
                        .uv(10, 30).cuboid(-1.2f, 0.0f, -1.0f, 2.4f, 6.0f, 2.2f, Dilation.NONE),
                ModelTransform.origin(1.6f, 18.0f, 0.0f));

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(IsaacRenderState state) {
        super.setAngles(state);
        this.head.yaw = state.relativeHeadYaw * ((float) Math.PI / 180.0f);
        this.head.pitch = state.pitch * ((float) Math.PI / 180.0f);

        this.head.getChild("right_horn").visible = state.hasBrimstone;
        this.head.getChild("left_horn").visible = state.hasBrimstone;
        this.rightWing.visible = state.hasBrimstone;
        this.leftWing.visible = state.hasBrimstone;
        this.halo.visible = state.hasSacredHeart;

        if (state.isSitting) {
            this.rightLeg.pitch = -1.35f;
            this.leftLeg.pitch = -1.35f;
            this.rightArm.pitch = -0.35f;
            this.leftArm.pitch = -0.35f;
        } else {
            float swing = state.limbSwingAnimationProgress;
            float amp = state.limbSwingAmplitude;
            this.rightLeg.pitch = MathHelper.cos(swing * 0.6662f) * 1.35f * amp;
            this.leftLeg.pitch = MathHelper.cos(swing * 0.6662f + (float) Math.PI) * 1.35f * amp;
            this.rightArm.pitch = MathHelper.cos(swing * 0.6662f + (float) Math.PI) * 1.1f * amp;
            this.leftArm.pitch = MathHelper.cos(swing * 0.6662f) * 1.1f * amp;
        }
    }
}
