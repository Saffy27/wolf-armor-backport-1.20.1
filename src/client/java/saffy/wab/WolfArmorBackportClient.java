package saffy.wab;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.item.DyeableItem;
import net.minecraft.util.Identifier;
import saffy.wab.Item.ModItems;
import saffy.wab.client.model.WolfArmorModel;
import saffy.wab.client.renderer.CustomWolfRenderer;
import net.minecraft.entity.EntityType;

public class WolfArmorBackportClient implements ClientModInitializer {

	public static final EntityModelLayer WOLF_ARMOR_LAYER = new EntityModelLayer(new Identifier("wolf-armor-backport", "wolf_armor"), "main");

	@Override
	public void onInitializeClient() {
		// Register our custom renderer for wolves
		EntityModelLayerRegistry.registerModelLayer(WOLF_ARMOR_LAYER, WolfArmorModel::getTexturedModelData);

		EntityRendererRegistry.register(EntityType.WOLF, CustomWolfRenderer::new);

		// Register item model predicate here
		System.out.println("Attempting to start 'Dyed' ModelPredicate:");
		ModelPredicateProviderRegistry.register(
				ModItems.WOLF_ARMOR,
				new Identifier("wolf-armor-backport","dyed"),
				(stack, world, entity, seed) -> {
					//System.out.println("Inside ModelPredicate:");
					if (stack.getItem() instanceof DyeableItem dyeable && dyeable.hasColor(stack)) {
						//System.out.println("ModelPredicate: Item is dyed");
						return 1.0F;
					}
					//System.out.println("ModelPredicate: Item is NOT dyed");
					return 0.0F;
				}
		);

		// Make sure color of armor in inventory is correct.
		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
//			System.out.println("[ColorProvider] tintIndex = " + tintIndex +
//					", item = " + stack.getItem().getClass().getSimpleName());

			if (tintIndex == 1 && stack.getItem() instanceof DyeableItem dyeable) {
//				System.out.println("[ColorProvider] hasColor = " + dyeable.hasColor(stack) +
//						", color = " + Integer.toHexString(color));
				return dyeable.hasColor(stack) ? dyeable.getColor(stack) : -1;
			}

			return -1;
		}, ModItems.WOLF_ARMOR);
	}
}