package com.nightmarechess.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

/**
 * About 2.5 blocks tall. Model space: y points down and y = 24 is the ground.
 * States: idle, walk (hunched stalk), run (frantic), jumpscare lunge and melee attack.
 */
public class NightmareLevyModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public NightmareLevyModel() {
        super(getTexturedModelData().createModel(), RenderLayers::entityCutoutNoCull);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.leftArm = body.getChild("left_arm");
        this.rightArm = body.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create().uv(32, 0).cuboid(-4, -14, -2, 8, 14, 4),
                ModelTransform.origin(0, 4, 0));

        ModelPartData head = body.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4, -10, -4, 8, 10, 8),
                ModelTransform.origin(0, -14, 0));

        // Glasses: two lenses and a bridge, just in front of the face. These glow.
        head.addChild("glasses",
                ModelPartBuilder.create()
                        .uv(0, 32).cuboid(-3.5f, -7.5f, -4.6f, 3, 3, 0.5f)
                        .uv(0, 32).cuboid(0.5f, -7.5f, -4.6f, 3, 3, 0.5f)
                        .uv(16, 32).cuboid(-0.5f, -6.5f, -4.5f, 1, 0.5f, 0.5f),
                ModelTransform.NONE);

        body.addChild("left_arm",
                ModelPartBuilder.create().uv(56, 0).mirrored().cuboid(0, -1, -1.5f, 3, 20, 3),
                ModelTransform.origin(4, -12, 0));
        body.addChild("right_arm",
                ModelPartBuilder.create().uv(56, 0).cuboid(-3, -1, -1.5f, 3, 20, 3),
                ModelTransform.origin(-4, -12, 0));

        root.addChild("left_leg",
                ModelPartBuilder.create().uv(68, 0).mirrored().cuboid(-2, 0, -2, 4, 20, 4),
                ModelTransform.origin(2, 4, 0));
        root.addChild("right_leg",
                ModelPartBuilder.create().uv(68, 0).cuboid(-2, 0, -2, 4, 20, 4),
                ModelTransform.origin(-2, 4, 0));

        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        super.setAngles(state); // resets every part to its default pose
        MorphRenderData data = ((FabricRenderState) state).getData(MorphRenderData.KEY);
        if (data == null) return;

        float age = state.age;
        float limb = state.limbSwingAnimationProgress;
        float move = MathHelper.clamp(state.limbSwingAmplitude * 1.6f, 0.0f, 1.0f);
        float run = data.run() * move;
        float walk = move * (1.0f - data.run());
        float idle = 1.0f - move;

        head.yaw = state.relativeHeadYaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE;

        // Idle: slow breathing and sudden head twitches
        body.pitch = idle * (0.05f + MathHelper.sin(age * 0.05f) * 0.02f);
        leftArm.roll = -0.06f;
        rightArm.roll = 0.06f;
        float cycle = age % 47.0f;
        if (cycle < 6.0f) {
            float envelope = MathHelper.sin(cycle / 6.0f * MathHelper.PI) * idle;
            head.roll = MathHelper.sin(age * 4.0f) * 0.45f * envelope;
            head.yaw += MathHelper.sin(age * 5.3f) * 0.25f * envelope;
        }

        // Walk: hunched, long slow strides, arms hanging forward, head tilted
        float stalk = limb * 0.45f;
        body.pitch += 0.55f * walk;
        head.pitch -= 0.45f * walk;
        head.roll += 0.22f * walk;
        rightLeg.pitch = MathHelper.cos(stalk) * 0.9f * walk;
        leftLeg.pitch = -MathHelper.cos(stalk) * 0.9f * walk;
        rightArm.pitch = (-0.35f - MathHelper.cos(stalk) * 0.3f) * walk;
        leftArm.pitch = (-0.35f + MathHelper.cos(stalk) * 0.3f) * walk;

        // Run: leaning hard, legs pumping, arms flailing, head shaking
        float sprint = limb * 0.8f;
        body.pitch += 0.75f * run;
        head.pitch -= 0.7f * run;
        head.roll += MathHelper.sin(age * 2.7f) * 0.18f * run;
        rightLeg.pitch += MathHelper.cos(sprint) * 1.4f * run;
        leftLeg.pitch += -MathHelper.cos(sprint) * 1.4f * run;
        rightArm.pitch += (-1.2f - MathHelper.cos(sprint) * 1.5f) * run;
        leftArm.pitch += (-1.2f + MathHelper.cos(sprint) * 1.5f) * run;
        rightArm.roll += (0.25f + MathHelper.sin(age * 1.9f) * 0.3f) * run;
        leftArm.roll -= (0.25f + MathHelper.sin(age * 2.3f) * 0.3f) * run;

        // Melee attack: quick two-arm swipe
        if (data.attack() > 0.0f) {
            float swipe = MathHelper.sin(data.attack() * MathHelper.PI);
            body.pitch += 0.35f * swipe;
            rightArm.pitch -= 2.0f * swipe;
            leftArm.pitch -= 1.4f * swipe;
        }

        // Jumpscare: snap forward fast, shake, then recover
        float t = data.jumpscare();
        if (t >= 0.0f) {
            float power = t < 0.15f ? t / 0.15f : t > 0.75f ? (1.0f - t) / 0.25f : 1.0f;
            float shake = MathHelper.sin(age * 6.0f) * power;
            body.pitch = MathHelper.lerp(power, body.pitch, 0.7f);
            body.originZ -= 6.0f * power;
            head.pitch = MathHelper.lerp(power, head.pitch, -0.7f);
            head.roll = shake * 0.35f;
            rightArm.pitch = MathHelper.lerp(power, rightArm.pitch, -2.25f) + shake * 0.15f;
            leftArm.pitch = MathHelper.lerp(power, leftArm.pitch, -2.25f) - shake * 0.15f;
            rightArm.roll = 0.5f * power;
            leftArm.roll = -0.5f * power;
        }
    }
}
