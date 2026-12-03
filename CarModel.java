package com.gtamod.client;

import com.gtamod.GtaMod;
import com.gtamod.entity.CarEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;

public class CarModel extends EntityModel<CarEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(GtaMod.id("car"), "main");

    private final ModelPart root;

    public CarModel(ModelPart root) {
        this.root = root;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData rootData = data.getRoot();
        rootData.addChild("body", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-12f, -11f, -16f, 24f, 8f, 32f)
                        .uv(0, 0).cuboid(-10f, -19f, -4f, 20f, 8f, 14f)
                        .uv(0, 44).cuboid(-14f, -6f, -13f, 3f, 6f, 6f)
                        .uv(0, 44).cuboid(11f, -6f, -13f, 3f, 6f, 6f)
                        .uv(0, 44).cuboid(-14f, -6f, 7f, 3f, 6f, 6f)
                        .uv(0, 44).cuboid(11f, -6f, 7f, 3f, 6f, 6f),
                ModelTransform.pivot(0f, 24f, 0f));
        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public void setAngles(CarEntity entity, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       float r, float g, float b, float a) {
        root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
