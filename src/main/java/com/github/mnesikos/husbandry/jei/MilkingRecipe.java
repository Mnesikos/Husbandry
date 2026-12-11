package com.github.mnesikos.husbandry.jei;


import com.github.mnesikos.husbandry.resources.HusbandryDefinitions;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class MilkingRecipe {
    final EntityType<?> entity;
    private LivingEntity cachedEntity;
    final ItemStack spawnEgg;
    final ItemStack smallMilk;
    final ItemStack largeMilk;
    final int cooldown;

    public MilkingRecipe(EntityType<?> entity, HusbandryDefinitions.Milk milk) {
        this.entity = entity;
        this.spawnEgg = JEIUtils.getSpawnEgg(entity);
        this.smallMilk = milk.smallMilk();
        this.largeMilk = milk.largeMilk();
        this.cooldown = milk.cooldown();
    }

    public LivingEntity getOrCreateEntity(EntityType<? extends LivingEntity> type) {
        if (cachedEntity == null && Minecraft.getInstance().level != null) {
            cachedEntity = type.create(Minecraft.getInstance().level);
        }
        return cachedEntity;
    }

}
