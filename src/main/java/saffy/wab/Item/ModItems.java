package saffy.wab.Item;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.cauldron.CauldronBehavior;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.util.Locals;
import saffy.wab.WolfArmorBackport;

public class ModItems
{
    public static void initialize()
    {
        // Get the event for modifying entries in the ingredients group.
        // And register an event handler that adds our suspicious item to the ingredients group.

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register((itemGroup) -> itemGroup.add(ModItems.WOLF_ARMOR));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
                .register((itemGroup) -> itemGroup.add(ModItems.ARMADILLO_SCUTE));
    }

    public static Item register(Item item, String id)
    {
        // Create the identifier for the item.
        Identifier itemID = new Identifier(WolfArmorBackport.MOD_ID, id);

        // Register the item.
        Item registeredItem = Registry.register(Registries.ITEM, itemID, item);

        // Return the registered item!
        return registeredItem;
    }


    public static final Item WOLF_ARMOR = Registry.register(
            Registries.ITEM,
            new Identifier("wolf-armor-backport", "wolf_armor"),
            new WolfArmorItem(ModArmorMaterials.ARMADILLO_SCUTE, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxCount(1))
    );

    public static final Item ARMADILLO_SCUTE = Registry.register(
            Registries.ITEM,
            new Identifier("wolf-armor-backport", "armadillo_scute"),
            new ArmadilloScuteItem(new Item.Settings())
    );
}