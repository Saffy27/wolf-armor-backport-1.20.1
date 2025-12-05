package saffy.wab.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import saffy.wab.Component.ModComponents;
import saffy.wab.Component.WolfArmorComponent;
import saffy.wab.WolfArmorBackport;

@Mixin(LivingEntity.class)
public abstract class WolfDamageMixin
{

    @ModifyArg(
            method = "damage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"
            ),
            index = 1 // the second argument (float amount)
    )
    private float modifyWolfDamageAmount(DamageSource source, float originalAmount)
    {
        LivingEntity livingEntity = (LivingEntity)(Object)this;
        if (!(livingEntity instanceof WolfEntity wolf)) return originalAmount;

        WolfArmorComponent component = ModComponents.WOLF_ARMOR.get(wolf);

        // Check if wearing armor
        if (!component.wearingArmor()) {
            WolfArmorBackport.LOGGER.info("Wolf was not wearing armor at damage intervention");
            return originalAmount;
        }
        // Check if damage source bypasses wolf armor
        if(!component.canArmorAbsorb(source)) {
            WolfArmorBackport.LOGGER.info("Damage source could not be absorbed at damage intervention");
            return originalAmount;
        }

        ItemStack itemStack = component.getArmorType();
        // Sanity null check
        if (itemStack.isEmpty()) {
            WolfArmorBackport.LOGGER.info("itemStack was empty at damage intervention");
            return originalAmount;
        }

        int intDmg = (int)Math.ceil(originalAmount);
        WolfArmorBackport.LOGGER.info("Damage is: " + intDmg);
        // Handle damaging the itemstack
        WolfArmorBackport.LOGGER.info("Old armor damage taken: " + itemStack.getDamage());
        itemStack.damage(intDmg, wolf.getRandom(), null);
        WolfArmorBackport.LOGGER.info("New armor damage taken: " + itemStack.getDamage());
        WolfArmorBackport.LOGGER.info("Armor maxDamage: " + itemStack.getMaxDamage());

        // Sync damage to client for proper rendering
        ModComponents.WOLF_ARMOR.sync(livingEntity);

        // Check if wolf armor broke
        if (itemStack.getDamage() > itemStack.getMaxDamage())
        {
            component.setArmor(0);
            component.setArmorType(ItemStack.EMPTY);
            // TODO: Play armor break sound.
            // TODO: Emit break particles.
        }
        // Make wolf take no damage if was wearing armor
        return 0f;
    }
}
