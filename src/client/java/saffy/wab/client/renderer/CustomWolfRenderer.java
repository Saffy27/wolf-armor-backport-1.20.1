package saffy.wab.client.renderer;


import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.WolfEntityRenderer;
import saffy.wab.WolfArmorBackportClient;
import saffy.wab.client.feature.WolfArmorFeatureRenderer;

public class CustomWolfRenderer extends WolfEntityRenderer
{
    public CustomWolfRenderer(EntityRendererFactory.Context context) {
        super(context);

        // Get the armor model part using your registered model layer
        ModelPart armorModelPart = context.getModelLoader().getModelPart(WolfArmorBackportClient.WOLF_ARMOR_LAYER);

        // Add the armor feature renderer using the inflated model
        this.addFeature(new WolfArmorFeatureRenderer(this, armorModelPart));
    }
}
