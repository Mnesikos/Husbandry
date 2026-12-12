package com.github.mnesikos.husbandry.jei;


import com.github.mnesikos.husbandry.resources.HusbandryDefinitions;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ForagingRecipe {
    final EntityType<?> entity;
    private LivingEntity cachedEntity;
    final ItemStack spawnEgg;
    final List<HusbandryDefinitions.Forage> forages;

    public ForagingRecipe(EntityType<?> entity, List<HusbandryDefinitions.Forage> forages) {
        this.entity = entity;
        this.spawnEgg = JEIUtils.getSpawnEgg(entity);
        this.forages = forages;
    }

    public LivingEntity getOrCreateEntity(EntityType<? extends LivingEntity> type) {
        if (cachedEntity == null && Minecraft.getInstance().level != null) {
            cachedEntity = type.create(Minecraft.getInstance().level);
        }
        return cachedEntity;
    }

}
