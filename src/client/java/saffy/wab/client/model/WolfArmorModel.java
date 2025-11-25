package saffy.wab.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.WolfEntityModel;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.client.model.ModelPartData;


public class WolfArmorModel extends WolfEntityModel<WolfEntity> {
    //private final ModelPart root;

    public WolfArmorModel(ModelPart root) {
        super(root);
        //this.root = root;
    }

    // Helper method to inflate the cuboid generally.
    public static ModelPartBuilder inflatedCuboid(float x, float y, float z, float width, float height, float depth, float inflation, int u, int v) {
        return ModelPartBuilder.create()
                .uv(u, v)
                .cuboid(x, y, z, width, height, depth, new Dilation(inflation +0.001F));
    }

    // Special version for parts that are sensitive to rotation (body/torso)
    public static ModelPartBuilder inflatedCuboidRotatedX(float x, float y, float z, float width, float height, float depth, float inflation, int u, int v) {
        // Nudge the model slightly to avoid z-fighting.
        float zOffset = 0.001F;
        // Use directional dilation to inflate only X and Y (not Z), assuming Z is aligned with depth after rotation
        return ModelPartBuilder.create()
                .uv(u, v)
                .cuboid(x, y, z+zOffset, width, height, depth, new Dilation(inflation, inflation+0.001F, inflation));
    }

    public static TexturedModelData getTexturedModelData() {

        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        float inflation = 0.2F;

        // Parent the armor parts to the wolf model bones to follow animations
        // For example, head follows the wolf's head
        ModelPartData head = root.addChild("head", ModelPartBuilder.create(), ModelTransform.pivot(-1.0F, 13.5F, -7.0F));
        head.addChild("real_head", ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-2.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F, new Dilation(inflation))
                        .uv(16, 14)
                        .cuboid(-2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, new Dilation(inflation))
                        .uv(16, 14)
                        .cuboid(2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, new Dilation(inflation))
                        .uv(0, 10)
                        .cuboid(-0.5F, -0.001F, -5.0F, 3.0F, 3.0F, 4.0F, new Dilation(inflation)),
                ModelTransform.NONE);

        // Upper Body
        root.addChild("upper_body", inflatedCuboid(-3.0F, -3.0F, -3.0F, 8.0F, 6.0F, 7.0F, inflation, 21, 0),
                ModelTransform.of(-1.0F, 14.0F, -3.0F, ((float)Math.PI / 2F), 0.0F, 0.0F));

        // Lower Body
        root.addChild("body", inflatedCuboidRotatedX(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, inflation,18, 14),
                ModelTransform.of(0.0F, 14.0F, 2.0F, ((float)Math.PI / 2F), 0.0F, 0.0F));

        // Standard leg template:
        ModelPartBuilder modelPartBuilder = inflatedCuboid(0.0F, -1.0F, -1.0F, 2.0F, 8.0F,2.0F, inflation, 0, 18);

        // Right Hind Leg
        root.addChild("right_hind_leg", modelPartBuilder, ModelTransform.pivot(-2.5F, 16.0F, 7.0F));

        // Left Hind Leg
        root.addChild("left_hind_leg", modelPartBuilder, ModelTransform.pivot(0.5F, 16.0F, 7.0F));

        // Right Front Leg
        root.addChild("right_front_leg", modelPartBuilder, ModelTransform.pivot(-2.5F, 16.0F, -4.0F));

        // Left Front Leg
        root.addChild("left_front_leg", modelPartBuilder, ModelTransform.pivot(0.5F, 16.0F, -4.0F));

        // Tail follows wolf's tail
        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 12.0F, 8.0F));
        tail.addChild("real_tail", ModelPartBuilder.create().uv(9, 18).cuboid(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new Dilation(inflation +0.001F)), ModelTransform.NONE);

        return TexturedModelData.of(modelData, 64, 32);
    }

