package com.gtamod.client;

import com.gtamod.GtaMod;
import com.gtamod.entity.CarEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.util.Identifier;

public class CarRenderer extends LivingEntityRenderer<CarEntity, CarModel> {
    private static final Identifier[] TEXTURES = {
            GtaMod.id("textures/entity/car_0.png"),
            GtaMod.id("textures/entity/car_1.png"),
            GtaMod.id("textures/entity/car_2.png"),
            GtaMod.id("textures/entity/car_3.png")
    };

    public CarRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new CarModel(ctx.getPart(CarModel.LAYER)), 1.0f);
    }

    @Override
    public Identifier getTexture(CarEntity entity) {
        return TEXTURES[entity.getVariant()];
    }

    @Override
    protected boolean hasLabel(CarEntity entity) {
        return false;
    }
}
