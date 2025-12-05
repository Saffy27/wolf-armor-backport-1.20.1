package saffy.wab.Component;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import saffy.wab.DamageTypeTags.ModDamageTypeTags;

public class WolfArmorComponentImpl implements WolfArmorComponent {
    public final WolfEntity wolf;
    public boolean hasArmor = false;
    public int armorValue = 0;
    private ItemStack armorStack = ItemStack.EMPTY;

    public WolfArmorComponentImpl(WolfEntity wolf) {
        this.wolf = wolf; // Store the WolfEntity so you don't need to pass it every time
    }

    @Override
    public boolean wearingArmor() {
        return this.hasArmor;
    }

    @Override
    public ItemStack getArmorType()
    {
        return this.armorStack;
    }

    @Override
    public void setArmorType(ItemStack stack)
    {
        this.armorStack = stack.copy(); // Defensive copy
        if (!wolf.getWorld().isClient) {
            ModComponents.WOLF_ARMOR.sync(this.wolf); // Sync to client
        }    }

    public void setArmor(int input) {
        this.armorValue = input;
        //System.out.println("[SERVER] Setting armor for wolf UUID: " + this.owner.getUuidAsString());

        if (!this.wolf.getWorld().isClient) {
            //System.out.println("WolfArmorComponentImpl, setArmor() is syncing to server");
            ModComponents.WOLF_ARMOR.sync(this.wolf);  // Sync with the server
        }

        this.hasArmor = (armorValue != 0);

        //System.out.println("WolfArmorComponentImpl, setArmor() is being called!");
        //System.out.println("WolfArmorComponentImpl, armorValue is: " + this.armorValue);
    }

    // Serialize the component's data to NBT
    @Override
    public void readFromNbt(NbtCompound tag) {

        if (tag.contains("WolfArmorItem", NbtElement.COMPOUND_TYPE)) {
            this.armorStack = ItemStack.fromNbt(tag.getCompound("WolfArmorItem"));
        } else {
            this.armorStack = ItemStack.EMPTY;
        }

        this.armorValue = tag.getInt("armorValue");
        this.hasArmor = (armorValue != 0);

    }

    // Save the component's data to NBT
    @Override
    public void writeToNbt(NbtCompound tag) {

        if (!this.armorStack.isEmpty()) {
            NbtCompound stackNbt = new NbtCompound();
            this.armorStack.writeNbt(stackNbt);
            tag.put("WolfArmorItem", stackNbt);
        }

        tag.putInt("armorValue", this.armorValue);

    }

    @Override
    public boolean canArmorAbsorb(DamageSource damageSource) {
        return !damageSource.isIn(ModDamageTypeTags.BYPASSES_WOLF_ARMOR);
    }
}
