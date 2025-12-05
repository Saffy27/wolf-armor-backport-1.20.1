package saffy.wab.Item;


import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;


import java.awt.*;

public class WolfArmorItem extends ArmorItem implements DyeableItem{

    public WolfArmorItem(ArmorMaterial material, ArmorItem.Type type, Item.Settings settings) {
        super(material, type, settings);

    }

    // Overrides right-click equipping of wolf armor onto player.
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        // Make right-click behave like “nothing special”
        return TypedActionResult.pass(user.getStackInHand(hand));
    }

    // Lie about what equipment slot the wolf armor is, so it can't be worn.
    @Override
    public EquipmentSlot getSlotType() {
        // Return a NON-armor slot so the inventory armor slot rejects it
        return EquipmentSlot.MAINHAND;   // or OFFHAND
    }
}