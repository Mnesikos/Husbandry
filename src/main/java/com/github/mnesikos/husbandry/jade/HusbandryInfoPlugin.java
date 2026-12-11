package com.github.mnesikos.husbandry.jade;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

import static com.github.mnesikos.husbandry.Husbandry.loc;

@WailaPlugin
public class HusbandryInfoPlugin implements IWailaPlugin {
    public static final ResourceLocation UID = loc("animal_info");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(HusbandryAnimalComponentProvider.INSTANCE, Entity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(HusbandryAnimalComponentProvider.INSTANCE, Entity.class);
    }
}