package com.github.mnesikos.husbandry.gui;

import com.github.mnesikos.husbandry.Husbandry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HusbandryMenus {
    public static final DeferredRegister<MenuType<?>> REGISTRAR = DeferredRegister.create(Registries.MENU, Husbandry.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<AnimalHomeMenu>> ANIMAL_HOME_MENU = REGISTRAR.register("animal_home", () -> IMenuTypeExtension.create(AnimalHomeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<AssignAnimalsMenu>> ASSIGN_ANIMALS_MENU = REGISTRAR.register("assign_animals", () -> IMenuTypeExtension.create(AssignAnimalsMenu::new));

}
