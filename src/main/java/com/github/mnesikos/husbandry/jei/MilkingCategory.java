package com.github.mnesikos.husbandry.jei;

import com.github.mnesikos.husbandry.Husbandry;
import com.github.mnesikos.husbandry.item.HusbandryItems;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import static com.github.mnesikos.husbandry.Husbandry.loc;
import static com.github.mnesikos.husbandry.jei.JEIUtils.renderRecipeEntity;


public class MilkingCategory implements IRecipeCategory<MilkingRecipe> {
    public static final RecipeType<MilkingRecipe> TYPE = RecipeType.create(Husbandry.MOD_ID, "milking", MilkingRecipe.class);
    public static final ResourceLocation TEXTURE = loc("textures/jei/milking_category.png");
    private final IDrawable background;
    private final IDrawable icon;
    private final Component name;

    public MilkingCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(TEXTURE, 0, 0, 128, 64);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(HusbandryItems.MILK_PAIL.get()));
        this.name = Component.translatable("jei.husbandry.title.milking_category");
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }


    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public Component getTitle() {
        return this.name;
    }

    @Override
    public RecipeType<MilkingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MilkingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 0, 64 - 16).addItemStack(recipe.spawnEgg);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 82, 28).addItemStack(recipe.smallMilk).setStandardSlotBackground().addRichTooltipCallback((view, tooltip) -> {
            tooltip.add(Component.translatable("jei.husbandry.affection.milk_sm").withStyle(ChatFormatting.LIGHT_PURPLE));
        });
        builder.addSlot(RecipeIngredientRole.OUTPUT, 104, 28).addItemStack(recipe.largeMilk).setStandardSlotBackground().addRichTooltipCallback((view, tooltip) -> {
            tooltip.add(Component.translatable("jei.husbandry.affection.milk_lg").withStyle(ChatFormatting.LIGHT_PURPLE));
        }).setStandardSlotBackground();


    }

    @Override
    public void draw(MilkingRecipe milkingRecipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        IRecipeCategory.super.draw(milkingRecipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
        renderRecipeEntity(milkingRecipe.getOrCreateEntity((EntityType<? extends LivingEntity>) milkingRecipe.entity), guiGraphics);
        guiGraphics.drawString(Minecraft.getInstance().font, milkingRecipe.entity.getDescription(), 2, 4, 4210752, false);
        Component text;
        if (milkingRecipe.cooldown == 1) {
            text = Component.translatable("jei.husbandry.cooldown.daily");
        } else {
            text = Component.translatable("jei.husbandry.cooldown", milkingRecipe.cooldown);
        }
        guiGraphics.drawString(Minecraft.getInstance().font, text, 72, 52, 4210752, false);

    }


}