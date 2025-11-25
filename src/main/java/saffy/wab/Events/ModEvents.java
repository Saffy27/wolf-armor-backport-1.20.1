package saffy.wab.Events;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import saffy.wab.Component.ModComponents;
import saffy.wab.Component.WolfArmorComponent;
import saffy.wab.Item.ModItems;

import java.util.Objects;
import java.util.UUID;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class ModEvents
{
    public static void registerCallbacks() {

        final UUID WOLF_ARMOR_BONUS_ID = UUID.fromString("656E1665-8B10-40C8-8F9D-CF9B1667F295");
        //final UUID WOLF_ARMOR_TOUGHNESS_BONUS_ID = UUID.fromString("656E1765-8B10-40C8-8F9D-CF9B1667F295");

//        EquipArmorCallback.EVENT.register((player, world, hand) -> {
//            System.out.println("EquipArmorCallback activated!");
//            if (player.getStackInHand(hand).getItem() == ModItems.WOLF_ARMOR) {
//                System.out.println("EquipArmorCallback: Preventing equipping wolf armor to players.");
//                return ActionResult.FAIL; // Cancel equip action
//            }
//            System.out.println("EquipArmorCallback Passing:");
//            return ActionResult.PASS; // Allow normal behavior
//        });

//        UseItemCallback.EVENT.register((player, world, hand) -> {
//            if (!player.isSpectator())
//            {
//                if (player.getStackInHand(hand).getItem() == ModItems.WOLF_ARMOR)
//                {
//                    System.out.println("Player tried to Right Click Equip Wolf Armor!");
//                    return TypedActionResult.fail(player.getStackInHand(hand));
//                }
//            }
//            return TypedActionResult.pass(player.getStackInHand(hand));
//        });



        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            System.out.println("UseEntityCallback activated!");
            if(entity instanceof WolfEntity)
            {
                if (!((WolfEntity) entity).isBaby())
                {
                    if (!player.isSpectator())
                    {
                        WolfEntity wolf = (WolfEntity) entity;
                        WolfArmorComponent component = ModComponents.WOLF_ARMOR.get(wolf);

                        if (player.getStackInHand(hand).getItem() == ModItems.WOLF_ARMOR)
                        {
                            //if (component.getArmor() == 0)
                            if (component.getArmorType() == ItemStack.EMPTY)
                            {
                                component.setArmor(1);
                                component.setArmorType(player.getStackInHand(hand).copy());
                                wolf.equipStack(EquipmentSlot.CHEST, player.getStackInHand(hand).copy());
                                Objects.requireNonNull(wolf.getAttributeInstance(EntityAttributes.GENERIC_ARMOR)).removeModifier(WOLF_ARMOR_BONUS_ID);
                                //wolf.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).addPersistentModifier(new EntityAttributeModifier(WOLF_ARMOR_BONUS_ID, "Wolf armor bonus", 9999999, EntityAttributeModifier.Operation.ADDITION));
                                //wolf.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS).addPersistentModifier(new EntityAttributeModifier(WOLF_ARMOR_BONUS_ID, "Wolf armor bonus", 9999999, EntityAttributeModifier.Operation.ADDITION));
                                //wolf.super.isInvulnerable();
                                if (!player.isCreative())
                                {
                                    player.getStackInHand(hand).decrement(1);
                                }

                                if (world instanceof ServerWorld)
                                {
                                    System.out.println("Code not in Client, Armor side");

                                    //wolf.syncComponent(ModComponents.WOLF_ARMOR);
                                    ModComponents.WOLF_ARMOR.sync(wolf);
                                    return ActionResult.SUCCESS;
                                }
                                else
                                {
                                    System.out.println("Code in Client, Armor side");
                                    return ActionResult.CONSUME;
                                }
                            }
                        }
                        else if (player.getStackInHand(hand).getItem() == Items.SHEARS)
                        {
                            //if (component.getArmor() == 1)
                            if (component.getArmorType().getItem() == ModItems.WOLF_ARMOR)
                            {
                                if (world instanceof ServerWorld)
                                {
                                    System.out.println("Code not in Client, Shears side");
                                    world.spawnEntity(new ItemEntity(world, wolf.getX(), wolf.getY() + 0.5, wolf.getZ(), component.getArmorType().copy()));
                                    component.setArmor(0);
                                    component.setArmorType(ItemStack.EMPTY);
                                    wolf.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).removeModifier(WOLF_ARMOR_BONUS_ID);
                                    wolf.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS).removeModifier(WOLF_ARMOR_BONUS_ID);
                                    wolf.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
                                    //wolf.syncComponent(ModComponents.WOLF_ARMOR);
                                    System.out.println("Dropping Armor");

                                    ModComponents.WOLF_ARMOR.sync(wolf);
                                    return ActionResult.SUCCESS;
                                }
                                else
                                {
                                    System.out.println("Code in Client, Shears side");
                                    return ActionResult.CONSUME;
                                }
                            }
                        }
                    }
                }
            }
            return ActionResult.PASS;
        });

        // Register our /wolfdebug command
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("wolfdebug").then(argument("target", EntityArgumentType.entity()).executes(context -> {
                ServerCommandSource source = context.getSource();
                var entity = EntityArgumentType.getEntity(context, "target");

                if (!(entity instanceof WolfEntity wolf))
                {
                    source.sendFeedback(() -> Text.literal("Target is not a wolf."), false);
                    return 0;
                }
                WolfArmorComponent component = ModComponents.WOLF_ARMOR.get(wolf);
                ItemStack armor = component.getArmorType();

                source.sendFeedback(() -> Text.literal("✅ Wolf armor: " + armor), false);
                source.sendFeedback(() -> Text.literal("Wolf Armor Bonus: " + wolf.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).getAttribute()), false);
                source.sendFeedback(() -> Text.literal("Wolf Generic Armor: " + wolf.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).getModifier(WOLF_ARMOR_BONUS_ID)), false);
                System.out.println("[DEBUG] /wolfdebug: Armor for wolf UUID " + wolf.getUuidAsString() + " = " + armor);
                return 1;
            })));
        });
    }
}