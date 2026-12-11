package com.github.mnesikos.husbandry.jei;

import com.github.mnesikos.husbandry.item.HusbandryItems;
import com.github.mnesikos.husbandry.resources.HusbandryDefinitions;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import java.util.*;

import static com.github.mnesikos.husbandry.Husbandry.loc;


@JeiPlugin
public class HusbandryJEI implements IModPlugin {

    public static final ResourceLocation UID = loc("plugin");

    @Override
    public void registerCategories(IRecipeCategoryRegistration reg) {
        reg.addRecipeCategories(new MilkingCategory(reg.getJeiHelpers().getGuiHelper()));
        reg.addRecipeCategories(new ForagingCategory(reg.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        List<MilkingRecipe> milkingRecipes = new ArrayList<>();
        List<ForagingRecipe> foragingRecipes = new ArrayList<>();
        Registry<HusbandryDefinitions> husbandryDefinitions = HusbandryDefinitions.getAll(level.registryAccess());

        for (Map.Entry<ResourceKey<HusbandryDefinitions>, HusbandryDefinitions> entry : husbandryDefinitions.entrySet()) {
            Optional<EntityType<?>> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entry.getKey().location());
            if (entityType.isEmpty()) continue;
            HusbandryDefinitions definitions = entry.getValue();
            if (!Objects.equals(definitions.milk(), HusbandryDefinitions.Milk.EMPTY)) {
                milkingRecipes.add(new MilkingRecipe(entityType.get(), definitions.milk()));
            }
            if (!definitions.forages().isEmpty()) {
                foragingRecipes.add(new ForagingRecipe(entityType.get(), definitions.forages()));
            }
        }
        registration.addRecipes(MilkingCategory.TYPE, milkingRecipes);
        registration.addRecipes(ForagingCategory.TYPE, foragingRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
        reg.addRecipeCatalyst(new ItemStack(HusbandryItems.MILK_PAIL.value()), MilkingCategory.TYPE);
    }

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }
}