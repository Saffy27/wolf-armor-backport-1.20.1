package saffy.wab.Component;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.Identifier;

public final class ModComponents implements EntityComponentInitializer
{
    public static final ComponentKey<WolfArmorComponent> WOLF_ARMOR =
            ComponentRegistry.getOrCreate(Identifier.of("wolf-armor-backport", "wolf_armor"), WolfArmorComponent.class);


    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerFor(WolfEntity.class, WOLF_ARMOR, WolfArmorComponentImpl::new);
    }
}

