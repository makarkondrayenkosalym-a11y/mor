package com.mor;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(MorMod.MOD_ID)
public class MorMod {
    public static final String MOD_ID = "mor";
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    public static final RegistryObject<EntityType<MorCompanion>> COMPANION = ENTITIES.register("companion",
            () -> EntityType.Builder.of(MorCompanion::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(10).build("mor:companion"));

    public MorMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        bus.addListener(this::registerAttributes);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new MorCommands());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(COMPANION.get(), MorCompanion.createAttributes().build());
    }
}
