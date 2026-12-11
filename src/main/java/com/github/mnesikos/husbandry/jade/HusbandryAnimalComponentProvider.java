package com.github.mnesikos.husbandry.jade;

import com.github.mnesikos.husbandry.dataattachments.AnimalData;
import com.github.mnesikos.husbandry.dataattachments.HusbandryAttachmentTypes;
import com.github.mnesikos.husbandry.tags.HusbandryTags;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import static com.github.mnesikos.husbandry.jade.HusbandryInfoPlugin.UID;


public enum HusbandryAnimalComponentProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        boolean isEmpty = true;
        if (!entityAccessor.getEntity().getType().is(HusbandryTags.EntityTypes.HUSBANDRY_ANIMAL)) return;
        if (entityAccessor.getServerData().getBoolean("hungry")) {
            iTooltip.add(Component.translatable("jade.husbandry.hungry").withStyle(ChatFormatting.RED));
        } else if (entityAccessor.getServerData().getBoolean("peckish")) {
            iTooltip.add(Component.translatable("jade.husbandry.peckish").withStyle(ChatFormatting.GOLD));
        } else {
            iTooltip.add(Component.translatable("jade.husbandry.affection"));
        }
        if (entityAccessor.getServerData().contains("affection")) {
            int hearts = (Math.min(entityAccessor.getServerData().getInt("affection"), 1000)) / 100;
            if (hearts < 0) hearts = 0;

            int maxHearts = 10;
            MutableComponent filledHearts = Component.literal(hearts > 0 ? "❤".repeat(Math.min(hearts, maxHearts)) : "").withStyle(ChatFormatting.RED);
            MutableComponent emptyHearts = Component.literal(hearts < maxHearts ? "❤".repeat(maxHearts - hearts) : "").withStyle(ChatFormatting.BLACK);
            iTooltip.add(Component.literal("").append(filledHearts).append(emptyHearts));
        }

    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor entityAccessor) {
        if (entityAccessor.getEntity().getType().is(HusbandryTags.EntityTypes.HUSBANDRY_ANIMAL)) {
            data.putInt("affection", entityAccessor.getEntity().getData(HusbandryAttachmentTypes.AFFECTION));
            double day = Math.floor(((double) entityAccessor.getLevel().dayTime() / 24000) + 1);
            data.putBoolean("peckish", AnimalData.isPeckish(day, entityAccessor.getEntity()));
            data.putBoolean("hungry", AnimalData.isHungry(day, entityAccessor.getEntity()));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}