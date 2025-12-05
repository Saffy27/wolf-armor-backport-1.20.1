package saffy.wab.DamageTypeTags;

import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class ModDamageTypeTags
{
    public static final TagKey<DamageType> BYPASSES_WOLF_ARMOR =
            TagKey.of(RegistryKeys.DAMAGE_TYPE, new Identifier("wolf-armor-backport", "bypasses_wolf_armor"));
}
