package com.github.mnesikos.husbandry.event;

import com.github.mnesikos.husbandry.Husbandry;
import com.github.mnesikos.husbandry.gui.AnimalHomeScreen;
import com.github.mnesikos.husbandry.gui.AssignAnimalsScreen;
import com.github.mnesikos.husbandry.gui.HusbandryMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = Husbandry.MOD_ID)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(HusbandryMenus.ANIMAL_HOME_MENU.get(), AnimalHomeScreen::new);
        event.register(HusbandryMenus.ASSIGN_ANIMALS_MENU.get(), AssignAnimalsScreen::new);
    }

}