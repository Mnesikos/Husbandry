package com.github.mnesikos.husbandry.gui;

import com.github.mnesikos.husbandry.dataattachments.AnimalData;
import com.github.mnesikos.husbandry.dataattachments.HusbandryAttachmentTypes;
import com.github.mnesikos.husbandry.jei.JEIUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;

import static com.github.mnesikos.husbandry.dataattachments.HusbandryAttachmentTypes.AFFECTION;

public class GuiComponents {
    private static final int HEART_ICON_SIZE = 7;
    private static final int DAY_STATUS_ICON_SIZE = 8;

    public static void husbandryCard(ResourceLocation guiLocation, GuiGraphics gfx, Font font, LivingEntity livingEntity, int top, int left, int textureWidth, int textureHeight) {
        gfx.blit(guiLocation, left, top, 0, 218, 141, 38, textureWidth, textureHeight);
        gfx.renderFakeItem(JEIUtils.getSpawnEgg(livingEntity.getType()).copy(), left + 1, top + 1);
        gfx.drawString(font, Component.literal(livingEntity.getName().getString()), left + 22, top + 5, 0x181425, false);
        // TODO: pregnantcy
        boolean gregnant = livingEntity instanceof Cow;
        if (gregnant) {
            gfx.blit(guiLocation, left + 5, top + 21, 0, 176 + 16 + 8, 32, DAY_STATUS_ICON_SIZE, DAY_STATUS_ICON_SIZE, textureWidth, textureHeight);
        }
        // Day Icons
        double day = Math.floor(((double) livingEntity.level().dayTime() / 24000) + 1);
        double dayLastFed = AnimalData.dayDataInit(day, livingEntity, HusbandryAttachmentTypes.DAY_FED);
        gfx.blit(guiLocation, left + 22, top + 22, 0, !AnimalData.isNextDay(day, dayLastFed) ? 176 + DAY_STATUS_ICON_SIZE : 176, 48, DAY_STATUS_ICON_SIZE, DAY_STATUS_ICON_SIZE, textureWidth, textureHeight);
        gfx.blit(guiLocation, left + 32, top + 22, 0, 176 + 16, 48, DAY_STATUS_ICON_SIZE, DAY_STATUS_ICON_SIZE, textureWidth, textureHeight);

        double dayLastPet = AnimalData.dayDataInit(day, livingEntity, HusbandryAttachmentTypes.DAY_PET);
        gfx.blit(guiLocation, left + 44, top + 22, 0, !AnimalData.isNextDay(day, dayLastPet) ? 176 + DAY_STATUS_ICON_SIZE : 176, 48, DAY_STATUS_ICON_SIZE, DAY_STATUS_ICON_SIZE, textureWidth, textureHeight);
        gfx.blit(guiLocation, left + 54, top + 22, 0, 176 + 24, 48, DAY_STATUS_ICON_SIZE, DAY_STATUS_ICON_SIZE, textureWidth, textureHeight);

        // Hearts
        int affection = livingEntity.hasData(AFFECTION) ? livingEntity.getData(AFFECTION) : 0;
        double hearts = Math.floor((double) affection / 100);
        boolean hasHeart;
        for (int m = 0; m < 5; m++) {
            hasHeart = m < hearts;
            gfx.blit(guiLocation, left + 99 + (m * (HEART_ICON_SIZE + 1)), top + 3, 0, hasHeart ? 176 + HEART_ICON_SIZE : 176, 32, HEART_ICON_SIZE, HEART_ICON_SIZE, textureWidth, textureHeight);
        }
        for (int l = 5; l < 10; l++) {
            hasHeart = l < hearts - 5;
            gfx.blit(guiLocation, left + 99 + ((l - 5) * (HEART_ICON_SIZE + 1)), top + 11, 0, hasHeart ? 176 + HEART_ICON_SIZE : 176, 32, HEART_ICON_SIZE, HEART_ICON_SIZE, textureWidth, textureHeight);
        }
        // Upgrade Icons
        boolean bff = livingEntity instanceof Cow;
        if (!bff) {
            gfx.blit(guiLocation, left + 99, top + 22, 0, 176 + 16, 32, DAY_STATUS_ICON_SIZE, DAY_STATUS_ICON_SIZE, textureWidth, textureHeight);
        }
        boolean animalCracker = livingEntity instanceof Cow;
        if (animalCracker) {
            gfx.blit(guiLocation, left + 114, top + 21, 0, 176 + 16, 32 + 8, DAY_STATUS_ICON_SIZE, DAY_STATUS_ICON_SIZE, textureWidth, textureHeight);
        }
    }
}
