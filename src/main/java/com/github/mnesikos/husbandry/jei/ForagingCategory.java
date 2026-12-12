package com.github.mnesikos.husbandry.jei;

import com.github.mnesikos.husbandry.Husbandry;
import com.github.mnesikos.husbandry.resources.HusbandryDefinitions;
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
import net.minecraft.world.item.Items;

import static com.github.mnesikos.husbandry.Husbandry.loc;
import static com.github.mnesikos.husbandry.jei.JEIUtils.renderRecipeEntity;


public class ForagingCategory implements IRecipeCategory<ForagingRecipe> {
    public static final RecipeType<ForagingRecipe> TYPE = RecipeType.create(Husbandry.MOD_ID, "foraging", ForagingRecipe.class);
    public static final ResourceLocation TEXTURE = loc("textures/jei/foraging_category.png");
    private final IDrawable background;
    private final IDrawable icon;
    private final Component name;

    public ForagingCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(TEXTURE, 0, 0, 180, 58);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(Items.EGG));
        this.name = Component.translatable("jei.husbandry.title.foraging_category");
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
    public RecipeType<ForagingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ForagingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 0, 58 - 16).addItemStack(recipe.spawnEgg);
        int i = 0;
        int row = 0;
        int rowLength = 6;
        for (HusbandryDefinitions.Forage forage : recipe.forages) {
            int forageChance = Math.round(forage.chance() * 100);
            for (ItemStack stack : forage.items()) {
                if (i % rowLength == 0) row++;
                builder.addSlot(RecipeIngredientRole.OUTPUT, (16 * rowLength) + 84 + ((i - (row * rowLength)) * 18), 14 + ((18 * (i / rowLength)))).addItemStack(stack).setStandardSlotBackground().addRichTooltipCallback((view, tooltip) -> {
                    tooltip.add(Component.translatable("jei.husbandry.affection.over", forage.heartsRequired()).withStyle(ChatFormatting.LIGHT_PURPLE));
                    if (forage.items().size() > 1) {
                        tooltip.add(Component.translatable("jei.husbandry.pool").withStyle(ChatFormatting.GOLD));
                        tooltip.add(Component.translatable("jei.husbandry.pool.roll", forageChance).withStyle(ChatFormatting.GOLD));
                        tooltip.add(Component.translatable("jei.husbandry.pool.select", Math.round((1f / forage.items().size()) * 100)).withStyle(ChatFormatting.GOLD));
                    } else {
                        tooltip.add(Component.translatable("jei.husbandry.chance", forageChance).withStyle(ChatFormatting.GOLD));
                    }
                    if (forage.quality()) {
                        tooltip.add(Component.translatable("jei.husbandry.affection.quality").withStyle(ChatFormatting.GREEN));
                    }
                });
                i++;
            }
        }
    }

    @Override
    public void draw(ForagingRecipe foragingRecipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        IRecipeCategory.super.draw(foragingRecipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
        renderRecipeEntity(foragingRecipe.getOrCreateEntity((EntityType<? extends LivingEntity>) foragingRecipe.entity), guiGraphics);
        guiGraphics.drawString(Minecraft.getInstance().font, foragingRecipe.entity.getDescription(), 2, 0, 4210752, false);
        guiGraphics.drawString(Minecraft.getInstance().font, Component.translatable("jei.husbandry.hover"), 52, 50, 4210752, false);

    }


}