package saffy.wab.client.feature;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import io.netty.util.Attribute;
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
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.DyeableItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.entity.passive.WolfEntity;

import saffy.wab.Component.ModComponents;
import saffy.wab.Component.WolfArmorComponent;
import saffy.wab.Component.WolfArmorComponentImpl;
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
    private WolfArmorComponent component;
    private DataTracker dataTracker;
    private static final TrackedData<Float> HEALTH = DataTracker.registerData(LivingEntity.class, TrackedDataHandlerRegistry.FLOAT);

    public enum Crack {
        NONE(1.0F),
        LOW(0.92F),
        MEDIUM(0.69F),
        HIGH(0.32F);

        private static final List<Crack> VALUES;
        private final float maxArmorHealthFraction;

        Crack(float maxHealthFraction) {
            this.maxArmorHealthFraction = maxHealthFraction;
        }

        public static Crack from(float healthFraction) {
            for (Crack crack : VALUES) {
                if (!(healthFraction < crack.maxArmorHealthFraction)) continue;
                return crack;
            }
            return NONE;
        }

        static {
            VALUES = Stream.of(Crack.values()).sorted(Comparator.comparingDouble(crack -> crack.maxArmorHealthFraction)).collect(ImmutableList.toImmutableList());
        }
    }

    private static final Map<Crack, Identifier> DAMAGE_TO_TEXTURE = ImmutableMap.of(
            Crack.LOW,
            new Identifier("assets/wolf-armor-backport/textures/entity/wolf/armadillo_scute_crackiness_low.png"),
            Crack.MEDIUM,
            new Identifier("assets/wolf-armor-backport/textures/entity/wolf/armadillo_scute_crackiness_medium.png"),
            Crack.HIGH,
            new Identifier("assets/wolf-armor-backport/textures/entity/wolf/armadillo_scute_crackiness_high.png")
    );

    public WolfArmorFeatureRenderer(FeatureRendererContext<WolfEntity, WolfEntityModel<WolfEntity>> context, ModelPart armorModelPart) {
        super(context);
        this.armorModel = new WolfArmorModel(armorModelPart);

    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       WolfEntity entity, float limbAngle, float limbDistance, float tickDelta,
                       float animationProgress, float headYaw, float headPitch) {

        component = ModComponents.WOLF_ARMOR.get(entity);

        if (component.getArmorType().isEmpty()) {
            return;
        }

        Identifier CRACKINESS_TEXTURE = DAMAGE_TO_TEXTURE.get(getCrackiness());


        Item item = component.getArmorType().getItem();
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
                int color = armorItem.getColor(component.getArmorType());

                red = (color >> 16 & 0xFF) / 255.0F;
                green = (color >> 8 & 0xFF) / 255.0F;
                blue = (color & 0xFF) / 255.0F;

                // Animate base model first
                this.armorModel.animateModel(entity, limbAngle, limbDistance, tickDelta);
                this.armorModel.setAngles(entity, limbAngle, limbDistance, tickDelta, headYaw, headPitch);


                //System.out.println("itemStack: " + itemStack);
                //System.out.println((entity.getWorld().isClient ? "CLIENT" : "SERVER") + " itemStack: " + component.getArmorType().getCount() + " " + component.getArmorType().getItem());

                // Render armor
                VertexConsumer baseConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(BASE_TEXTURE));
                this.armorModel.render(matrices, baseConsumer, light,
                        LivingEntityRenderer.getOverlay(entity, 0.0f), 1f, 1f, 1f, 1f);
                if (component.getArmorType().getItem() instanceof DyeableItem dyeable && dyeable.hasColor(component.getArmorType())) {
                    VertexConsumer overlayConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(OVERLAY_TEXTURE));
                    this.armorModel.render(matrices, overlayConsumer, light,
                            LivingEntityRenderer.getOverlay(entity, 0.0f), red, green, blue, 1.0f);
                    if (this.getCrackiness() != Crack.NONE) {
                        VertexConsumer crackConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CRACKINESS_TEXTURE));
                        this.armorModel.render(matrices, crackConsumer, light,
                                LivingEntityRenderer.getOverlay(entity, 0.0f), 1f, 1f, 1f, 1f);
                    }
                }
            }
        }
    }

    public float getMaxDurability() {
        return this.component.getArmorType().getMaxDamage();
    }

    public float getCurrentDurability() {
        return this.component.getArmorType().getMaxDamage() - this.component.getArmorType().getDamage();
    }

    public Crack getCrackiness() {
        float durabilityFraction = getCurrentDurability() / getMaxDurability();
        return Crack.from(durabilityFraction);
    }
}