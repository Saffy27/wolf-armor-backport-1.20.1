package saffy.wab;

import com.mojang.text2speech.Narrator;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import saffy.wab.Component.ModComponents;
import saffy.wab.Component.WolfArmorComponent;
import saffy.wab.Events.ModEvents;
import saffy.wab.Item.ModItems;

import java.util.*;

import static net.minecraft.block.cauldron.CauldronBehavior.CLEAN_DYEABLE_ITEM;
import static net.minecraft.block.cauldron.CauldronBehavior.WATER_CAULDRON_BEHAVIOR;

public class WolfArmorBackport implements ModInitializer {
	public static final String MOD_ID = "wolf-armor-backport";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize()
	{
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		ModItems.initialize();
		ModEvents.registerCallbacks();


		LOGGER.info(MOD_ID + " ModItems Initialized!");
		LOGGER.info(MOD_ID + " ModEvents Initialized!");

        WATER_CAULDRON_BEHAVIOR.put(ModItems.WOLF_ARMOR, CLEAN_DYEABLE_ITEM);
	}
}