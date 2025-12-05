package saffy.wab.Component;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public interface WolfArmorComponent extends AutoSyncedComponent {
    void readFromNbt(NbtCompound tag);
    void writeToNbt(NbtCompound tag);
    void setArmor(int input);
    ItemStack getArmorType();
    void setArmorType(ItemStack stack);
    boolean wearingArmor();
    boolean canArmorAbsorb(DamageSource damageSource);
}