//    // Helper method to inflate the cuboid generally.
//    public static ModelPartBuilder inflatedCuboid(float x, float y, float z, float width, float height, float depth, float inflation, int u, int v) {
//        return ModelPartBuilder.create()
//                .uv(u, v)
//                .cuboid(x, y, z, width, height, depth, new Dilation(inflation +0.001F));
//    }
//
//    // Special version for parts that are sensitive to rotation (body/torso)
//    public static ModelPartBuilder inflatedCuboidRotatedX(float x, float y, float z, float width, float height, float depth, float inflation, int u, int v) {
//        // Nudge the model slightly to avoid z-fighting.
//        float zOffset = 0.001F;
//        // Use directional dilation to inflate only X and Y (not Z), assuming Z is aligned with depth after rotation
//        return ModelPartBuilder.create()
//                .uv(u, v)
//                .cuboid(x, y, z+zOffset, width, height, depth, new Dilation(inflation, inflation+0.001F, inflation));
//    }
//
//    public static TexturedModelData getTexturedModelData() {
//        ModelData modelData = new ModelData();
//        ModelPartData root = modelData.getRoot();
//
//        // Parent the armor parts to the wolf model bones to follow animations
//        // For example, head follows the wolf's head
//        ModelPartData head = root.addChild("head", ModelPartBuilder.create(), ModelTransform.pivot(-1.0F, 13.5F, -7.0F));
//        head.addChild("real_head", ModelPartBuilder.create()
//                        .uv(0, 0)
//                        .cuboid(-2.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F, new Dilation(inflation))
//                        .uv(16, 14)
//                        .cuboid(-2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, new Dilation(inflation))
//                        .uv(16, 14)
//                        .cuboid(2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, new Dilation(inflation))
//                        .uv(0, 10)
//                        .cuboid(-0.5F, -0.001F, -5.0F, 3.0F, 3.0F, 4.0F, new Dilation(inflation)),
//                ModelTransform.NONE);
//
//        // Upper Body
//        root.addChild("upper_body", inflatedCuboidRotatedX(-3.0F, -3.0F, -3.0F, 8.0F, 6.0F, 7.0F, inflation, 21, 0),
//                ModelTransform.of(-1.0F, 14.0F, -3.0F, ((float)Math.PI / 2F), 0.0F, 0.0F));
//
//        // Lower Body
//        root.addChild("body", inflatedCuboidRotatedX(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, inflation,18, 14),
//                ModelTransform.of(0.0F, 14.0F, 2.0F, ((float)Math.PI / 2F), 0.0F, 0.0F));
//
//        // Standard leg template:
//        ModelPartBuilder modelPartBuilder = inflatedCuboid(0.0F, -1.0F, -1.0F, 2.0F, 8.0F,2.0F, inflation, 0, 18);
//
//        // Right Hind Leg
//        root.addChild("right_hind_leg", modelPartBuilder, ModelTransform.pivot(-2.5F, 16.0F, 7.0F));
//
//        // Left Hind Leg
//        root.addChild("left_hind_leg", modelPartBuilder, ModelTransform.pivot(0.5F, 16.0F, 7.0F));
//
//        // Right Front Leg
//        root.addChild("right_front_leg", modelPartBuilder, ModelTransform.pivot(-2.5F, 16.0F, -4.0F));
//
//        // Left Front Leg
//        root.addChild("left_front_leg", modelPartBuilder, ModelTransform.pivot(0.5F, 16.0F, -4.0F));
//
//        // Tail follows wolf's tail
//        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 12.0F, 8.0F));
//        tail.addChild("real_tail", ModelPartBuilder.create().uv(9, 18).cuboid(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new Dilation(inflation +0.001F)), ModelTransform.NONE);
//
//        return TexturedModelData.of(modelData, 64, 32);
//    }
//
//    @Override
//    public void setAngles(WolfEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
//        super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
//        this.animateModel(entity, limbAngle, limbDistance, animationProgress);
//    }
}