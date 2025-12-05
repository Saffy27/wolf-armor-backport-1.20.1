package saffy.wab.client.feature;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.WolfEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.DyeableItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.entity.passive.WolfEntity;

import saffy.wab.Component.ModComponents;
import saffy.wab.Component.WolfArmorComponent;
import saffy.wab.Item.WolfArmorItem;
import saffy.wab.client.model.WolfArmorModel;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class WolfArmorFeatureRenderer extends FeatureRenderer<WolfEntity, WolfEntityModel<WolfEntity>> {

    private static final Identifier BASE_TEXTURE = new Identifier("wolf-armor-backport", "textures/entity/wolf/armadillo_scute.png");
    private static final Identifier OVERLAY_TEXTURE = new Identifier("wolf-armor-backport", "textures/entity/wolf/armadillo_scute_overlay.png");
    private final WolfArmorModel armorModel;
    private DataTracker dataTracker;
    private static final TrackedData<Float> HEALTH = DataTracker.registerData(LivingEntity.class, TrackedDataHandlerRegistry.FLOAT);

    public enum Crack {
        NONE,
        LOW,
        MEDIUM,
        HIGH;

        public static Crack from(int durabilityLeft) {
            if (durabilityLeft <= 20) return HIGH;
            if (durabilityLeft <= 44) return MEDIUM;
            if (durabilityLeft <= 60) return LOW;
            return NONE;
        }
    }

    private static final Map<Crack, Identifier> DAMAGE_TO_TEXTURE = ImmutableMap.of(
            Crack.LOW,
            new Identifier("wolf-armor-backport", "textures/entity/wolf/armadillo_scute_crackiness_low.png"),
            Crack.MEDIUM,
            new Identifier("wolf-armor-backport", "textures/entity/wolf/armadillo_scute_crackiness_medium.png"),
            Crack.HIGH,
            new Identifier("wolf-armor-backport", "textures/entity/wolf/armadillo_scute_crackiness_high.png")
    );

    public WolfArmorFeatureRenderer(FeatureRendererContext<WolfEntity, WolfEntityModel<WolfEntity>> context, ModelPart armorModelPart) {
        super(context);
        this.armorModel = new WolfArmorModel(armorModelPart);

    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       WolfEntity entity, float limbAngle, float limbDistance, float tickDelta,
                       float animationProgress, float headYaw, float headPitch) {
        if (ModComponents.WOLF_ARMOR.get(entity).getArmorType().isEmpty()) {
            return;
        }

        Identifier CRACKINESS_TEXTURE = DAMAGE_TO_TEXTURE.get(getCrackiness(entity));
        //Identifier CRACKINESS_TEXTURE = BASE_TEXTURE;

        Item item = ModComponents.WOLF_ARMOR.get(entity).getArmorType().getItem();
        //System.out.println("Item class: " + item.getClass().getName());
        //System.out.println("Expected class: " + WolfArmorItem.class.getName());
        //System.out.println("Is instance: " + (item instanceof WolfArmorItem));
        //System.out.println("Item from stack: " + Registries.ITEM.getId(item));

        if (item instanceof WolfArmorItem armorItem) {
            //System.out.println("component.getArmorType().getItem() IS instanceof WolfArmorItem");
            if (entity.getWorld().isClient()) {

                // Copy the animation state directly to armor
                this.getContextModel().copyStateTo(this.armorModel);

                float red;
                float green;
                float blue;
                int color = armorItem.getColor(ModComponents.WOLF_ARMOR.get(entity).getArmorType());

                red = (color >> 16 & 0xFF) / 255.0F;
                green = (color >> 8 & 0xFF) / 255.0F;
                blue = (color & 0xFF) / 255.0F;

                // Animate base model first
                this.armorModel.animateModel(entity, limbAngle, limbDistance, tickDelta);
                this.armorModel.setAngles(entity, limbAngle, limbDistance, tickDelta, headYaw, headPitch);


                //System.out.println("itemStack: " + itemStack);
                //System.out.println((entity.getWorld().isClient ? "CLIENT" : "SERVER") + " itemStack: " + component.getArmorType().getCount() + " " + component.getArmorType().getItem());

                // Render armor
                VertexConsumer baseConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(BASE_TEXTURE));
                this.armorModel.render(matrices, baseConsumer, light,
                        LivingEntityRenderer.getOverlay(entity, 0.0f), 1f, 1f, 1f, 1f);
                if (ModComponents.WOLF_ARMOR.get(entity).getArmorType().getItem() instanceof DyeableItem dyeable && dyeable.hasColor(ModComponents.WOLF_ARMOR.get(entity).getArmorType())) {
                    VertexConsumer overlayConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(OVERLAY_TEXTURE));
                    this.armorModel.render(matrices, overlayConsumer, light,
                            LivingEntityRenderer.getOverlay(entity, 0.0f), red, green, blue, 1.0f);
                }
                if (this.getCrackiness(entity) != Crack.NONE) {
                    VertexConsumer crackConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(CRACKINESS_TEXTURE));
                    this.armorModel.render(matrices, crackConsumer, light,
                            LivingEntityRenderer.getOverlay(entity, 0.0f), 1f, 1f, 1f, 1f);
                }
            }
        }
    }

//    public float getMaxDurability() {
//        return this.component.getArmorType().getMaxDamage();
//    }

//    public float getCurrentDurability() {
//        return this.component.getArmorType().getMaxDamage() - this.component.getArmorType().getDamage();
//    }

    public Crack getCrackiness(WolfEntity entity) {
        ItemStack armorStack = ModComponents.WOLF_ARMOR.get(entity).getArmorType();
        if (armorStack.isEmpty()) return Crack.NONE;

        int durabilityLeft = armorStack.getMaxDamage() - armorStack.getDamage();
        return Crack.from(durabilityLeft);
    }
}