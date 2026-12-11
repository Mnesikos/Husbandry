package com.github.mnesikos.husbandry.jei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class JEIUtils {


    public static ItemStack getSpawnEgg(EntityType<?> entityType) {
        SpawnEggItem eggItem = SpawnEggItem.byId(entityType);
        if (eggItem == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(eggItem);
    }


    public static void renderRecipeEntity(Entity entity, GuiGraphics guiGraphics) {
        if (entity == null) return;
        if (entity instanceof LivingEntity livingEntity) {
            float degreesPerSecond = 40F;
            float yaw = (float) Math.toRadians((Minecraft.getInstance().gui.getGuiTicks() / 20f) * degreesPerSecond % 360.0F);
            // TODO: Should this be data-driven in some way?
            boolean isSquid = livingEntity instanceof Squid;
            AABB box = livingEntity.getHitbox();
            double width = Math.max(box.getXsize(), box.getZsize());
            double height = box.getYsize();
            double maxDim = Math.max(width, height);
            float targetScale = 15F;
            int scale = maxDim > 0.0D ? Math.max(1, (int) Math.round(targetScale / maxDim)) : (int) targetScale;
            float yOffset = (float) (height * 0.2D) * -1;

            InventoryScreen.renderEntityInInventory(
                    guiGraphics,
                    24,
                    isSquid ? 36 : 52,
                    scale,
                    new Vector3f(0.0F, yOffset, 0.0F),
                    new Quaternionf().rotateZ((float) Math.PI).rotateY(yaw),
                    new Quaternionf().rotateX((float) Math.toRadians(10)),
                    livingEntity
            );
        }
    }
}
